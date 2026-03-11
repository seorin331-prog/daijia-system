package com.daijia.system.dto;

import lombok.Data;

@Data
public class SysUserQueryDTO {
    private Integer page = 1;
    private Integer size = 10;
    private String username;
    private String realName;
    private Integer status;
}
