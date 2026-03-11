package com.daijia.payment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付信息实体
 */
@Data
@TableName("payment_info")
public class PaymentInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private String orderNo;
    private Long passengerId;
    /** 商户订单号 */
    private String outTradeNo;
    /** 微信交易号 */
    private String wxTransactionId;
    private BigDecimal payAmount;
    /** 支付状态: 0待支付,1已支付,2已退款 */
    private Integer payStatus;
    private LocalDateTime payTime;
    /** 退款金额 */
    private BigDecimal refundAmount;
    /** 退款时间 */
    private LocalDateTime refundTime;
    /** 退款原因 */
    private String refundReason;
    private LocalDateTime expireTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
