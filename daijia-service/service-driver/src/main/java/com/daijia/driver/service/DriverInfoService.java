package com.daijia.driver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daijia.driver.dto.*;
import com.daijia.driver.entity.DriverInfo;

/**
 * 司机信息服务接口
 */
public interface DriverInfoService extends IService<DriverInfo> {

    /**
     * 根据openid查询或创建司机信息
     */
    DriverInfoDTO getOrCreateByOpenid(String openid);

    /**
     * 获取司机信息
     */
    DriverInfoDTO getDriverInfo(Long driverId);

    /**
     * 提交认证资料
     */
    void submitAuth(Long driverId, DriverAuthSubmitDTO dto);

    /**
     * 审核认证（管理后台）
     */
    void auditAuth(Long driverId, Integer auditResult, String rejectReason, Long auditorId);

    /**
     * 更新工作状态
     */
    void updateWorkStatus(Long driverId, Integer workStatus, Double longitude, Double latitude);

    /**
     * 更新实时位置
     */
    void updateLocation(Long driverId, Double longitude, Double latitude);

    /**
     * 获取司机当前位置
     */
    DriverLocationDTO getDriverLocation(Long driverId);

    /**
     * 获取司机统计数据
     */
    DriverStatisticsDTO getDriverStatistics(Long driverId);

    /**
     * 更新司机总单数和评分
     */
    void updateDriverStats(Long driverId, Double score);
}
