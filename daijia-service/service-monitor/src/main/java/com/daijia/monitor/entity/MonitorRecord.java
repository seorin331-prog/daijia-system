package com.daijia.monitor.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 监控记录实体 - MongoDB
 */
@Data
@Document(collection = "monitor_record")
public class MonitorRecord {

    @Id
    private String id;

    private Long orderId;
    private String orderNo;
    private Long driverId;
    private Long passengerId;

    /** 记录类型: 1录音, 2文字 */
    private Integer recordType;

    /** 录音文件URL (MinIO) */
    private String audioUrl;

    /** 录音时长(秒) */
    private Integer audioDuration;

    /** 语音转文字内容 */
    private String textContent;

    /** 审核状态: 0待审核, 1通过, 2违规 */
    private Integer auditStatus;

    /** 风险等级: 0正常, 1低, 2中, 3高 */
    private Integer riskLevel;

    /** 命中风险关键词 */
    private List<String> riskKeywords;

    /** 审核结果描述 */
    private String auditResult;

    private LocalDateTime createTime;
    private LocalDateTime auditTime;
}
