package com.daijia.passenger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daijia.common.exception.BusinessException;
import com.daijia.passenger.dto.PassengerInfoDTO;
import com.daijia.passenger.entity.PassengerInfo;
import com.daijia.passenger.mapper.PassengerInfoMapper;
import com.daijia.passenger.service.PassengerInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 乘客信息服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PassengerInfoServiceImpl extends ServiceImpl<PassengerInfoMapper, PassengerInfo>
        implements PassengerInfoService {

    @Override
    public PassengerInfoDTO getOrCreateByOpenid(String openid) {
        PassengerInfo passenger = this.getOne(new LambdaQueryWrapper<PassengerInfo>()
                .eq(PassengerInfo::getOpenid, openid));
        if (passenger == null) {
            passenger = new PassengerInfo();
            passenger.setOpenid(openid);
            passenger.setStatus(1);
            passenger.setCreateTime(LocalDateTime.now());
            passenger.setUpdateTime(LocalDateTime.now());
            this.save(passenger);
            log.info("新乘客注册: openid={}, passengerId={}", openid, passenger.getId());
        }
        return toDTO(passenger);
    }

    @Override
    public PassengerInfoDTO getPassengerById(Long passengerId) {
        PassengerInfo passenger = this.getById(passengerId);
        if (passenger == null) throw new BusinessException("乘客不存在");
        return toDTO(passenger);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindPhone(Long passengerId, String phone) {
        PassengerInfo passenger = this.getById(passengerId);
        if (passenger == null) throw new BusinessException("乘客不存在");
        passenger.setPhone(phone);
        passenger.setUpdateTime(LocalDateTime.now());
        this.updateById(passenger);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInfo(Long passengerId, String nickname, String avatarUrl) {
        PassengerInfo passenger = this.getById(passengerId);
        if (passenger == null) throw new BusinessException("乘客不存在");
        if (nickname != null) passenger.setNickname(nickname);
        if (avatarUrl != null) passenger.setAvatarUrl(avatarUrl);
        passenger.setUpdateTime(LocalDateTime.now());
        this.updateById(passenger);
    }

    private PassengerInfoDTO toDTO(PassengerInfo passenger) {
        PassengerInfoDTO dto = new PassengerInfoDTO();
        dto.setId(passenger.getId());
        dto.setOpenid(passenger.getOpenid());
        dto.setNickname(passenger.getNickname());
        dto.setAvatarUrl(passenger.getAvatarUrl());
        dto.setPhone(passenger.getPhone());
        dto.setStatus(passenger.getStatus());
        return dto;
    }
}
