package com.daijia.order.api;

import com.daijia.order.dto.OrderDispatchQueryDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 订单服务Feign熔断降级
 */
@Slf4j
@Component
public class OrderInfoFeignClientFallback implements OrderInfoFeignClient {

    @Override
    public List<OrderDispatchQueryDTO> getWaitingOrders() {
        log.error("service-order getWaitingOrders fallback");
        return Collections.emptyList();
    }

    @Override
    public List<Long> getTimeoutOrderIds(int seconds) {
        log.error("service-order getTimeoutOrderIds fallback");
        return Collections.emptyList();
    }

    @Override
    public List<Long> getPendingSharingOrderIds() {
        log.error("service-order getPendingSharingOrderIds fallback");
        return Collections.emptyList();
    }

    @Override
    public void cancelOrder(Long orderId, String cancelReason) {
        log.error("service-order cancelOrder fallback, orderId={}", orderId);
    }

    @Override
    public void updatePayStatus(Long orderId, Integer payStatus, String wxTransactionId) {
        log.error("service-order updatePayStatus fallback, orderId={}", orderId);
    }

    @Override
    public Long getDriverIdByOrderId(Long orderId) {
        log.error("service-order getDriverIdByOrderId fallback, orderId={}", orderId);
        return null;
    }

    @Override
    public java.math.BigDecimal getOrderPayAmount(Long orderId) {
        log.error("service-order getOrderPayAmount fallback, orderId={}", orderId);
        return null;
    }

    @Override
    public Long getPassengerIdByOrderId(Long orderId) {
        log.error("service-order getPassengerIdByOrderId fallback, orderId={}", orderId);
        return null;
    }
}
