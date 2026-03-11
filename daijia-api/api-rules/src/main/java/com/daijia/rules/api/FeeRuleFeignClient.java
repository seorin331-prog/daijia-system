package com.daijia.rules.api;

import com.daijia.rules.dto.FeeRuleRequestDTO;
import com.daijia.rules.dto.FeeRuleResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * 计费规则服务 Feign 客户端接口
 */
@FeignClient(name = "service-rules", fallback = FeeRuleFeignClientFallback.class)
public interface FeeRuleFeignClient {

    /**
     * 计算实际费用
     */
    @PostMapping("/rules/inner/calculate-fee")
    FeeRuleResponseDTO calculateFee(@RequestBody FeeRuleRequestDTO request);

    /**
     * 预估费用（下单前）
     */
    @PostMapping("/rules/inner/estimate-fee")
    FeeRuleResponseDTO estimateFee(@RequestParam("distance") BigDecimal distance,
                                   @RequestParam("minute") Integer minute);
}
