package com.daijia.order.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 订单消息生产者 - RabbitMQ
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    // Exchange 和 RoutingKey 常量
    public static final String ORDER_EXCHANGE    = "daijia.order.exchange";
    public static final String DISPATCH_KEY      = "order.dispatch";
    public static final String ACCEPTED_KEY      = "order.accepted";
    public static final String ARRIVED_KEY       = "order.driver.arrived";
    public static final String DRIVING_START_KEY = "order.driving.start";
    public static final String FINISHED_KEY      = "order.finished";
    public static final String CANCELLED_KEY     = "order.cancelled";

    /**
     * 发送订单调度消息（触发附近司机搜索）
     */
    public void sendOrderDispatch(Long orderId, String orderNo,
                                   Double startLng, Double startLat) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("orderId",  orderId);
        msg.put("orderNo",  orderNo);
        msg.put("startLng", startLng);
        msg.put("startLat", startLat);
        msg.put("timestamp", System.currentTimeMillis());

        rabbitTemplate.convertAndSend(ORDER_EXCHANGE, DISPATCH_KEY, msg);
        log.info("发送订单调度消息: orderId={}", orderId);
    }

    /**
     * 发送司机抢单成功消息（推送给乘客）
     */
    public void sendOrderAccepted(Long orderId, Long driverId, Long passengerId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("orderId",     orderId);
        msg.put("driverId",    driverId);
        msg.put("passengerId", passengerId);
        msg.put("timestamp",   System.currentTimeMillis());

        rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ACCEPTED_KEY, msg);
        log.info("发送司机接单消息: orderId={}, driverId={}", orderId, driverId);
    }

    /**
     * 发送司机到达消息
     */
    public void sendDriverArrived(Long orderId, Long passengerId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("orderId",     orderId);
        msg.put("passengerId", passengerId);
        msg.put("timestamp",   System.currentTimeMillis());

        rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ARRIVED_KEY, msg);
    }

    /**
     * 发送开始代驾消息
     */
    public void sendDrivingStarted(Long orderId, Long passengerId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("orderId",     orderId);
        msg.put("passengerId", passengerId);
        msg.put("timestamp",   System.currentTimeMillis());

        rabbitTemplate.convertAndSend(ORDER_EXCHANGE, DRIVING_START_KEY, msg);
    }

    /**
     * 发送代驾结束消息
     */
    public void sendOrderFinished(Long orderId, Long passengerId, BigDecimal payAmount) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("orderId",     orderId);
        msg.put("passengerId", passengerId);
        msg.put("payAmount",   payAmount);
        msg.put("timestamp",   System.currentTimeMillis());

        rabbitTemplate.convertAndSend(ORDER_EXCHANGE, FINISHED_KEY, msg);
    }

    /**
     * 发送订单取消消息
     */
    public void sendOrderCancelled(Long orderId, Long driverId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("orderId",   orderId);
        msg.put("driverId",  driverId);
        msg.put("timestamp", System.currentTimeMillis());

        rabbitTemplate.convertAndSend(ORDER_EXCHANGE, CANCELLED_KEY, msg);
    }
}
