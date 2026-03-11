package com.daijia.map.api;

import com.daijia.map.dto.RouteResultDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 地图服务 Feign 客户端接口
 */
@FeignClient(name = "service-map", fallback = MapFeignClientFallback.class)
public interface MapFeignClient {

    /**
     * 计算路线（起点→终点距离和时间）
     */
    @GetMapping("/map/inner/route")
    RouteResultDTO calculateRoute(@RequestParam("startLng") Double startLng,
                                  @RequestParam("startLat") Double startLat,
                                  @RequestParam("endLng") Double endLng,
                                  @RequestParam("endLat") Double endLat);

    /**
     * 地理编码（地址→坐标）
     */
    @GetMapping("/map/inner/geocode")
    String geocode(@RequestParam("address") String address);
}
