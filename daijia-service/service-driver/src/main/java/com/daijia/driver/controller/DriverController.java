package com.daijia.driver.controller;

import com.daijia.common.result.Result;
import com.daijia.common.utils.UserContext;
import com.daijia.driver.dto.*;
import com.daijia.driver.service.DriverInfoService;
import com.daijia.driver.service.MinioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 司机管理接口
 */
@Tag(name = "司机管理", description = "司机信息/认证/位置")
@RestController
@RequestMapping("/driver")
@RequiredArgsConstructor
public class DriverController {

    private final DriverInfoService driverInfoService;
    private final MinioService minioService;

    @Operation(summary = "获取司机信息")
    @GetMapping("/info")
    public Result<DriverInfoDTO> getDriverInfo() {
        return Result.ok(driverInfoService.getDriverInfo(UserContext.getUserId()));
    }

    @Operation(summary = "提交认证资料")
    @PostMapping("/auth/submit")
    public Result<Void> submitAuth(@Valid @RequestBody DriverAuthSubmitDTO dto) {
        driverInfoService.submitAuth(UserContext.getUserId(), dto);
        return Result.ok();
    }

    record WorkStatusBody(Integer workStatus, Double longitude, Double latitude) {}
    record LocationBody(Double longitude, Double latitude) {}

    @Operation(summary = "更新工作状态（上线/下线）")
    @PostMapping("/status")
    public Result<Void> updateWorkStatus(@RequestBody WorkStatusBody body) {
        driverInfoService.updateWorkStatus(UserContext.getUserId(),
                body.workStatus(), body.longitude(), body.latitude());
        return Result.ok();
    }

    @Operation(summary = "更新实时位置")
    @PostMapping("/location")
    public Result<Void> updateLocation(@RequestBody LocationBody body) {
        driverInfoService.updateLocation(UserContext.getUserId(),
                body.longitude(), body.latitude());
        return Result.ok();
    }

    @Operation(summary = "获取司机当前位置（乘客查看）")
    @GetMapping("/{driverId}/location")
    public Result<DriverLocationDTO> getDriverLocation(@PathVariable Long driverId) {
        return Result.ok(driverInfoService.getDriverLocation(driverId));
    }

    @Operation(summary = "司机统计数据")
    @GetMapping("/statistics")
    public Result<DriverStatisticsDTO> getStatistics() {
        return Result.ok(driverInfoService.getDriverStatistics(UserContext.getUserId()));
    }

    @Operation(summary = "上传认证文件（身份证/驾驶证/行驶证）")
    @PostMapping("/upload")
    public Result<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "auth") String type) {
        String url = minioService.uploadFile(file, "driver/" + type);
        return Result.ok(url);
    }

    @Operation(summary = "司机今日统计（小程序首页）")
    @GetMapping("/stats/today")
    public Result<java.util.Map<String, Object>> getTodayStats() {
        DriverStatisticsDTO stats = driverInfoService.getDriverStatistics(UserContext.getUserId());
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("orderCount",   stats.getTodayOrders()  != null ? stats.getTodayOrders()  : 0);
        result.put("income",       stats.getTodayIncome()  != null ? stats.getTodayIncome().toPlainString()  : "0.00");
        result.put("onlineHours",  0);
        return Result.ok(result);
    }
}
