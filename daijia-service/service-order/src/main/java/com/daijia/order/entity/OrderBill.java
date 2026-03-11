package com.daijia.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单账单实体
 */
@Data
@TableName("order_bill")
public class OrderBill {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private String orderNo;
    /** 起步费 */
    private BigDecimal baseFee;
    /** 里程费 */
    private BigDecimal distanceFee;
    /** 等候费 */
    private BigDecimal waitingFee;
    /** 远途费 */
    private BigDecimal longDistanceFee;
    /** 夜间费 */
    private BigDecimal nightFee;
    /** 总金额 */
    private BigDecimal totalAmount;
    /** 实付金额 */
    private BigDecimal payAmount;
    /** 实际里程 */
    private BigDecimal actualDistance;
    /** 等候时间（分钟） */
    private Integer waitingMinute;
    /** 实际服务时长（分钟） */
    private Integer actualMinute;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
