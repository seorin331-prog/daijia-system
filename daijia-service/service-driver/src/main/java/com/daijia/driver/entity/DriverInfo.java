package com.daijia.driver.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 司机信息实体
 */
@Data
@TableName("driver_info")
public class DriverInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String openid;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private String idCardNo;
    private String drivingLicense;

    /** 认证状态: 0未认证,1认证中,2已认证,3认证失败 */
    private Integer authStatus;
    /** 工作状态: 0下线,1空闲,2接单中 */
    private Integer workStatus;
    /** 账号状态: 1正常,0禁用 */
    private Integer status;

    private Integer totalOrder;
    private BigDecimal totalScore;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
