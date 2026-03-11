package com.daijia.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daijia.common.result.Result;
import com.daijia.system.entity.SysMenu;
import com.daijia.system.entity.SysOperationLog;
import com.daijia.system.entity.SysRole;
import com.daijia.system.mapper.SysMenuMapper;
import com.daijia.system.mapper.SysOperationLogMapper;
import com.daijia.system.mapper.SysRoleMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色/菜单/日志管理接口
 */
@Tag(name = "系统管理", description = "角色/菜单/操作日志")
@RestController
@RequiredArgsConstructor
public class SysManageController {

    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysOperationLogMapper sysOperationLogMapper;

    @Operation(summary = "获取角色列表")
    @GetMapping("/sys/role/list")
    public Result<List<SysRole>> getRoleList() {
        List<SysRole> roles = sysRoleMapper.selectList(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getIsDeleted, 0)
                        .orderByAsc(SysRole::getId));
        return Result.ok(roles);
    }

    @Operation(summary = "获取菜单树")
    @GetMapping("/sys/menu/tree")
    public Result<List<SysMenu>> getMenuTree() {
        List<SysMenu> menus = sysMenuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getIsDeleted, 0)
                        .orderByAsc(SysMenu::getSortOrder));
        return Result.ok(menus);
    }

    @Operation(summary = "操作日志分页查询")
    @GetMapping("/sys/log/page")
    public Result<IPage<SysOperationLog>> logPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String module) {
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<SysOperationLog>()
                .like(username != null && !username.isEmpty(), SysOperationLog::getUsername, username)
                .like(module != null && !module.isEmpty(), SysOperationLog::getModule, module)
                .orderByDesc(SysOperationLog::getCreateTime);
        return Result.ok(sysOperationLogMapper.selectPage(new Page<>(page, size), wrapper));
    }
}
