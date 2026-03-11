package com.daijia.system.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SysUserDTO {
    private Long id;
    private String username;
    private String realName;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
}
