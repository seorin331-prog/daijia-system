package com.daijia.payment.service;

import com.daijia.payment.dto.PayOrderDTO;
import com.daijia.payment.dto.WxPayNotifyDTO;
import com.daijia.payment.dto.WxPayOrderDTO;
import com.daijia.payment.entity.PaymentInfo;

/**
 * 微信支付服务接口
 */
public interface WxPayService {

    /**
     * 创建微信支付订单（JSAPI小程序支付）
     */
    WxPayOrderDTO createOrder(PayOrderDTO dto);

    /**
     * 处理微信支付回调
     */
    void handlePayNotify(WxPayNotifyDTO notifyDTO);

    /**
     * 执行分账（司机80%/平台20%）
     */
    void executeProfitSharing(Long orderId);

    /**
     * 申请退款（乘客取消已支付订单时调用）
     */
    void refund(Long orderId, String refundReason);

    /**
     * 沙箱支付回调模拟（无真实微信商户号时用于测试）
     * 生成一个模拟的微信交易号，触发与真实回调相同的处理逻辑
     */
    void sandboxPayNotify(Long orderId);

    /**
     * 查询支付状态
     */
    PaymentInfo getPaymentByOrderId(Long orderId);
}
