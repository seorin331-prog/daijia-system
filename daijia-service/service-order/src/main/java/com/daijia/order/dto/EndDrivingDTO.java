package com.daijia.order.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 结束代驾DTO
 */
@Data
public class EndDrivingDTO {
    /** 实际里程（km） */
    private BigDecimal actualDistance;
    /** 等候时间（分钟） */
    private Integer waitingMinute;
}
