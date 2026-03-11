package com.daijia.order.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDispatchQueryDTO {
    private Long id;
    public Long getOrderId() { return id; }
    private String orderNo;
    private Long passengerId;
    private String startLocation;
    private String endLocation;
    private BigDecimal estimateDistance;
    private BigDecimal estimateAmount;
    private Double startLng;
    private Double startLat;
    private Integer orderStatus;
    private LocalDateTime createTime;
}
