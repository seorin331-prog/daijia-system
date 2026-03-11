package com.daijia.rules.controller;

import com.daijia.common.result.Result;
import com.daijia.rules.dto.FeeRuleRequestDTO;
import com.daijia.rules.dto.FeeRuleResponseDTO;
import com.daijia.rules.service.FeeRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 计费规则服务接口
 */
@Tag(name = "计费规则", description = "Drools计费规则引擎")
@RestController
@RequestMapping("/rules")
@RequiredArgsConstructor
public class FeeRuleController {

    private final FeeRuleService feeRuleService;

    @Operation(summary = "计算实际费用")
    @PostMapping("/calculate-fee")
    public Result<FeeRuleResponseDTO> calculateFee(@RequestBody FeeRuleRequestDTO request) {
        return Result.ok(feeRuleService.calculateFee(request));
    }

    @Operation(summary = "预估费用")
    @PostMapping("/estimate-fee")
    public Result<FeeRuleResponseDTO> estimateFee(@RequestParam BigDecimal distance,
                                                   @RequestParam Integer minute) {
        return Result.ok(feeRuleService.estimateFee(distance, minute));
    }

    @Operation(summary = "预估费用（小程序）")
    @GetMapping("/estimate-fee")
    public Result<FeeRuleResponseDTO> estimateFeeGet(@RequestParam("distance") BigDecimal distance,
                                                      @RequestParam(name = "duration", required = false) Integer duration,
                                                      @RequestParam(name = "minute", required = false) Integer minute) {
        int min = duration != null ? duration : (minute != null ? minute : 0);
        return Result.ok(feeRuleService.estimateFee(distance, min));
    }

    // 内部接口（Feign调用）
    @PostMapping("/inner/calculate-fee")
    public FeeRuleResponseDTO calculateFeeInner(@RequestBody FeeRuleRequestDTO request) {
        return feeRuleService.calculateFee(request);
    }

    @PostMapping("/inner/estimate-fee")
    public FeeRuleResponseDTO estimateFeeInner(@RequestParam("distance") BigDecimal distance,
                                                @RequestParam("minute") Integer minute) {
        return feeRuleService.estimateFee(distance, minute);
    }
}
