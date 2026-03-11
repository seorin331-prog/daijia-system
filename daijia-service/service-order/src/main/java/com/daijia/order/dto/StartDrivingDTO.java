package com.daijia.order.dto;

import lombok.Data;

/**
 * 开始代驾DTO（录入车辆信息）
 */
@Data
public class StartDrivingDTO {
    private String carPlate;
    private String carBrand;
}
