package com.daijia.order.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单调度查询DTO
 */
@Data
public class OrderDispatchQueryDTO {
    private Long id;
    /** 兼容getOrderId()调用 */
    public Long getOrderId() { return id; }
    private String orderNo;
    private Long passengerId;
    private String startLocation;
    private String endLocation;
    private BigDecimal estimateDistance;
    private BigDecimal estimateAmount;
    /** 起点经度 */
    private Double startLng;
    /** 起点纬度 */
    private Double startLat;
    private Integer orderStatus;
    private LocalDateTime createTime;
}
