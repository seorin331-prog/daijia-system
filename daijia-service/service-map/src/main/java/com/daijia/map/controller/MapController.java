package com.daijia.map.controller;

import com.daijia.common.result.Result;
import com.daijia.map.dto.NearbyPlaceDTO;
import com.daijia.map.dto.PlanRouteRequestDTO;
import com.daijia.map.dto.RouteResultDTO;
import com.daijia.map.service.MapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 地图服务接口
 */
@Tag(name = "地图服务", description = "路径规划/地址解析/附近搜索")
@RestController
@RequestMapping("/map")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;

    @Operation(summary = "路径规划")
    @GetMapping("/route")
    public Result<RouteResultDTO> planRoute(@RequestParam Double startLng,
                                             @RequestParam Double startLat,
                                             @RequestParam Double endLng,
                                             @RequestParam Double endLat) {
        return Result.ok(mapService.planRoute(startLng, startLat, endLng, endLat));
    }

    @Operation(summary = "路径规划（小程序）")
    @PostMapping("/route/plan")
    public Result<RouteResultDTO> planRoutePost(@RequestBody PlanRouteRequestDTO req) {
        return Result.ok(mapService.planRoute(req.getFromLng(), req.getFromLat(),
                req.getToLng(), req.getToLat()));
    }

    @Operation(summary = "逆地址解析")
    @GetMapping("/reverse-geocode")
    public Result<String> reverseGeocode(@RequestParam Double lng,
                                          @RequestParam Double lat) {
        return Result.ok(mapService.reverseGeocode(lng, lat));
    }

    @Operation(summary = "逆地址解析（小程序）")
    @GetMapping("/geocode/reverse")
    public Result<Map<String, String>> reverseGeocodeV2(@RequestParam("lng") Double lng,
                                                         @RequestParam("lat") Double lat) {
        String address = mapService.reverseGeocode(lng, lat);
        Map<String, String> result = new HashMap<>();
        result.put("address", address);
        result.put("city", "");
        result.put("district", "");
        return Result.ok(result);
    }

    @Operation(summary = "附近地点搜索")
    @GetMapping("/nearby")
    public Result<List<NearbyPlaceDTO>> searchNearby(@RequestParam Double lng,
                                                      @RequestParam Double lat,
                                                      @RequestParam String keyword,
                                                      @RequestParam(defaultValue = "2000") Integer radius) {
        return Result.ok(mapService.searchNearby(lng, lat, keyword, radius));
    }

    // 内部接口（Feign调用）
    @GetMapping("/inner/route")
    public RouteResultDTO calculateRoute(@RequestParam("startLng") Double startLng,
                                          @RequestParam("startLat") Double startLat,
                                          @RequestParam("endLng") Double endLng,
                                          @RequestParam("endLat") Double endLat) {
        return mapService.planRoute(startLng, startLat, endLng, endLat);
    }

    @GetMapping("/inner/geocode")
    public String geocode(@RequestParam("address") String address) {
        return address; // 地址已知时直接返回，实际可调用正向地理编码
    }
}
