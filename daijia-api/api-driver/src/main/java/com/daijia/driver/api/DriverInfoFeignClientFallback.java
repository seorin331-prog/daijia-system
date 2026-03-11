package com.daijia.driver.api;

import com.daijia.driver.dto.DriverInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 司机服务Feign熔断降级
 */
@Slf4j
@Component
public class DriverInfoFeignClientFallback implements DriverInfoFeignClient {

    @Override
    public DriverInfoDTO getOrCreateByOpenid(String openid) {
        log.error("service-driver getOrCreateByOpenid fallback, openid={}", openid);
        return null;
    }

    @Override
    public DriverInfoDTO getDriverById(Long driverId) {
        log.error("service-driver getDriverById fallback, driverId={}", driverId);
        return null;
    }

    @Override
    public void updateDriverStats(Long driverId, Double score) {
        log.error("service-driver updateDriverStats fallback, driverId={}", driverId);
    }
}
