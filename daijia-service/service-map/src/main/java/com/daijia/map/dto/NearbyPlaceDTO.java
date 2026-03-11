package com.daijia.map.dto;

import lombok.Data;

/**
 * 附近地点DTO
 */
@Data
public class NearbyPlaceDTO {
    private String name;
    private String address;
    private Double lng;
    private Double lat;
}
