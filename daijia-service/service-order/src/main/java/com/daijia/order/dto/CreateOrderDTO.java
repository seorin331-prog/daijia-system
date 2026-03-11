package com.daijia.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建订单DTO
 */
@Data
public class CreateOrderDTO {
    private Long passengerId; // 由服务端从JWT中提取，不由客户端传入
    @NotBlank
    private String startLocation;
    @NotBlank
    private String endLocation;
    @NotNull
    private Double startLng;
    @NotNull
    private Double startLat;
    @NotNull
    private Double endLng;
    @NotNull
    private Double endLat;
    private BigDecimal estimateDistance;
    private Integer estimateMinute;
    private BigDecimal estimateAmount;
}
