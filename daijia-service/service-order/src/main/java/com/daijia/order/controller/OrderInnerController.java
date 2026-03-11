package com.daijia.order.controller;

import com.daijia.order.dto.OrderDispatchQueryDTO;
import com.daijia.order.entity.OrderInfo;
import com.daijia.order.service.OrderBillService;
import com.daijia.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单内部接口（供Feign调用）
 */
@RestController
@RequestMapping("/order/inner")
@RequiredArgsConstructor
public class OrderInnerController {

    private final OrderService orderService;
    private final OrderBillService orderBillService;

    @GetMapping("/dispatch/waiting")
    public List<OrderDispatchQueryDTO> getWaitingOrders() {
        return orderService.getWaitingOrders();
    }

    @GetMapping("/dispatch/timeout")
    public List<Long> getTimeoutOrderIds(@RequestParam("seconds") int seconds) {
        return orderService.getTimeoutOrderIds(seconds);
    }

    @GetMapping("/payment/pending-sharing")
    public List<Long> getPendingSharingOrderIds() {
        return orderService.getPendingSharingOrderIds();
    }

    @PostMapping("/{orderId}/cancel")
    public void cancelOrder(@PathVariable("orderId") Long orderId,
                            @RequestParam("cancelReason") String cancelReason) {
        orderService.cancelOrder(orderId, null, cancelReason);
    }

    @PutMapping("/{orderId}/pay-status")
    public void updatePayStatus(@PathVariable("orderId") Long orderId,
                                @RequestParam("payStatus") Integer payStatus,
                                @RequestParam("wxTransactionId") String wxTransactionId) {
        orderService.updatePayStatus(orderId, payStatus, wxTransactionId);
    }

    @GetMapping("/{orderId}/driver-id")
    public Long getDriverIdByOrderId(@PathVariable("orderId") Long orderId) {
        return orderService.getDriverIdByOrderId(orderId);
    }

    /** 查询订单支付金额（账单实付金额 > 实际里程费 > 预估金额） */
    @GetMapping("/{orderId}/pay-amount")
    public java.math.BigDecimal getOrderPayAmount(@PathVariable("orderId") Long orderId) {
        // 优先取账单中的实付金额
        com.daijia.order.dto.OrderBillDTO bill = orderBillService.getBillByOrderId(orderId);
        if (bill != null && bill.getPayAmount() != null) {
            return bill.getPayAmount();
        }
        // 降级取订单预估金额
        OrderInfo order = orderService.getById(orderId);
        if (order == null) return null;
        return order.getActualAmount() != null ? order.getActualAmount() : order.getEstimateAmount();
    }

    /** 查询订单乘客ID */
    @GetMapping("/{orderId}/passenger-id")
    public Long getPassengerIdByOrderId(@PathVariable("orderId") Long orderId) {
        OrderInfo order = orderService.getById(orderId);
        return order != null ? order.getPassengerId() : null;
    }
}
