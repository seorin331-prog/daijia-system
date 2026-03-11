package com.daijia.rules.service;

import com.daijia.rules.dto.FeeRuleRequestDTO;
import com.daijia.rules.dto.FeeRuleResponseDTO;

import java.math.BigDecimal;

/**
 * 计费规则服务接口
 */
public interface FeeRuleService {

    /**
     * 计算实际费用（使用Drools规则引擎）
     */
    FeeRuleResponseDTO calculateFee(FeeRuleRequestDTO request);

    /**
     * 预估费用（下单前）
     */
    FeeRuleResponseDTO estimateFee(BigDecimal estimateDistance, Integer estimateMinute);
}
