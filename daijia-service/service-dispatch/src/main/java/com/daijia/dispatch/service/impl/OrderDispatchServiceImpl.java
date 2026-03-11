package com.daijia.dispatch.service.impl;

import com.daijia.dispatch.service.OrderDispatchService;
import com.daijia.order.api.OrderInfoFeignClient;
import com.daijia.order.dto.OrderDispatchQueryDTO;
import com.daijia.redis.utils.RedisGeoUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 订单调度服务实现 - 基于Redis Geo搜索附近司机
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderDispatchServiceImpl implements OrderDispatchService {

    private final RedisGeoUtil              redisGeoUtil;
    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate       stringRedisTemplate;
    private final RabbitTemplate            rabbitTemplate;
    private final OrderInfoFeignClient      orderFeignClient;
    private final ObjectMapper              objectMapper;
    private final RestTemplate             restTemplate;

    @Value("${order.service.url:http://service-order:8803}")
    private String orderServiceUrl;

    /** 推送Key（记录已推送的司机，避免重复推送）*/
    private static final String ORDER_PUSHED_KEY = "daijia:dispatch:pushed:";
    /** 搜索半径(米) */
    private static final double SEARCH_RADIUS_METERS = 5000;
    /** 最大推送司机数 */
    private static final int MAX_PUSH_COUNT = 5;

    @Override
    public int dispatchWaitingOrders() {
        // 查询待接单的订单列表（直接HTTP调用，绕过Feign LoadBalancer）
        List<OrderDispatchQueryDTO> waitingOrders = fetchWaitingOrdersDirect();
        if (waitingOrders == null || waitingOrders.isEmpty()) {
            return 0;
        }

        int dispatchCount = 0;
        for (OrderDispatchQueryDTO order : waitingOrders) {
            try {
                // 检查订单创建时间，超过3分钟未接单放弃（等待超时处理任务）
                long waitSeconds = ChronoUnit.SECONDS.between(order.getCreateTime(), LocalDateTime.now());
                if (waitSeconds > 180) continue;

                // 搜索附近空闲司机
                List<Long> nearbyDrivers = redisGeoUtil.searchNearbyDrivers(
                        order.getStartLng(), order.getStartLat(),
                        SEARCH_RADIUS_METERS, MAX_PUSH_COUNT * 3);

                if (nearbyDrivers.isEmpty()) {
                    log.debug("订单[{}]附近无可用司机", order.getOrderId());
                    continue;
                }

                // 过滤已推送的司机
                String pushedKey = ORDER_PUSHED_KEY + order.getOrderId();
                int pushed = 0;
                for (Long driverId : nearbyDrivers) {
                    String driverField = driverId.toString();
                    Boolean alreadyPushed = redisTemplate.opsForSet()
                            .isMember(pushedKey, driverField);
                    if (Boolean.TRUE.equals(alreadyPushed)) continue;

                    // 推送订单给司机
                    pushOrderToDriver(order, driverId);

                    // 标记已推送
                    redisTemplate.opsForSet().add(pushedKey, driverField);
                    pushed++;
                    dispatchCount++;

                    if (pushed >= MAX_PUSH_COUNT) break;
                }

                // 设置已推送记录5分钟过期
                redisTemplate.expire(pushedKey, 5, TimeUnit.MINUTES);

            } catch (Exception e) {
                log.error("订单[{}]调度异常", order.getOrderId(), e);
            }
        }
        return dispatchCount;
    }

    @Override
    public void handleTimeoutOrders() {
        // 查询超时（60秒内无人接单）的订单，自动取消
        List<Long> timeoutOrderIds = orderFeignClient.getTimeoutOrderIds(60);
        if (timeoutOrderIds == null || timeoutOrderIds.isEmpty()) return;

        for (Long orderId : timeoutOrderIds) {
            try {
                orderFeignClient.cancelOrder(orderId, "超时无人接单，系统自动取消");
                log.info("超时订单[{}]已自动取消", orderId);
            } catch (Exception e) {
                log.error("处理超时订单[{}]异常", orderId, e);
            }
        }
    }

    @Override
    public void executeProfitSharing() {
        // 查询待分账的订单（已支付且未分账）
        List<Long> sharingOrderIds = orderFeignClient.getPendingSharingOrderIds();
        if (sharingOrderIds == null || sharingOrderIds.isEmpty()) return;

        for (Long orderId : sharingOrderIds) {
            try {
                // 发送分账消息到RabbitMQ
                Map<String, Object> msg = new HashMap<>();
                msg.put("orderId", orderId);
                msg.put("timestamp", System.currentTimeMillis());
                rabbitTemplate.convertAndSend("daijia.payment.exchange", "payment.sharing", msg);
                log.info("发送分账消息: orderId={}", orderId);
            } catch (Exception e) {
                log.error("发送分账消息异常: orderId={}", orderId, e);
            }
        }
    }

    /**
     * 直接通过HTTP调用service-order获取等待中的订单（绕过Feign负载均衡）
     */
    @SuppressWarnings("unchecked")
    private List<OrderDispatchQueryDTO> fetchWaitingOrdersDirect() {
        try {
            String url = orderServiceUrl + "/order/inner/dispatch/waiting";
            String json = restTemplate.getForObject(url, String.class);
            if (json == null || json.equals("[]")) return Collections.emptyList();
            return objectMapper.readValue(json, new TypeReference<List<OrderDispatchQueryDTO>>() {});
        } catch (Exception e) {
            log.error("直接调用service-order失败，尝试Feign: {}", e.getMessage());
            return orderFeignClient.getWaitingOrders();
        }
    }

    /**
     * 推送订单信息给司机（通过WebSocket或消息推送）
     */
    private void pushOrderToDriver(OrderDispatchQueryDTO order, Long driverId) {
        Map<String, Object> pushMsg = new HashMap<>();
        pushMsg.put("type",             "ORDER_PUSH");
        pushMsg.put("orderId",          order.getOrderId());
        pushMsg.put("id",               order.getOrderId());
        pushMsg.put("orderNo",          order.getOrderNo());
        pushMsg.put("startLocation",    order.getStartLocation());
        pushMsg.put("endLocation",      order.getEndLocation());
        pushMsg.put("estimateDistance", order.getEstimateDistance());
        pushMsg.put("estimateAmount",   order.getEstimateAmount());
        pushMsg.put("driverId",         driverId);
        pushMsg.put("timestamp",        System.currentTimeMillis());

        // 发到RabbitMQ，由WebSocket服务转发给司机端
        rabbitTemplate.convertAndSend("daijia.push.exchange",
                "push.driver." + driverId, pushMsg);

        // 同时写 Redis，供司机端轮询接口取用（30s TTL）
        try {
            String pushKey = "daijia:push:driver:" + driverId;
            stringRedisTemplate.opsForValue().set(pushKey,
                    objectMapper.writeValueAsString(pushMsg), 30, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("推单写Redis失败 driverId={}", driverId, e);
        }

        log.debug("推送订单[{}]给司机[{}]", order.getOrderId(), driverId);
    }
}
