package com.daijia.payment.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 支付下单DTO
 */
@Data
public class PayOrderDTO {
    private Long orderId;
    private String orderNo;
    private Long passengerId;
    private String passengerOpenid;
    private BigDecimal payAmount;
    private String description;
}
