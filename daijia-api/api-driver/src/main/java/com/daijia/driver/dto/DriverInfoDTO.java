package com.daijia.driver.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 司机信息DTO
 */
@Data
public class DriverInfoDTO {
    private Long id;
    private String openid;
    private String nickname;
    private String avatarUrl;
    private String phone;
    /** 认证状态: 0未认证,1认证中,2已认证,3认证失败 */
    private Integer authStatus;
    /** 工作状态: 0下线,1空闲,2接单中 */
    private Integer workStatus;
    private Integer totalOrder;
    private BigDecimal totalScore;
    private String idCardNo;
    private String drivingLicense;
}
