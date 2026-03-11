package com.daijia.payment.mq;

import com.daijia.payment.service.WxPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 微信分账消息消费者
 *
 * 流程：
 * 1. 乘客支付成功 → WxPayServiceImpl.handlePayNotify() 初始化分账记录（状态0）
 * 2. XXL-JOB 每天凌晨2点 → OrderDispatchServiceImpl.executeProfitSharing()
 *    查询24小时前已支付但未分账的订单 → 发送 MQ 消息
 * 3. 本消费者接收消息 → 调用 WxPayService.executeProfitSharing() 执行实际分账
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProfitSharingConsumer {

    private final WxPayService wxPayService;

    @RabbitListener(bindings = @QueueBinding(
            value   = @Queue(value = "daijia.payment.sharing.queue", durable = "true"),
            exchange = @Exchange(value = "daijia.payment.exchange", type = "topic", durable = "true"),
            key     = "payment.sharing"
    ))
    public void onProfitSharing(Map<String, Object> msg) {
        Long orderId = null;
        try {
            Object raw = msg.get("orderId");
            if (raw == null) {
                log.warn("[分账消费] 消息缺少 orderId: {}", msg);
                return;
            }
            orderId = Long.valueOf(raw.toString());
            log.info("[分账消费] 开始处理 orderId={}", orderId);
            wxPayService.executeProfitSharing(orderId);
        } catch (Exception e) {
            log.error("[分账消费] 处理失败 orderId={}", orderId, e);
            // 抛出异常让 RabbitMQ 触发重试（需配置死信队列）
            throw new RuntimeException("分账消费失败", e);
        }
    }
}
