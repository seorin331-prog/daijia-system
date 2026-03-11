package com.daijia.payment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单分账实体
 */
@Data
@TableName("order_profit_sharing")
public class OrderProfitSharing {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private String orderNo;
    private Long driverId;
    /** 司机 openid（微信分账接收方） */
    private String driverOpenid;
    /** 支付总金额 */
    private BigDecimal payAmount;
    /** 平台服务费（20%） */
    private BigDecimal platformFee;
    /** 司机收入（80%） */
    private BigDecimal driverAmount;
    /** 司机奖励 */
    private BigDecimal driverBonus;
    /** 微信交易号 */
    private String wxTransactionId;
    /** 微信分账号 */
    private String wxSharingNo;
    /** 分账状态: 0待分账,1分账中,2分账完成,3分账失败 */
    private Integer sharingStatus;
    private LocalDateTime sharingTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
