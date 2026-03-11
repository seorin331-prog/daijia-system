package com.daijia.map.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 路线计算结果DTO
 */
@Data
public class RouteResultDTO {
    /** 距离（km） */
    private BigDecimal distance;
    /** 预计时间（分钟） */
    private Integer duration;
    /** 路线概述 */
    private String routeSummary;
    /** 起点地址 */
    private String startAddress;
    /** 终点地址 */
    private String endAddress;
}
