package com.daijia.system.dto;

import lombok.Data;

import java.util.List;

@Data
public class SysMenuDTO {
    private Long id;
    private Long parentId;
    private String menuName;
    private Integer menuType;
    private String path;
    private String component;
    private String icon;
    private String permission;
    private Integer sortOrder;
    private List<SysMenuDTO> children;
}
