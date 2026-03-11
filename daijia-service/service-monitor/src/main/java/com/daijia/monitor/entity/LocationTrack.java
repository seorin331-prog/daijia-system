package com.daijia.monitor.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 定位轨迹实体 - MongoDB
 */
@Data
@Document(collection = "location_track")
public class LocationTrack {

    @Id
    private String id;

    private Long orderId;
    private String orderNo;
    private Long driverId;

    /** 总里程(km) */
    private Double totalDistance;

    /** 轨迹点列表 */
    private List<TrackPoint> points;

    /** 状态: 0记录中, 1已完成 */
    private Integer status;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @Data
    public static class TrackPoint {
        /** 经度 */
        private Double lng;
        /** 纬度 */
        private Double lat;
        /** 速度(km/h) */
        private Double speed;
        /** 方向角(0-360) */
        private Double direction;
        /** 海拔(m) */
        private Double altitude;
        /** 时间戳 */
        private LocalDateTime timestamp;
    }
}
