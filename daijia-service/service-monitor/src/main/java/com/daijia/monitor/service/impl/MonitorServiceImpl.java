package com.daijia.monitor.service.impl;

import com.daijia.monitor.dto.MonitorRecordDTO;
import com.daijia.monitor.entity.LocationTrack;
import com.daijia.monitor.entity.MonitorRecord;
import com.daijia.monitor.repository.LocationTrackRepository;
import com.daijia.monitor.repository.MonitorRecordRepository;
import com.daijia.monitor.service.MinioService;
import com.daijia.monitor.service.MonitorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 代驾监控服务 - 录音上传 + 文本审核 + GPS轨迹
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MonitorServiceImpl implements MonitorService {

    private final MonitorRecordRepository monitorRepository;
    private final LocationTrackRepository locationTrackRepository;
    private final RabbitTemplate          rabbitTemplate;
    private final MinioService            minioService;

    /** 风险关键词列表 */
    private static final List<String> RISK_KEYWORDS = Arrays.asList(
            "威胁", "恐吓", "骚扰", "危险", "报警", "救命"
    );

    /**
     * 上传录音文件并保存监控记录
     */
    @Override
    public String uploadAudio(Long orderId, Long driverId, Long passengerId,
                              MultipartFile audioFile, int audioDuration) {
        // 上传到MinIO
        String audioUrl = minioService.uploadFile(audioFile, "monitor/" + orderId);

        // 保存记录
        saveMonitorRecord(orderId, driverId, passengerId, audioUrl, audioDuration);
        return audioUrl;
    }

    /**
     * 保存监控录音记录（已有URL时调用）
     */
    @Override
    public void saveMonitorRecord(Long orderId, Long driverId, Long passengerId,
                                   String audioUrl, int audioDuration) {
        MonitorRecord record = new MonitorRecord();
        record.setOrderId(orderId);
        record.setDriverId(driverId);
        record.setPassengerId(passengerId);
        record.setRecordType(1); // 录音
        record.setAudioUrl(audioUrl);
        record.setAudioDuration(audioDuration);
        record.setAuditStatus(0); // 待审核
        record.setRiskLevel(0);
        record.setCreateTime(LocalDateTime.now());

        monitorRepository.save(record);

        // 发送到MQ进行异步文本审核
        rabbitTemplate.convertAndSend("daijia.monitor.exchange",
                "monitor.audio.audit", record.getId());

        log.info("监控录音已保存: orderId={}, duration={}s, url={}", orderId, audioDuration, audioUrl);
    }

    /**
     * 文本内容审核（关键词检测）
     */
    @Override
    public void auditTextContent(String recordId, String textContent) {
        MonitorRecord record = monitorRepository.findById(recordId).orElse(null);
        if (record == null) return;

        record.setTextContent(textContent);

        // 关键词检测
        int riskLevel = 0;
        List<String> hitKeywords = RISK_KEYWORDS.stream()
                .filter(textContent::contains)
                .collect(Collectors.toList());

        if (!hitKeywords.isEmpty()) {
            riskLevel = hitKeywords.size() >= 3 ? 3 : hitKeywords.size() >= 2 ? 2 : 1;
            record.setRiskKeywords(hitKeywords);
            log.warn("监控记录[{}]命中风险关键词: {}", recordId, hitKeywords);
        }

        record.setRiskLevel(riskLevel);
        record.setAuditStatus(riskLevel > 0 ? 2 : 1); // 违规/通过
        record.setAuditTime(LocalDateTime.now());
        monitorRepository.save(record);

        if (riskLevel >= 2) {
            sendRiskAlert(record);
        }
    }

    /**
     * 追加轨迹点到 MongoDB（每次司机上报位置时调用）
     */
    @Override
    public void saveLocationTrack(Long orderId, Long driverId,
                                   List<double[]> points, double totalDistance) {
        // 查询已有轨迹，不存在则创建
        LocationTrack track = locationTrackRepository.findByOrderId(orderId).orElseGet(() -> {
            LocationTrack t = new LocationTrack();
            t.setOrderId(orderId);
            t.setDriverId(driverId);
            t.setStatus(0); // 记录中
            t.setStartTime(LocalDateTime.now());
            t.setCreateTime(LocalDateTime.now());
            t.setPoints(new ArrayList<>());
            return t;
        });

        // 将传入坐标列表转为 TrackPoint
        List<LocationTrack.TrackPoint> trackPoints = points.stream().map(p -> {
            LocationTrack.TrackPoint tp = new LocationTrack.TrackPoint();
            tp.setLng(p[0]);   // 经度
            tp.setLat(p[1]);   // 纬度
            tp.setSpeed(p.length > 2 ? p[2] : 0.0);
            tp.setTimestamp(LocalDateTime.now());
            return tp;
        }).collect(Collectors.toList());

        if (track.getPoints() == null) track.setPoints(new ArrayList<>());
        track.getPoints().addAll(trackPoints);
        track.setTotalDistance(totalDistance);
        track.setUpdateTime(LocalDateTime.now());

        locationTrackRepository.save(track);
        log.debug("GPS轨迹保存: orderId={}, newPoints={}, total={}km",
                orderId, points.size(), totalDistance);
    }

    /**
     * 结束轨迹记录
     */
    @Override
    public void finishLocationTrack(Long orderId) {
        locationTrackRepository.findByOrderId(orderId).ifPresent(track -> {
            track.setStatus(1); // 已完成
            track.setEndTime(LocalDateTime.now());
            track.setUpdateTime(LocalDateTime.now());
            locationTrackRepository.save(track);
            log.info("轨迹记录完成: orderId={}, totalPoints={}",
                    orderId, track.getPoints() != null ? track.getPoints().size() : 0);
        });
    }

    private void sendRiskAlert(MonitorRecord record) {
        log.error("高风险监控告警! orderId={}, riskLevel={}, keywords={}",
                record.getOrderId(), record.getRiskLevel(), record.getRiskKeywords());
        rabbitTemplate.convertAndSend("daijia.alert.exchange", "alert.risk", record);
    }
}
