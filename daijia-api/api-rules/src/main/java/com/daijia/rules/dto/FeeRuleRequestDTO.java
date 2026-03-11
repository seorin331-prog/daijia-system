package com.daijia.rules.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计费规则请求DTO
 */
@Data
@Builder
public class FeeRuleRequestDTO {
    private Long orderId;
    /** 实际里程(km) */
    private BigDecimal actualDistance;
    /** 等候时间(分钟) */
    private Integer waitingMinute;
    /** 代驾开始小时(0-23) */
    private Integer startHour;
    private LocalDateTime serviceStartTime;
    private LocalDateTime serviceEndTime;
    private LocalDateTime driverArriveTime;
}
