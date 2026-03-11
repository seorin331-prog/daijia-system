package com.daijia.order.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单详情（富结构，供等待页轮询使用）
 */
@Data
public class OrderDetailVO {

    private Long id;
    private String orderNo;
    private Integer orderStatus;
    private Integer payStatus;
    private String startLocation;
    private String endLocation;
    private BigDecimal estimateDistance;
    private Integer estimateMinute;
    private BigDecimal estimateAmount;
    private BigDecimal actualDistance;
    private BigDecimal actualAmount;
    private String carPlate;
    private String carBrand;
    private Long driverId;
    private LocalDateTime createTime;

    /** 司机实时经纬度（从Redis读取） */
    private Double driverLng;
    private Double driverLat;

    /** 司机简要信息（接单后填充） */
    private DriverInfo driverInfo;

    /** 账单明细（完成后填充） */
    private BillInfo bill;

    @Data
    public static class DriverInfo {
        private String avatarUrl;
        private String nickname;
        private Double score;
        private Integer totalOrder;
        private String carPlate;
        private String carBrand;
    }

    @Data
    public static class BillInfo {
        private BigDecimal baseFee;
        private BigDecimal distanceFee;
        private BigDecimal waitingFee;
        private BigDecimal longDistanceFee;
        private BigDecimal nightFee;
        private BigDecimal payAmount;
        private BigDecimal actualDistance;
    }
}
