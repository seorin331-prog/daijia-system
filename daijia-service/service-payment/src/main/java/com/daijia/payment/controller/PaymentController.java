package com.daijia.payment.controller;

import com.daijia.common.result.Result;
import com.daijia.payment.dto.PayOrderDTO;
import com.daijia.payment.entity.PaymentInfo;
import org.springframework.web.bind.annotation.RequestParam;
import com.daijia.payment.dto.WxPayNotifyDTO;
import com.daijia.payment.dto.WxPayOrderDTO;
import com.daijia.payment.service.WxPayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 支付接口
 */
@Slf4j
@Tag(name = "支付管理", description = "微信支付/回调/分账")
@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final WxPayService wxPayService;

    @Operation(summary = "发起支付（获取微信JSAPI参数）")
    @PostMapping("/pay")
    public Result<WxPayOrderDTO> pay(@RequestBody PayOrderDTO dto) {
        return Result.ok(wxPayService.createOrder(dto));
    }

    @Operation(summary = "微信支付异步回调")
    @PostMapping("/notify")
    public String payNotify(@RequestBody WxPayNotifyDTO notifyDTO) {
        try {
            wxPayService.handlePayNotify(notifyDTO);
            return "SUCCESS";
        } catch (Exception e) {
            log.error("支付回调处理失败", e);
            return "FAIL";
        }
    }

    @Operation(summary = "申请退款")
    @PostMapping("/refund")
    public Result<Void> refund(@RequestParam Long orderId,
                                @RequestParam(defaultValue = "乘客申请退款") String reason) {
        wxPayService.refund(orderId, reason);
        return Result.ok();
    }

    /**
     * 沙箱支付回调模拟接口
     * <p>
     * 在无真实微信商户号的环境中（沙箱/测试），调用此接口模拟微信支付成功回调。
     * 效果等同于真实的 /payment/notify 回调：更新支付记录→更新订单支付状态→初始化分账。
     * </p>
     */
    @Operation(summary = "沙箱支付回调模拟（无真实商户号时使用）")
    @PostMapping("/sandbox-callback")
    public Result<Void> sandboxCallback(@RequestParam Long orderId) {
        try {
            wxPayService.sandboxPayNotify(orderId);
            return Result.ok();
        } catch (Exception e) {
            log.error("沙箱支付回调失败 orderId={}", orderId, e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "查询订单支付状态")
    @GetMapping("/status")
    public Result<PaymentInfo> getPaymentStatus(@RequestParam Long orderId) {
        return Result.ok(wxPayService.getPaymentByOrderId(orderId));
    }
}
