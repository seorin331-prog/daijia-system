package com.daijia.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.daijia.common.result.Result;
import com.daijia.common.utils.UserContext;
import com.daijia.system.dto.*;
import com.daijia.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统用户管理接口
 */
@Tag(name = "系统用户管理", description = "管理员账号/角色/权限")
@RestController
@RequestMapping("/sys/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @Operation(summary = "管理员登录")
    @PostMapping("/login")
    public Result<SysUserDTO> login(@RequestParam String username,
                                     @RequestParam String password) {
        return Result.ok(sysUserService.login(username, password));
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public Result<UserPermissionDTO> getUserInfo() {
        Long userId = UserContext.getUserId();
        return Result.ok(sysUserService.getUserPermissions(userId));
    }

    @Operation(summary = "分页查询用户")
    @GetMapping("/page")
    public Result<IPage<SysUserDTO>> pageUsers(SysUserQueryDTO query) {
        return Result.ok(sysUserService.pageUsers(query));
    }

    @Operation(summary = "创建用户")
    @PostMapping
    public Result<Void> createUser(@Valid @RequestBody CreateUserDTO dto) {
        sysUserService.createUser(dto);
        return Result.ok();
    }

    @Operation(summary = "分配角色")
    @PostMapping("/{userId}/roles")
    public Result<Void> assignRoles(@PathVariable Long userId,
                                     @RequestBody List<Long> roleIds) {
        sysUserService.assignRoles(userId, roleIds);
        return Result.ok();
    }

    @Operation(summary = "获取用户权限")
    @GetMapping("/permissions")
    public Result<UserPermissionDTO> getUserPermissions() {
        return Result.ok(sysUserService.getUserPermissions(UserContext.getUserId()));
    }

    @Operation(summary = "导出用户Excel")
    @GetMapping("/export")
    public void exportUsers(SysUserQueryDTO query, HttpServletResponse response) throws Exception {
        byte[] data = sysUserService.exportUsers(query);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=users.xlsx");
        response.getOutputStream().write(data);
    }
}
