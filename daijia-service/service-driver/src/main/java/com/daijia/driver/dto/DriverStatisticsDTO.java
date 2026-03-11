package com.daijia.driver.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 司机统计数据DTO
 */
@Data
public class DriverStatisticsDTO {
    private Long driverId;
    /** 今日接单数 */
    private Integer todayOrders;
    /** 本月接单数 */
    private Integer monthOrders;
    /** 总接单数 */
    private Integer totalOrders;
    /** 今日收入 */
    private BigDecimal todayIncome;
    /** 本月收入 */
    private BigDecimal monthIncome;
    /** 总收入 */
    private BigDecimal totalIncome;
    /** 综合评分 */
    private BigDecimal averageScore;
    /** 完成率 */
    private BigDecimal completionRate;
}
