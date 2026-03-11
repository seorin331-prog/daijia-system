package com.daijia.payment.service.impl;

import com.daijia.common.exception.BusinessException;
import com.daijia.payment.config.WxPayConfig;
import com.daijia.payment.dto.*;
import com.daijia.payment.entity.OrderProfitSharing;
import com.daijia.payment.entity.PaymentInfo;
import com.daijia.payment.mapper.OrderProfitSharingMapper;
import com.daijia.payment.mapper.PaymentInfoMapper;
import com.daijia.payment.service.WxPayService;
import com.daijia.driver.api.DriverInfoFeignClient;
import com.daijia.driver.dto.DriverInfoDTO;
import com.daijia.order.api.OrderInfoFeignClient;

// 微信支付V3 SDK
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;

import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 微信支付V3 服务实现
 *
 * 完整流程：
 * 1. 乘客发起支付 → createOrder() → 调用微信JSAPI → 返回前端唤起支付的参数
 * 2. 用户在小程序支付成功 → 微信回调 → handlePayNotify() → 更新订单+初始化分账
 * 3. 24小时后可分账 → executeProfitSharing() → 司机80% / 平台20%
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxPayServiceImpl implements WxPayService {

    private final WxPayConfig              wxPayConfig;
    /** 演示模式下为 null，需用 @Autowired(required=false) */
    @Setter
    @Autowired(required = false)
    private Config                         wxPayCoreConfig;
    private final PaymentInfoMapper        paymentInfoMapper;
    private final OrderProfitSharingMapper profitSharingMapper;
    private final OrderInfoFeignClient     orderFeignClient;
    private final DriverInfoFeignClient    driverFeignClient;
    private final RabbitTemplate           rabbitTemplate;

    // ============================================================
    // 1. 创建支付订单
    // ============================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WxPayOrderDTO createOrder(PayOrderDTO dto) {
        // 生成唯一商户订单号
        String outTradeNo = "DJ" + System.currentTimeMillis()
                + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();

        // 落库：保存支付记录
        PaymentInfo payment = buildPaymentInfo(dto, outTradeNo);
        paymentInfoMapper.insert(payment);

        // 调用微信JSAPI（真实 or 演示）
        WxPayOrderDTO result = isRealMode()
                ? callWxJsapiReal(dto.getPassengerOpenid(), outTradeNo, dto.getPayAmount(), dto.getDescription())
                : buildMockPayResult(outTradeNo);

        log.info("[支付] 创建支付订单 orderId={} outTradeNo={} amount={}元",
                dto.getOrderId(), outTradeNo, dto.getPayAmount());
        return result;
    }

    // ============================================================
    // 2. 微信支付结果异步回调
    // ============================================================

    @Override
    @GlobalTransactional(name = "payment-notify-tx", rollbackFor = Exception.class)
    @Transactional(rollbackFor = Exception.class)
    public void handlePayNotify(WxPayNotifyDTO notifyDTO) {
        String outTradeNo      = notifyDTO.getOutTradeNo();
        String wxTransactionId = notifyDTO.getTransactionId();

        // 幂等校验：已处理过则直接返回
        PaymentInfo payment = paymentInfoMapper.selectByOutTradeNo(outTradeNo);
        if (payment == null) {
            log.warn("[支付回调] 支付记录不存在: outTradeNo={}", outTradeNo);
            return;
        }
        if (payment.getPayStatus() == 1) {
            log.info("[支付回调] 已处理，忽略重复通知: outTradeNo={}", outTradeNo);
            return;
        }

        // ① 更新支付记录
        payment.setWxTransactionId(wxTransactionId);
        payment.setPayStatus(1);
        payment.setPayTime(LocalDateTime.now());
        paymentInfoMapper.updateById(payment);

        // ② Feign 调用订单服务 → 更新订单支付状态（Seata 保证两个DB操作原子性）
        orderFeignClient.updatePayStatus(payment.getOrderId(), 1, wxTransactionId);

        // ③ 初始化分账记录（待分账状态，24小时后由 XXL-JOB 触发执行）
        initProfitSharing(payment);

        // ④ 发送 MQ 消息通知乘客支付成功
        rabbitTemplate.convertAndSend("daijia.order.exchange", "order.paid",
                payment.getOrderId());

        log.info("[支付回调] 处理完成 outTradeNo={} orderId={}", outTradeNo, payment.getOrderId());
    }

    // ============================================================
    // 3. 执行微信沙箱分账（本地模拟，不调用真实V3分账API）
    // ============================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeProfitSharing(Long orderId) {
        OrderProfitSharing sharing = profitSharingMapper.selectByOrderId(orderId);
        if (sharing == null) {
            log.warn("[沙箱分账] 分账记录不存在: orderId={}", orderId);
            return;
        }
        if (sharing.getSharingStatus() != 0) {
            log.info("[沙箱分账] 已处理，跳过: orderId={} status={}", orderId, sharing.getSharingStatus());
            return;
        }

        // 标记分账中（防并发重复执行）
        sharing.setSharingStatus(1);
        profitSharingMapper.updateById(sharing);

        try {
            /*
             * 沙箱模式：不调用微信V3分账API（/v3/profitsharing/orders），
             * 直接在本地数据库模拟分账结果。
             * 分账规则：司机80% / 平台20%（与fee_rule.platform_fee_rate一致）
             */
            String sandboxSharingNo = "SANDBOX_" + orderId + "_" + System.currentTimeMillis();

            sharing.setWxSharingNo(sandboxSharingNo);
            sharing.setSharingStatus(2); // 分账完成
            sharing.setSharingTime(LocalDateTime.now());
            profitSharingMapper.updateById(sharing);

            // 分账完成后更新司机总单数（触发司机绩效统计）
            if (sharing.getDriverId() != null) {
                try {
                    driverFeignClient.updateDriverStats(sharing.getDriverId(), null);
                } catch (Exception e) {
                    log.warn("[沙箱分账] 更新司机统计失败 driverId={}: {}", sharing.getDriverId(), e.getMessage());
                }
            }

            log.info("[沙箱分账] 完成 orderId={} sandboxSharingNo={} driverAmount={}元 platformFee={}元",
                    orderId, sandboxSharingNo, sharing.getDriverAmount(), sharing.getPlatformFee());

        } catch (Exception e) {
            sharing.setSharingStatus(3); // 分账失败，等待重试
            profitSharingMapper.updateById(sharing);
            log.error("[沙箱分账] 失败 orderId={}", orderId, e);
            throw new BusinessException("分账执行失败: " + e.getMessage());
        }
    }

    // ============================================================
    // 私有：调用微信JSAPI（真实模式）
    // ============================================================

    private WxPayOrderDTO callWxJsapiReal(String openid, String outTradeNo,
                                           BigDecimal amount, String description) {
        JsapiServiceExtension service = new JsapiServiceExtension.Builder()
                .config(wxPayCoreConfig).build();

        PrepayRequest request = new PrepayRequest();
        request.setAppid(wxPayConfig.getAppid());
        request.setMchid(wxPayConfig.getMchid());
        request.setDescription(description != null ? description : "代驾出行");
        request.setOutTradeNo(outTradeNo);
        request.setNotifyUrl(wxPayConfig.getNotifyUrl());

        // 金额：单位分
        Amount amountObj = new Amount();
        amountObj.setTotal(amount.multiply(new BigDecimal("100")).intValue());
        amountObj.setCurrency("CNY");
        request.setAmount(amountObj);

        // 付款人
        Payer payer = new Payer();
        payer.setOpenid(openid);
        request.setPayer(payer);

        // 调用 prepayWithRequestPayment 直接返回小程序唤起支付所需的签名参数
        PrepayWithRequestPaymentResponse response = service.prepayWithRequestPayment(request);

        WxPayOrderDTO dto = new WxPayOrderDTO();
        dto.setAppId(response.getAppId());
        dto.setTimeStamp(response.getTimeStamp());
        dto.setNonceStr(response.getNonceStr());
        dto.setPackageStr(response.getPackageVal());
        dto.setSignType(response.getSignType());
        dto.setPaySign(response.getPaySign());
        return dto;
    }

    // ============================================================
    // 私有：演示模式（未配置真实商户号时）
    // ============================================================

    private boolean isRealMode() {
        return wxPayCoreConfig != null;
    }

    private WxPayOrderDTO buildMockPayResult(String outTradeNo) {
        log.info("[支付] 演示模式，返回模拟支付参数");
        WxPayOrderDTO dto = new WxPayOrderDTO();
        dto.setAppId(wxPayConfig.getAppid());
        dto.setTimeStamp(String.valueOf(System.currentTimeMillis() / 1000));
        dto.setNonceStr(UUID.randomUUID().toString().replace("-", ""));
        dto.setPackageStr("prepay_id=wx_demo_" + System.currentTimeMillis());
        dto.setSignType("RSA");
        dto.setPaySign("DEMO_SIGN_" + outTradeNo);
        return dto;
    }

    private PaymentInfo buildPaymentInfo(PayOrderDTO dto, String outTradeNo) {
        PaymentInfo p = new PaymentInfo();
        p.setOrderId(dto.getOrderId());
        p.setOrderNo(dto.getOrderNo());
        p.setPassengerId(dto.getPassengerId());
        p.setOutTradeNo(outTradeNo);
        p.setPayAmount(dto.getPayAmount());
        p.setPayStatus(0);
        p.setExpireTime(LocalDateTime.now().plusMinutes(30));
        p.setCreateTime(LocalDateTime.now());
        return p;
    }

    // ============================================================
    // 4. 申请退款
    // ============================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(Long orderId, String refundReason) {
        PaymentInfo payment = paymentInfoMapper.selectByOrderId(orderId);
        if (payment == null) {
            throw new BusinessException("支付记录不存在，无法退款");
        }
        if (payment.getPayStatus() != 1) {
            throw new BusinessException("订单未支付或已退款，无法发起退款");
        }

        // 生成退款单号
        String outRefundNo = "RF" + System.currentTimeMillis()
                + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();

        // 调用微信退款 API（真实模式） or 演示模式
        if (isRealMode()) {
            callWxRefundReal(payment, outRefundNo);
        } else {
            log.info("[退款] 演示模式，模拟退款成功 orderId={} amount={}元",
                    orderId, payment.getPayAmount());
        }

        // 更新支付记录
        payment.setPayStatus(2); // 已退款
        payment.setRefundAmount(payment.getPayAmount());
        payment.setRefundTime(LocalDateTime.now());
        payment.setRefundReason(refundReason);
        paymentInfoMapper.updateById(payment);

        // 通知订单服务取消订单（更新退款状态）
        orderFeignClient.cancelOrder(orderId, "退款: " + refundReason);

        // 发 MQ 通知退款成功
        rabbitTemplate.convertAndSend("daijia.order.exchange", "order.refunded", orderId);

        log.info("[退款] 完成 orderId={} amount={}元", orderId, payment.getPayAmount());
    }

    private void callWxRefundReal(PaymentInfo payment, String outRefundNo) {
        // 沙箱模式退款：不调用真实微信退款API，记录退款请求日志即可
        // 生产环境在此处调用 com.wechat.pay.java.service.refund.RefundService.create()
        log.info("[沙箱退款] 模拟调用微信退款API outRefundNo={} outTradeNo={} amount={}元",
                outRefundNo, payment.getOutTradeNo(), payment.getPayAmount());
    }

    // ============================================================
    // 5. 沙箱支付回调模拟（用于无真实微信商户号的测试场景）
    // 注意：直接操作DB，避免 Spring AOP 自调用无法拦截事务/Seata 的问题
    // ============================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sandboxPayNotify(Long orderId) {
        PaymentInfo payment = paymentInfoMapper.selectByOrderId(orderId);

        // 沙箱模式：若支付记录不存在（前端直接调用未经 /payment/pay），自动从订单服务查询金额并补建
        if (payment == null) {
            payment = buildSandboxPaymentFromOrder(orderId);
            if (payment == null) {
                throw new BusinessException("订单不存在或金额未确认，无法发起沙箱支付");
            }
            paymentInfoMapper.insert(payment);
            log.info("[沙箱回调] 自动创建支付记录 orderId={}", orderId);
        }

        if (payment.getPayStatus() == 1) {
            log.info("[沙箱回调] 订单已支付，忽略重复请求: orderId={}", orderId);
            return;
        }

        // 生成沙箱交易号（模拟微信返回的 transaction_id）
        String sandboxTransactionId = "SANDBOX_TX_" + orderId + "_" + System.currentTimeMillis();

        // ① 更新支付记录为已支付
        payment.setWxTransactionId(sandboxTransactionId);
        payment.setPayStatus(1);
        payment.setPayTime(LocalDateTime.now());
        paymentInfoMapper.updateById(payment);

        // ② 通知订单服务更新支付状态
        orderFeignClient.updatePayStatus(payment.getOrderId(), 1, sandboxTransactionId);

        // ③ 初始化分账记录（待分账状态，24小时后由 XXL-JOB 触发执行）
        initProfitSharing(payment);

        // ④ 发送 MQ 消息通知支付成功
        rabbitTemplate.convertAndSend("daijia.order.exchange", "order.paid", payment.getOrderId());

        log.info("[沙箱回调] 支付成功模拟完成 orderId={} txId={}", orderId, sandboxTransactionId);
    }

    // ============================================================
    // 6. 查询支付记录
    // ============================================================

    @Override
    public PaymentInfo getPaymentByOrderId(Long orderId) {
        return paymentInfoMapper.selectByOrderId(orderId);
    }

    /**
     * 沙箱模式：从订单服务查询金额，自动补建支付记录
     * 适用于前端未调用 /payment/pay 直接发起沙箱回调的场景
     */
    private PaymentInfo buildSandboxPaymentFromOrder(Long orderId) {
        try {
            java.math.BigDecimal payAmount = orderFeignClient.getOrderPayAmount(orderId);
            Long passengerId = orderFeignClient.getPassengerIdByOrderId(orderId);
            if (payAmount == null || payAmount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
                log.warn("[沙箱回调] 订单[{}]金额为空，无法自动创建支付记录", orderId);
                return null;
            }
            String outTradeNo = "SANDBOX_DJ" + orderId + "_" + System.currentTimeMillis();
            PaymentInfo p = new PaymentInfo();
            p.setOrderId(orderId);
            p.setOrderNo("ORDER_" + orderId); // 简化处理
            p.setPassengerId(passengerId);
            p.setOutTradeNo(outTradeNo);
            p.setPayAmount(payAmount);
            p.setPayStatus(0);
            p.setExpireTime(LocalDateTime.now().plusMinutes(30));
            p.setCreateTime(LocalDateTime.now());
            return p;
        } catch (Exception e) {
            log.error("[沙箱回调] 自动创建支付记录失败 orderId={}", orderId, e);
            return null;
        }
    }

    /** 初始化分账记录（待分账状态，24小时后由调度任务触发执行） */
    private void initProfitSharing(PaymentInfo payment) {
        BigDecimal payAmount   = payment.getPayAmount();
        BigDecimal platformFee = payAmount.multiply(new BigDecimal("0.20")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal driverAmt   = payAmount.subtract(platformFee);

        Long driverId = orderFeignClient.getDriverIdByOrderId(payment.getOrderId());

        // 查询司机 openid，供后续微信分账使用
        String driverOpenid = null;
        try {
            DriverInfoDTO driverInfo = driverFeignClient.getDriverById(driverId);
            if (driverInfo != null) {
                driverOpenid = driverInfo.getOpenid();
            }
        } catch (Exception e) {
            log.warn("[分账初始化] 查询司机openid失败 driverId={}", driverId, e);
        }

        OrderProfitSharing sharing = new OrderProfitSharing();
        sharing.setOrderId(payment.getOrderId());
        sharing.setOrderNo(payment.getOrderNo());
        sharing.setDriverId(driverId);
        sharing.setDriverOpenid(driverOpenid);
        sharing.setPayAmount(payAmount);
        sharing.setPlatformFee(platformFee);
        sharing.setDriverAmount(driverAmt);
        sharing.setDriverBonus(BigDecimal.ZERO);
        sharing.setSharingStatus(0);  // 待分账
        sharing.setWxTransactionId(payment.getWxTransactionId());
        sharing.setCreateTime(LocalDateTime.now());
        profitSharingMapper.insert(sharing);
    }
}
