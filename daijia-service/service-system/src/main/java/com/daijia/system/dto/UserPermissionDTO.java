package com.daijia.system.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserPermissionDTO {
    private List<SysMenuDTO> menus;
    private List<String> permissions;
}
