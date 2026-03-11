package com.daijia.map.dto;

import lombok.Data;

@Data
public class PlanRouteRequestDTO {
    private Double fromLng;
    private Double fromLat;
    private Double toLng;
    private Double toLat;
}
