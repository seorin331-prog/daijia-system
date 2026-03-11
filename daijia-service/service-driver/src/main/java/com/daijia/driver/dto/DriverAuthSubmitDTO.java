package com.daijia.driver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 司机认证提交DTO
 */
@Data
public class DriverAuthSubmitDTO {
    @NotBlank(message = "身份证正面照片不能为空")
    private String idCardFrontUrl;
    @NotBlank(message = "身份证背面照片不能为空")
    private String idCardBackUrl;
    @NotBlank(message = "驾驶证照片不能为空")
    private String driverLicenseUrl;
    @NotBlank(message = "行驶证照片不能为空")
    private String vehicleLicenseUrl;
    @NotBlank(message = "身份证号不能为空")
    private String idCardNo;
    @NotBlank(message = "驾驶证号不能为空")
    private String drivingLicenseNo;
    @NotBlank(message = "车牌号不能为空")
    private String vehiclePlate;
    private String vehicleBrand;
    private String vehicleModel;
    private String vehicleColor;
    private Integer vehicleYear;
}
