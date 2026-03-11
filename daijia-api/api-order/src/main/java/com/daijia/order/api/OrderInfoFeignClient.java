package com.daijia.order.api;

import com.daijia.order.dto.OrderDispatchQueryDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单服务 Feign 客户端接口
 */
@FeignClient(name = "service-order", fallback = OrderInfoFeignClientFallback.class)
public interface OrderInfoFeignClient {

    /**
     * 查询待调度订单列表
     */
    @GetMapping("/order/inner/dispatch/waiting")
    List<OrderDispatchQueryDTO> getWaitingOrders();

    /**
     * 查询超时未接单的订单ID列表
     */
    @GetMapping("/order/inner/dispatch/timeout")
    List<Long> getTimeoutOrderIds(@RequestParam("seconds") int seconds);

    /**
     * 查询待分账订单ID列表
     */
    @GetMapping("/order/inner/payment/pending-sharing")
    List<Long> getPendingSharingOrderIds();

    /**
     * 取消订单
     */
    @PostMapping("/order/inner/{orderId}/cancel")
    void cancelOrder(@PathVariable("orderId") Long orderId,
                     @RequestParam("cancelReason") String cancelReason);

    /**
     * 更新订单支付状态
     */
    @PutMapping("/order/inner/{orderId}/pay-status")
    void updatePayStatus(@PathVariable("orderId") Long orderId,
                         @RequestParam("payStatus") Integer payStatus,
                         @RequestParam("wxTransactionId") String wxTransactionId);

    /**
     * 根据订单ID查询司机ID
     */
    @GetMapping("/order/inner/{orderId}/driver-id")
    Long getDriverIdByOrderId(@PathVariable("orderId") Long orderId);

    /**
     * 根据订单ID查询支付金额（实际金额优先，否则返回预估金额）
     */
    @GetMapping("/order/inner/{orderId}/pay-amount")
    java.math.BigDecimal getOrderPayAmount(@PathVariable("orderId") Long orderId);

    /**
     * 根据订单ID查询乘客ID
     */
    @GetMapping("/order/inner/{orderId}/passenger-id")
    Long getPassengerIdByOrderId(@PathVariable("orderId") Long orderId);
}
