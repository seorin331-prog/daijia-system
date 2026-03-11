package com.daijia.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.daijia.system.dto.*;
import com.daijia.system.entity.SysUser;

import java.util.List;

/**
 * 系统用户服务接口
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 管理员登录
     */
    SysUserDTO login(String username, String password);

    /**
     * 分页查询用户列表
     */
    IPage<SysUserDTO> pageUsers(SysUserQueryDTO query);

    /**
     * 创建用户
     */
    void createUser(CreateUserDTO dto);

    /**
     * 获取用户权限
     */
    UserPermissionDTO getUserPermissions(Long userId);

    /**
     * 分配角色
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 导出用户Excel
     */
    byte[] exportUsers(SysUserQueryDTO query);

    /**
     * 根据ID获取用户
     */
    SysUserDTO getUserById(Long userId);
}
