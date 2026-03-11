package com.daijia.rules.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 计费规则响应DTO - Drools规则将修改此对象
 */
@Data
public class FeeRuleResponseDTO {

    /** 起步费 */
    private BigDecimal baseFee      = BigDecimal.ZERO;
    /** 里程费 */
    private BigDecimal distanceFee  = BigDecimal.ZERO;
    /** 等候费 */
    private BigDecimal waitingFee   = BigDecimal.ZERO;
    /** 远途附加费 */
    private BigDecimal longDistanceFee = BigDecimal.ZERO;
    /** 夜间附加费 */
    private BigDecimal nightFee     = BigDecimal.ZERO;
    /** 其他费用 */
    private BigDecimal otherFee     = BigDecimal.ZERO;
    /** 应付总金额 */
    private BigDecimal totalAmount  = BigDecimal.ZERO;
    /** 优惠金额 */
    private BigDecimal favourAmount = BigDecimal.ZERO;
    /** 实付金额 */
    private BigDecimal payAmount    = BigDecimal.ZERO;
}
