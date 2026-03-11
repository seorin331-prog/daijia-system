package com.daijia.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@TableName("order_info")
public class OrderInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long passengerId;
    private Long driverId;
    private String startLocation;
    private String endLocation;
    private BigDecimal estimateDistance;
    private Integer estimateMinute;
    private BigDecimal estimateAmount;
    private BigDecimal actualDistance;
    private BigDecimal actualAmount;

    /** 订单状态: 1待接单,2已接单,3司机到达,4代驾中,5已完成,6已取消,7超时取消 */
    private Integer orderStatus;
    /** 支付状态: 0未支付,1已支付,2已退款 */
    private Integer payStatus;
    private Integer payType;
    private LocalDateTime payTime;
    private String carPlate;
    private String carBrand;
    private LocalDateTime driverArriveTime;
    private LocalDateTime serviceStartTime;
    private LocalDateTime serviceEndTime;
    private String passengerRemark;
    private String cancelReason;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
