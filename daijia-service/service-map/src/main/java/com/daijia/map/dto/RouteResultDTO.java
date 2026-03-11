package com.daijia.map.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 路线规划结果DTO
 */
@Data
public class RouteResultDTO {
    /** 距离（km） */
    private BigDecimal distance;
    /** 预计时间（分钟） */
    private Integer duration;
    private Double fromLng;
    private Double fromLat;
    private Double toLng;
    private Double toLat;
    /** 路线坐标点列表 [lng, lat] */
    private List<double[]> polyline;
}
