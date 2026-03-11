package com.daijia.passenger.dto;

import lombok.Data;

/**
 * 乘客信息DTO
 */
@Data
public class PassengerInfoDTO {
    private Long id;
    private String openid;
    private String nickname;
    private String avatarUrl;
    private String phone;
    /** 状态: 1正常,0禁用 */
    private Integer status;
}
