package com.daijia.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daijia.order.dto.EndDrivingDTO;
import com.daijia.order.dto.OrderBillDTO;
import com.daijia.order.entity.OrderBill;
import com.daijia.order.entity.OrderInfo;
import com.daijia.order.mapper.OrderBillMapper;
import com.daijia.order.service.OrderBillService;
import com.daijia.rules.api.FeeRuleFeignClient;
import com.daijia.rules.dto.FeeRuleRequestDTO;
import com.daijia.rules.dto.FeeRuleResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 订单账单服务 - 使用CompletableFuture并行计算
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderBillServiceImpl extends ServiceImpl<OrderBillMapper, OrderBill>
        implements OrderBillService {

    private final OrderBillMapper    orderBillMapper;
    private final FeeRuleFeignClient feeRuleFeignClient;

    private static final ExecutorService CALC_EXECUTOR = Executors.newFixedThreadPool(8);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderBillDTO calculateAndSaveBill(OrderInfo order, EndDrivingDTO dto) {
        log.info("开始计算订单[{}]账单", order.getId());

        FeeRuleRequestDTO ruleRequest = FeeRuleRequestDTO.builder()
                .orderId(order.getId())
                .actualDistance(dto.getActualDistance())
                .serviceStartTime(order.getServiceStartTime())
                .serviceEndTime(order.getServiceEndTime())
                .driverArriveTime(order.getDriverArriveTime())
                .build();

        // === CompletableFuture 并行计算 ===
        CompletableFuture<BigDecimal> distanceFeeFuture = CompletableFuture.supplyAsync(() ->
                calcDistanceFee(dto.getActualDistance()), CALC_EXECUTOR);

        CompletableFuture<BigDecimal> waitingFeeFuture = CompletableFuture.supplyAsync(() ->
                calcWaitingFee(order.getDriverArriveTime(), order.getServiceStartTime()), CALC_EXECUTOR);

        CompletableFuture<BigDecimal> longDistanceFeeFuture = CompletableFuture.supplyAsync(() ->
                calcLongDistanceFee(dto.getActualDistance()), CALC_EXECUTOR);

        CompletableFuture<BigDecimal> nightFeeFuture = CompletableFuture.supplyAsync(() ->
                calcNightFee(order.getServiceStartTime()), CALC_EXECUTOR);

        CompletableFuture<OrderBillDTO> resultFuture = CompletableFuture.allOf(
                distanceFeeFuture, waitingFeeFuture, longDistanceFeeFuture, nightFeeFuture
        ).thenApply(v -> {
            BigDecimal baseFee         = new BigDecimal("30.00");
            BigDecimal distanceFee     = distanceFeeFuture.join();
            BigDecimal waitingFee      = waitingFeeFuture.join();
            BigDecimal longDistanceFee = longDistanceFeeFuture.join();
            BigDecimal nightFee        = nightFeeFuture.join();
            BigDecimal totalAmount     = baseFee.add(distanceFee).add(waitingFee)
                    .add(longDistanceFee).add(nightFee).setScale(2, RoundingMode.HALF_UP);

            OrderBillDTO bill = new OrderBillDTO();
            bill.setOrderId(order.getId());
            bill.setOrderNo(order.getOrderNo());
            bill.setBaseFee(baseFee);
            bill.setDistanceFee(distanceFee);
            bill.setWaitingFee(waitingFee);
            bill.setLongDistanceFee(longDistanceFee);
            bill.setNightFee(nightFee);
            bill.setTotalAmount(totalAmount);
            bill.setPayAmount(totalAmount);
            bill.setActualDistance(dto.getActualDistance());
            if (order.getServiceStartTime() != null && order.getServiceEndTime() != null) {
                long minutes = java.time.Duration.between(
                        order.getServiceStartTime(), order.getServiceEndTime()).toMinutes();
                bill.setActualMinute((int) minutes);
            }
            return bill;
        });

        try {
            OrderBillDTO bill = resultFuture.get(30, java.util.concurrent.TimeUnit.SECONDS);

            OrderBill orderBill = new OrderBill();
            orderBill.setOrderId(bill.getOrderId());
            orderBill.setOrderNo(bill.getOrderNo());
            orderBill.setBaseFee(bill.getBaseFee());
            orderBill.setDistanceFee(bill.getDistanceFee());
            orderBill.setWaitingFee(bill.getWaitingFee());
            orderBill.setLongDistanceFee(bill.getLongDistanceFee());
            orderBill.setNightFee(bill.getNightFee());
            orderBill.setTotalAmount(bill.getTotalAmount());
            orderBill.setPayAmount(bill.getPayAmount());
            orderBill.setActualDistance(bill.getActualDistance());
            orderBill.setActualMinute(bill.getActualMinute());
            orderBill.setCreateTime(LocalDateTime.now());
            orderBillMapper.insert(orderBill);

            log.info("订单[{}]账单计算完成: 总金额={}元", order.getId(), bill.getPayAmount());
            return bill;
        } catch (Exception e) {
            log.error("订单账单计算异常", e);
            throw new RuntimeException("账单计算失败", e);
        }
    }

    @Override
    public OrderBillDTO getBillByOrderId(Long orderId) {
        OrderBill bill = this.getOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderBill>()
                        .eq(OrderBill::getOrderId, orderId));
        if (bill == null) return null;
        OrderBillDTO dto = new OrderBillDTO();
        dto.setOrderId(bill.getOrderId());
        dto.setOrderNo(bill.getOrderNo());
        dto.setBaseFee(bill.getBaseFee());
        dto.setDistanceFee(bill.getDistanceFee());
        dto.setWaitingFee(bill.getWaitingFee());
        dto.setLongDistanceFee(bill.getLongDistanceFee());
        dto.setNightFee(bill.getNightFee());
        dto.setTotalAmount(bill.getTotalAmount());
        dto.setPayAmount(bill.getPayAmount());
        dto.setActualDistance(bill.getActualDistance());
        dto.setActualMinute(bill.getActualMinute());
        return dto;
    }

    private BigDecimal calcDistanceFee(BigDecimal distance) {
        BigDecimal baseDistance = new BigDecimal("3.00");
        if (distance.compareTo(baseDistance) <= 0) return BigDecimal.ZERO;
        return distance.subtract(baseDistance).multiply(new BigDecimal("3.00"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcWaitingFee(LocalDateTime arriveTime, LocalDateTime startTime) {
        if (arriveTime == null || startTime == null) return BigDecimal.ZERO;
        long waitMinutes = java.time.Duration.between(arriveTime, startTime).toMinutes();
        if (waitMinutes <= 5) return BigDecimal.ZERO;
        return new BigDecimal(waitMinutes - 5).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcLongDistanceFee(BigDecimal distance) {
        BigDecimal threshold = new BigDecimal("50.00");
        if (distance.compareTo(threshold) <= 0) return BigDecimal.ZERO;
        return distance.subtract(threshold).multiply(new BigDecimal("0.50"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcNightFee(LocalDateTime serviceStartTime) {
        if (serviceStartTime == null) return BigDecimal.ZERO;
        int hour = serviceStartTime.getHour();
        return (hour >= 23 || hour < 6) ? new BigDecimal("5.00") : BigDecimal.ZERO;
    }
}
