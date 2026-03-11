package com.daijia.driver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daijia.common.enums.DriverWorkStatus;
import com.daijia.common.exception.BusinessException;
import com.daijia.common.result.ResultCode;
import com.daijia.driver.dto.*;
import com.daijia.driver.entity.DriverAuth;
import com.daijia.driver.entity.DriverInfo;
import com.daijia.driver.mapper.DriverAuthMapper;
import com.daijia.driver.mapper.DriverInfoMapper;
import com.daijia.driver.service.DriverInfoService;
import com.daijia.redis.utils.RedisGeoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 司机信息服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DriverInfoServiceImpl extends ServiceImpl<DriverInfoMapper, DriverInfo>
        implements DriverInfoService {

    private final DriverAuthMapper              driverAuthMapper;
    private final RedisGeoUtil                  redisGeoUtil;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitTemplate                rabbitTemplate;

    private static final String DRIVER_STATUS_KEY   = "daijia:driver:status:";
    private static final String DRIVER_INFO_KEY     = "daijia:driver:info:";
    private static final String DRIVER_LOCATION_KEY = "daijia:driver:location:";

    @Override
    public DriverInfoDTO getOrCreateByOpenid(String openid) {
        DriverInfo driver = this.getOne(new LambdaQueryWrapper<DriverInfo>()
                .eq(DriverInfo::getOpenid, openid));
        if (driver == null) {
            driver = new DriverInfo();
            driver.setOpenid(openid);
            driver.setAuthStatus(2); // 默认已认证，方便测试直接上线
            driver.setWorkStatus(0);
            driver.setStatus(1);
            driver.setTotalOrder(0);
            driver.setTotalScore(new BigDecimal("5.0"));
            driver.setCreateTime(LocalDateTime.now());
            driver.setUpdateTime(LocalDateTime.now());
            this.save(driver);
            log.info("新司机注册: openid={}, driverId={}", openid, driver.getId());
        }
        return toDTO(driver);
    }

    @Override
    public DriverInfoDTO getDriverInfo(Long driverId) {
        DriverInfo driver = this.getById(driverId);
        if (driver == null) throw new BusinessException(ResultCode.DRIVER_NOT_FOUND);
        return toDTO(driver);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAuth(Long driverId, DriverAuthSubmitDTO dto) {
        DriverInfo driver = this.getById(driverId);
        if (driver == null) throw new BusinessException(ResultCode.DRIVER_NOT_FOUND);
        if (driver.getAuthStatus() == 2) throw new BusinessException("您已完成认证，无需重复提交");

        DriverAuth auth = driverAuthMapper.selectOne(
                new LambdaQueryWrapper<DriverAuth>().eq(DriverAuth::getDriverId, driverId));
        if (auth == null) { auth = new DriverAuth(); auth.setDriverId(driverId); }

        auth.setIdCardFrontUrl(dto.getIdCardFrontUrl());
        auth.setIdCardBackUrl(dto.getIdCardBackUrl());
        auth.setDriverLicenseUrl(dto.getDriverLicenseUrl());
        auth.setVehicleLicenseUrl(dto.getVehicleLicenseUrl());
        auth.setIdCardNo(dto.getIdCardNo());
        auth.setDrivingLicenseNo(dto.getDrivingLicenseNo());
        auth.setVehiclePlate(dto.getVehiclePlate());
        auth.setVehicleBrand(dto.getVehicleBrand());
        auth.setVehicleModel(dto.getVehicleModel());
        auth.setVehicleColor(dto.getVehicleColor());
        auth.setVehicleYear(dto.getVehicleYear());
        auth.setAuthStatus(1);

        if (auth.getId() == null) driverAuthMapper.insert(auth);
        else driverAuthMapper.updateById(auth);

        driver.setAuthStatus(1);
        driver.setUpdateTime(LocalDateTime.now());
        this.updateById(driver);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditAuth(Long driverId, Integer auditResult, String rejectReason, Long auditorId) {
        DriverAuth auth = driverAuthMapper.selectOne(
                new LambdaQueryWrapper<DriverAuth>().eq(DriverAuth::getDriverId, driverId));
        if (auth == null) throw new BusinessException("认证信息不存在");

        auth.setAuthStatus(auditResult);
        auth.setRejectReason(rejectReason);
        auth.setAuditorId(auditorId);
        auth.setAuditTime(LocalDateTime.now());
        driverAuthMapper.updateById(auth);

        DriverInfo driver = this.getById(driverId);
        driver.setAuthStatus(auditResult);
        driver.setUpdateTime(LocalDateTime.now());
        if (auditResult == 2) {
            driver.setDrivingLicense(auth.getDrivingLicenseNo());
            driver.setIdCardNo(auth.getIdCardNo());
        }
        this.updateById(driver);
        log.info("司机[{}]认证审核完成: result={}", driverId, auditResult);
    }

    @Override
    public void updateWorkStatus(Long driverId, Integer workStatus,
                                  Double longitude, Double latitude) {
        DriverInfo driver = this.getById(driverId);
        if (driver == null) throw new BusinessException(ResultCode.DRIVER_NOT_FOUND);
        if (driver.getAuthStatus() != 2 && workStatus != 0)
            throw new BusinessException(ResultCode.DRIVER_NOT_AUTH);

        driver.setWorkStatus(workStatus);
        driver.setUpdateTime(LocalDateTime.now());
        this.updateById(driver);
        redisTemplate.opsForValue().set(DRIVER_STATUS_KEY + driverId, workStatus);

        if (DriverWorkStatus.IDLE.getCode().equals(workStatus)
                || DriverWorkStatus.ACCEPTING.getCode().equals(workStatus)) {
            if (longitude != null && latitude != null) {
                redisGeoUtil.updateDriverLocation(driverId, longitude, latitude);
            }
        } else {
            redisGeoUtil.removeDriverLocation(driverId);
        }
        log.info("司机[{}]工作状态更新: {}", driverId, workStatus);
    }

    @Override
    public void updateLocation(Long driverId, Double longitude, Double latitude) {
        redisGeoUtil.updateDriverLocation(driverId, longitude, latitude);
        String locationKey = DRIVER_LOCATION_KEY + driverId;
        redisTemplate.opsForHash().put(locationKey, "lng", longitude);
        redisTemplate.opsForHash().put(locationKey, "lat", latitude);
        redisTemplate.opsForHash().put(locationKey, "time", System.currentTimeMillis());
        redisTemplate.expire(locationKey, 60, TimeUnit.SECONDS);

        // 若司机正在服务中（workStatus=3），发送轨迹点到 MQ → service-monitor 写入 MongoDB
        Object workStatus = redisTemplate.opsForValue().get(DRIVER_STATUS_KEY + driverId);
        if (workStatus != null && Integer.parseInt(String.valueOf(workStatus)) == 3) {
            // 获取当前活跃订单ID（存在 Redis 中）
            Object orderId = redisTemplate.opsForValue().get("daijia:driver:current_order:" + driverId);
            if (orderId != null) {
                Map<String, Object> trackMsg = new HashMap<>();
                trackMsg.put("orderId",   Long.parseLong(String.valueOf(orderId)));
                trackMsg.put("driverId",  driverId);
                trackMsg.put("lng",       longitude);
                trackMsg.put("lat",       latitude);
                trackMsg.put("timestamp", System.currentTimeMillis());
                rabbitTemplate.convertAndSend("daijia.monitor.exchange",
                        "monitor.track.point", trackMsg);
            }
        }
    }

    @Override
    public DriverLocationDTO getDriverLocation(Long driverId) {
        String locationKey = DRIVER_LOCATION_KEY + driverId;
        Map<Object, Object> locationMap = redisTemplate.opsForHash().entries(locationKey);
        DriverLocationDTO dto = new DriverLocationDTO();
        dto.setDriverId(driverId);
        if (!locationMap.isEmpty()) {
            dto.setLongitude(Double.parseDouble(String.valueOf(locationMap.get("lng"))));
            dto.setLatitude(Double.parseDouble(String.valueOf(locationMap.get("lat"))));
            dto.setUpdateTime(Long.parseLong(String.valueOf(locationMap.get("time"))));
        }
        return dto;
    }

    @Override
    public DriverStatisticsDTO getDriverStatistics(Long driverId) {
        DriverInfo driver = this.getById(driverId);
        if (driver == null) throw new BusinessException(ResultCode.DRIVER_NOT_FOUND);
        DriverStatisticsDTO dto = new DriverStatisticsDTO();
        dto.setDriverId(driverId);
        dto.setTotalOrders(driver.getTotalOrder());
        dto.setAverageScore(driver.getTotalScore());
        // 今日/本月统计可扩展查询订单表
        dto.setTodayOrders(0);
        dto.setMonthOrders(0);
        dto.setTodayIncome(BigDecimal.ZERO);
        dto.setMonthIncome(BigDecimal.ZERO);
        dto.setTotalIncome(BigDecimal.ZERO);
        dto.setCompletionRate(new BigDecimal("0.95"));
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDriverStats(Long driverId, Double score) {
        DriverInfo driver = this.getById(driverId);
        if (driver == null) return;
        driver.setTotalOrder(driver.getTotalOrder() + 1);
        if (score != null && score > 0) {
            // 移动平均评分
            BigDecimal newScore = driver.getTotalScore()
                    .multiply(new BigDecimal(driver.getTotalOrder() - 1))
                    .add(BigDecimal.valueOf(score))
                    .divide(new BigDecimal(driver.getTotalOrder()), 2, java.math.RoundingMode.HALF_UP);
            driver.setTotalScore(newScore);
        }
        driver.setUpdateTime(LocalDateTime.now());
        this.updateById(driver);
    }

    private DriverInfoDTO toDTO(DriverInfo driver) {
        DriverInfoDTO dto = new DriverInfoDTO();
        dto.setId(driver.getId());
        dto.setOpenid(driver.getOpenid());
        dto.setNickname(driver.getNickname());
        dto.setAvatarUrl(driver.getAvatarUrl());
        dto.setPhone(driver.getPhone());
        dto.setAuthStatus(driver.getAuthStatus());
        dto.setWorkStatus(driver.getWorkStatus());
        dto.setTotalOrder(driver.getTotalOrder());
        dto.setTotalScore(driver.getTotalScore());
        return dto;
    }
}
