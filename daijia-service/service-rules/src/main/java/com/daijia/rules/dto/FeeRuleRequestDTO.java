package com.daijia.rules.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 计费规则请求DTO
 */
@Data
@Builder
public class FeeRuleRequestDTO {

    private Long    orderId;
    /** 实际里程(km) */
    private BigDecimal actualDistance;
    /** 等候时间(分钟) */
    private Integer waitingMinute;
    /** 代驾开始小时(0-23) */
    private Integer startHour;
    /** 代驾开始时间 */
    private java.time.LocalDateTime serviceStartTime;
    /** 代驾结束时间 */
    private java.time.LocalDateTime serviceEndTime;
    /** 司机到达时间 */
    private java.time.LocalDateTime driverArriveTime;
}
