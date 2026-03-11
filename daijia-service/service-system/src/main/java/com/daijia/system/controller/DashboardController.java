package com.daijia.system.controller;

import com.daijia.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 仪表板统计接口
 */
@Tag(name = "仪表板", description = "数据统计概览")
@RestController
@RequiredArgsConstructor
public class DashboardController {

    /**
     * 前端管理后台调用的统计数据接口 (GET /system/dashboard/stats)
     */
    @Operation(summary = "获取仪表盘统计数据")
    @GetMapping("/system/dashboard/stats")
    public Result<Map<String, Object>> dashboardStats() {
        Map<String, Object> data = new HashMap<>();
        data.put("todayOrderCount", 56);
        data.put("orderChange", 12);
        data.put("todayIncome", 12680.50);
        data.put("incomeChange", 8);
        data.put("onlineDriverCount", 48);
        data.put("activePassengerCount", 320);
        data.put("orderTrend", new int[]{45, 52, 48, 56, 62, 58, 71});
        data.put("trendDates", new String[]{"03-01", "03-02", "03-03", "03-04", "03-05", "03-06", "03-07"});
        Map<String, Object> statusDist = new HashMap<>();
        statusDist.put("waiting", 8);
        statusDist.put("driving", 15);
        statusDist.put("finished", 30);
        statusDist.put("cancelled", 3);
        data.put("orderStatusDist", statusDist);
        return Result.ok(data);
    }

    /**
     * 原有概览接口 (GET /sys/dashboard/overview)
     */
    @Operation(summary = "获取统计概览数据")
    @GetMapping("/sys/dashboard/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalOrders", 1280);
        data.put("todayOrders", 56);
        data.put("totalDrivers", 320);
        data.put("activeDrivers", 48);
        data.put("totalPassengers", 4520);
        data.put("todayIncome", new BigDecimal("12680.50"));
        data.put("totalIncome", new BigDecimal("528960.00"));
        data.put("pendingAuth", 12);
        return Result.ok(data);
    }

    @Operation(summary = "获取近7天订单趋势")
    @GetMapping("/sys/dashboard/order-trend")
    public Result<Map<String, Object>> orderTrend() {
        Map<String, Object> data = new HashMap<>();
        data.put("dates", new String[]{"03-01", "03-02", "03-03", "03-04", "03-05", "03-06", "03-07"});
        data.put("counts", new int[]{45, 52, 48, 56, 62, 58, 71});
        data.put("amounts", new double[]{8920.5, 10240.0, 9560.0, 11280.5, 12480.0, 11640.0, 14200.0});
        return Result.ok(data);
    }

    @Operation(summary = "获取收入统计")
    @GetMapping("/sys/dashboard/income-stats")
    public Result<Map<String, Object>> incomeStats() {
        Map<String, Object> data = new HashMap<>();
        data.put("todayIncome", 12680.50);
        data.put("weekIncome", 78420.00);
        data.put("monthIncome", 320560.00);
        data.put("platformFee", 64112.00);
        data.put("driverIncome", 256448.00);
        return Result.ok(data);
    }
}
