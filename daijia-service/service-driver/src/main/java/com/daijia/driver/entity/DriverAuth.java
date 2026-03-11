package com.daijia.driver.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 司机认证信息实体
 */
@Data
@TableName("driver_auth")
public class DriverAuth {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long driverId;

    /** 身份证正面 */
    private String idCardFrontUrl;
    /** 身份证背面 */
    private String idCardBackUrl;
    /** 驾驶证 */
    private String driverLicenseUrl;
    /** 行驶证 */
    private String vehicleLicenseUrl;

    private String idCardNo;
    private String drivingLicenseNo;
    private String vehiclePlate;
    private String vehicleBrand;
    private String vehicleModel;
    private String vehicleColor;
    private Integer vehicleYear;

    /** 认证状态: 0待审核,1审核中,2已通过,3已拒绝 */
    private Integer authStatus;
    private String rejectReason;
    private Long auditorId;
    private LocalDateTime auditTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
