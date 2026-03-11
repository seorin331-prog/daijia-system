package com.daijia.monitor.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 监控记录DTO
 */
@Data
public class MonitorRecordDTO {
    private String id;
    private Long orderId;
    private Long driverId;
    private Long passengerId;
    private Integer recordType;
    private String audioUrl;
    private Integer audioDuration;
    private String textContent;
    private Integer auditStatus;
    private Integer riskLevel;
    private List<String> riskKeywords;
    private LocalDateTime createTime;
    private LocalDateTime auditTime;
}
