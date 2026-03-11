package com.daijia.driver.dto;

import lombok.Data;

/**
 * 司机位置DTO
 */
@Data
public class DriverLocationDTO {
    private Long driverId;
    private Double longitude;
    private Double latitude;
    private Long updateTime;
}
