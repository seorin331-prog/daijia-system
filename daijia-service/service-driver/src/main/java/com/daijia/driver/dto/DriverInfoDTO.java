package com.daijia.driver.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DriverInfoDTO {
    private Long id;
    private String openid;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private Integer authStatus;
    private Integer workStatus;
    private Integer totalOrder;
    private BigDecimal totalScore;
    private String idCardNo;
    private String drivingLicense;
}
