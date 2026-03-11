package com.daijia.dispatch.controller;

import com.daijia.common.result.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 调度轮询接口 - 供司机端轮询待接订单（替代 WebSocket 推送）
 */
@Slf4j
@RestController
@RequestMapping("/dispatch")
@RequiredArgsConstructor
public class DispatchController {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper        objectMapper;

    /**
     * 司机端轮询：取出自己的待接订单（取即删，防止重复接单）
     */
    @GetMapping("/pending-order")
    public Result<Map<String, Object>> getPendingOrder(HttpServletRequest request) {
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader == null) return Result.ok(null);
        Long driverId = Long.parseLong(userIdHeader);
        String key = "daijia:push:driver:" + driverId;
        String json = stringRedisTemplate.opsForValue().get(key);
        if (json == null) {
            return Result.ok(null);
        }
        // 取走即删（防重复接单）
        stringRedisTemplate.delete(key);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> order = objectMapper.readValue(json, Map.class);
            return Result.ok(order);
        } catch (Exception e) {
            log.error("解析推单数据失败 driverId={}", driverId, e);
            return Result.ok(null);
        }
    }
}
