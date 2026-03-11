package com.daijia.rules.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 计费规则响应DTO
 */
@Data
public class FeeRuleResponseDTO {
    /** 起步费 */
    private BigDecimal baseFee;
    /** 里程费 */
    private BigDecimal distanceFee;
    /** 等候费 */
    private BigDecimal waitingFee;
    /** 远途附加费 */
    private BigDecimal longDistanceFee;
    /** 夜间服务费 */
    private BigDecimal nightFee;
    /** 应付总金额 */
    private BigDecimal totalAmount;
    /** 实收金额（含优惠后） */
    private BigDecimal payAmount;
}
