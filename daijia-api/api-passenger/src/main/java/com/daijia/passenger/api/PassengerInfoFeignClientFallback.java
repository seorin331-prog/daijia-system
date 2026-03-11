package com.daijia.passenger.api;

import com.daijia.passenger.dto.PassengerInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 乘客服务Feign熔断降级
 */
@Slf4j
@Component
public class PassengerInfoFeignClientFallback implements PassengerInfoFeignClient {

    @Override
    public PassengerInfoDTO getOrCreateByOpenid(String openid) {
        log.error("service-passenger getOrCreateByOpenid fallback, openid={}", openid);
        return null;
    }

    @Override
    public PassengerInfoDTO getPassengerById(Long passengerId) {
        log.error("service-passenger getPassengerById fallback, passengerId={}", passengerId);
        return null;
    }
}
