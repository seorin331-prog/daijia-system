package com.daijia.rules.api;

import com.daijia.rules.dto.FeeRuleRequestDTO;
import com.daijia.rules.dto.FeeRuleResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 计费规则服务Feign熔断降级
 */
@Slf4j
@Component
public class FeeRuleFeignClientFallback implements FeeRuleFeignClient {

    @Override
    public FeeRuleResponseDTO calculateFee(FeeRuleRequestDTO request) {
        log.error("service-rules calculateFee fallback");
        return buildDefault();
    }

    @Override
    public FeeRuleResponseDTO estimateFee(BigDecimal distance, Integer minute) {
        log.error("service-rules estimateFee fallback");
        return buildDefault();
    }

    private FeeRuleResponseDTO buildDefault() {
        FeeRuleResponseDTO r = new FeeRuleResponseDTO();
        r.setBaseFee(BigDecimal.ZERO);
        r.setDistanceFee(BigDecimal.ZERO);
        r.setWaitingFee(BigDecimal.ZERO);
        r.setLongDistanceFee(BigDecimal.ZERO);
        r.setNightFee(BigDecimal.ZERO);
        r.setTotalAmount(BigDecimal.ZERO);
        r.setPayAmount(BigDecimal.ZERO);
        return r;
    }
}
