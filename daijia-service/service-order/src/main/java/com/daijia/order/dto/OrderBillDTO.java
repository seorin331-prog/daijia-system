package com.daijia.order.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单账单DTO
 */
@Data
public class OrderBillDTO {
    private Long orderId;
    private String orderNo;
    private BigDecimal baseFee;
    private BigDecimal distanceFee;
    private BigDecimal waitingFee;
    private BigDecimal longDistanceFee;
    private BigDecimal nightFee;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private BigDecimal actualDistance;
    private Integer waitingMinute;
    private Integer actualMinute;
}
