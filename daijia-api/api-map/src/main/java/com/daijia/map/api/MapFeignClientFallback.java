package com.daijia.map.api;

import com.daijia.map.dto.RouteResultDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 地图服务Feign熔断降级
 */
@Slf4j
@Component
public class MapFeignClientFallback implements MapFeignClient {

    @Override
    public RouteResultDTO calculateRoute(Double startLng, Double startLat,
                                         Double endLng, Double endLat) {
        log.error("service-map calculateRoute fallback");
        RouteResultDTO result = new RouteResultDTO();
        result.setDistance(BigDecimal.ZERO);
        result.setDuration(0);
        return result;
    }

    @Override
    public String geocode(String address) {
        log.error("service-map geocode fallback, address={}", address);
        return null;
    }
}
