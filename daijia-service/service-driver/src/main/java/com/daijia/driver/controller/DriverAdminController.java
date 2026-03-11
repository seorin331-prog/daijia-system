package com.daijia.driver.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daijia.common.result.Result;
import com.daijia.driver.dto.DriverInfoDTO;
import com.daijia.driver.entity.DriverAuth;
import com.daijia.driver.entity.DriverInfo;
import com.daijia.driver.mapper.DriverAuthMapper;
import com.daijia.driver.mapper.DriverInfoMapper;
import com.daijia.driver.service.DriverInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 司机管理 - 管理后台接口
 */
@Tag(name = "司机管理(后台)", description = "管理员查询/审核司机")
@RestController
@RequestMapping("/driver/admin")
@RequiredArgsConstructor
public class DriverAdminController {

    private final DriverInfoService driverInfoService;
    private final DriverAuthMapper driverAuthMapper;
    private final DriverInfoMapper driverInfoMapper;

    @Operation(summary = "分页查询司机列表")
    @GetMapping("/page")
    public Result<IPage<DriverInfo>> pageDrivers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer authStatus,
            @RequestParam(required = false) Integer workStatus) {

        LambdaQueryWrapper<DriverInfo> wrapper = new LambdaQueryWrapper<DriverInfo>()
                .eq(DriverInfo::getIsDeleted, 0)
                .like(name != null && !name.isEmpty(), DriverInfo::getNickname, name)
                .eq(authStatus != null, DriverInfo::getAuthStatus, authStatus)
                .eq(workStatus != null, DriverInfo::getWorkStatus, workStatus)
                .orderByDesc(DriverInfo::getCreateTime);

        IPage<DriverInfo> result = driverInfoMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(result);
    }

    @Operation(summary = "获取司机详情")
    @GetMapping("/{driverId}")
    public Result<DriverInfoDTO> getDriverDetail(@PathVariable Long driverId) {
        return Result.ok(driverInfoService.getDriverInfo(driverId));
    }

    @Operation(summary = "获取待审核认证列表")
    @GetMapping("/auth/pending")
    public Result<IPage<DriverAuth>> pendingAuthList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false, defaultValue = "1") Integer authStatus) {

        LambdaQueryWrapper<DriverAuth> wrapper = new LambdaQueryWrapper<DriverAuth>()
                .eq(DriverAuth::getAuthStatus, authStatus)
                .orderByAsc(DriverAuth::getCreateTime);

        IPage<DriverAuth> result = driverAuthMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(result);
    }

    @Operation(summary = "审核司机认证")
    @PostMapping("/{driverId}/audit")
    public Result<Void> auditDriver(
            @PathVariable Long driverId,
            @RequestParam Integer auditResult,
            @RequestParam(required = false) String rejectReason) {
        driverInfoService.auditAuth(driverId, auditResult, rejectReason, 1L);
        return Result.ok();
    }

    @Operation(summary = "禁用/启用司机账号")
    @PostMapping("/{driverId}/status")
    public Result<Void> updateStatus(@PathVariable Long driverId, @RequestParam Integer status) {
        DriverInfo driver = driverInfoService.getById(driverId);
        if (driver != null) {
            driver.setStatus(status);
            driverInfoService.updateById(driver);
        }
        return Result.ok();
    }
}
