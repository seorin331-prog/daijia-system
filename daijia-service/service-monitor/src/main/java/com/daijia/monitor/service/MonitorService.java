package com.daijia.monitor.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 监控服务接口
 */
public interface MonitorService {

    /**
     * 上传录音文件（MultipartFile → MinIO）并保存监控记录
     */
    String uploadAudio(Long orderId, Long driverId, Long passengerId,
                       MultipartFile audioFile, int audioDuration);

    /**
     * 保存监控录音记录（已有URL时调用）
     */
    void saveMonitorRecord(Long orderId, Long driverId, Long passengerId,
                           String audioUrl, int audioDuration);

    /**
     * 文本内容审核（关键词检测）
     */
    void auditTextContent(String recordId, String textContent);

    /**
     * 追加 GPS 轨迹点（代驾行程中实时调用）
     *
     * @param points        坐标列表，每项为 [lng, lat] 或 [lng, lat, speed]
     * @param totalDistance 当前累计里程(km)
     */
    void saveLocationTrack(Long orderId, Long driverId,
                           List<double[]> points, double totalDistance);

    /**
     * 结束轨迹记录（订单完成时调用）
     */
    void finishLocationTrack(Long orderId);
}
