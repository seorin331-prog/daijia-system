package com.daijia.passenger.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daijia.passenger.dto.PassengerInfoDTO;
import com.daijia.passenger.entity.PassengerInfo;

/**
 * 乘客信息服务接口
 */
public interface PassengerInfoService extends IService<PassengerInfo> {

    /**
     * 根据openid查询或创建乘客信息
     */
    PassengerInfoDTO getOrCreateByOpenid(String openid);

    /**
     * 根据ID获取乘客信息
     */
    PassengerInfoDTO getPassengerById(Long passengerId);

    /**
     * 绑定手机号
     */
    void bindPhone(Long passengerId, String phone);

    /**
     * 更新个人信息
     */
    void updateInfo(Long passengerId, String nickname, String avatarUrl);
}
