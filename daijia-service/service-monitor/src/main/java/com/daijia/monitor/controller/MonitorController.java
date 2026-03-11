package com.daijia.monitor.controller;

import com.daijia.common.result.Result;
import com.daijia.monitor.entity.LocationTrack;
import com.daijia.monitor.entity.MonitorRecord;
import com.daijia.monitor.repository.LocationTrackRepository;
import com.daijia.monitor.repository.MonitorRecordRepository;
import com.daijia.monitor.service.MonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 监控服务接口
 */
@Tag(name = "监控管理", description = "录音/轨迹/风险审核")
@RestController
@RequestMapping("/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService            monitorService;
    private final MonitorRecordRepository   monitorRepository;
    private final LocationTrackRepository   locationTrackRepository;

    // ===================== 录音监控 =====================

    @Operation(summary = "上传监控录音文件到MinIO并保存记录")
    @PostMapping("/upload-audio")
    public Result<String> uploadAudio(
            @RequestParam("file")        MultipartFile audioFile,
            @RequestParam Long           orderId,
            @RequestParam Long           driverId,
            @RequestParam Long           passengerId,
            @RequestParam(defaultValue = "0") Integer duration) {
        String audioUrl = monitorService.uploadAudio(orderId, driverId, passengerId, audioFile, duration);
        return Result.ok(audioUrl);
    }

    @Operation(summary = "保存监控录音（已有URL时调用）")
    @PostMapping("/record")
    public Result<Void> saveRecord(
            @RequestParam Long    orderId,
            @RequestParam Long    driverId,
            @RequestParam Long    passengerId,
            @RequestParam String  audioUrl,
            @RequestParam Integer duration) {
        monitorService.saveMonitorRecord(orderId, driverId, passengerId, audioUrl, duration);
        return Result.ok();
    }

    @Operation(summary = "文本内容审核")
    @PostMapping("/audit")
    public Result<Void> auditContent(
            @RequestParam String recordId,
            @RequestParam String textContent) {
        monitorService.auditTextContent(recordId, textContent);
        return Result.ok();
    }

    @Operation(summary = "查询订单监控记录")
    @GetMapping("/order/{orderId}")
    public Result<List<MonitorRecord>> getOrderRecords(@PathVariable Long orderId) {
        return Result.ok(monitorRepository.findByOrderId(orderId));
    }

    @Operation(summary = "查询高风险记录")
    @GetMapping("/risk")
    public Result<List<MonitorRecord>> getRiskRecords(
            @RequestParam(defaultValue = "2") Integer level) {
        return Result.ok(monitorRepository.findByRiskLevelGreaterThanEqual(level));
    }

    // ===================== GPS 轨迹 =====================

    @Operation(summary = "上报GPS轨迹点（代驾行程中实时调用）")
    @PostMapping("/track/point")
    public Result<Void> addTrackPoint(
            @RequestParam Long   orderId,
            @RequestParam Long   driverId,
            @RequestParam Double lng,
            @RequestParam Double lat,
            @RequestParam(defaultValue = "0.0") Double speed,
            @RequestParam(defaultValue = "0.0") Double totalDistance) {
        monitorService.saveLocationTrack(orderId, driverId,
                List.of(new double[]{lng, lat, speed}), totalDistance);
        return Result.ok();
    }

    @Operation(summary = "查询订单行程轨迹")
    @GetMapping("/track/order/{orderId}")
    public Result<LocationTrack> getTrack(@PathVariable Long orderId) {
        return Result.ok(locationTrackRepository.findByOrderId(orderId).orElse(null));
    }

    @Operation(summary = "结束轨迹记录（订单完成时调用）")
    @PostMapping("/track/finish")
    public Result<Void> finishTrack(@RequestParam Long orderId) {
        monitorService.finishLocationTrack(orderId);
        return Result.ok();
    }
}
