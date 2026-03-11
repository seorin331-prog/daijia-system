package com.daijia.map.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.daijia.common.exception.BusinessException;
import com.daijia.map.dto.*;
import com.daijia.map.service.MapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 腾讯地图服务实现
 * 腾讯地图API: https://apis.map.qq.com
 */
@Slf4j
@Service
public class TencentMapServiceImpl implements MapService {

    @Value("${tencent.map.key}")
    private String mapKey;

    // 路径规划API
    private static final String ROUTE_URL    = "https://apis.map.qq.com/ws/direction/v1/driving/";
    // 逆地址解析API
    private static final String GEOCODER_URL = "https://apis.map.qq.com/ws/geocoder/v1/";
    // 附近搜索API
    private static final String NEARBY_URL   = "https://apis.map.qq.com/ws/place/v1/nearby";
    // 距离计算API
    private static final String DISTANCE_URL = "https://apis.map.qq.com/ws/distance/v1/";

    /**
     * 路径规划（驾车）- 获取里程和时间
     */
    @Override
    public RouteResultDTO planRoute(double fromLng, double fromLat,
                                    double toLng,   double toLat) {
        String params = String.format(
                "from=%s,%s&to=%s,%s&key=%s&output=json",
                fromLat, fromLng, toLat, toLng, mapKey
        );
        String url = ROUTE_URL + "?" + params;

        try {
            String response = HttpUtil.get(url);
            log.debug("腾讯地图路径规划响应: {}", response);

            JSONObject json = JSONUtil.parseObj(response);
            int status = json.getInt("status");
            if (status != 0) {
                log.warn("路径规划API失败(status={}), 使用演示模式: {}", status, json.getStr("message"));
                return buildDemoRoute(fromLng, fromLat, toLng, toLat);
            }

            JSONObject result = json.getJSONObject("result");
            JSONArray routes  = result.getJSONArray("routes");
            JSONObject route  = routes.getJSONObject(0);

            // 距离(米)转km
            int distanceMeters = route.getInt("distance");
            int durationSeconds = route.getInt("duration");

            RouteResultDTO dto = new RouteResultDTO();
            dto.setDistance(new BigDecimal(distanceMeters)
                    .divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP));
            dto.setDuration(durationSeconds / 60); // 转分钟
            dto.setFromLng(fromLng);
            dto.setFromLat(fromLat);
            dto.setToLng(toLng);
            dto.setToLat(toLat);

            // 解析途经点（用于轨迹显示）
            if (route.containsKey("polyline")) {
                JSONArray polyline = route.getJSONArray("polyline");
                List<double[]> points = new ArrayList<>();
                for (int i = 0; i < polyline.size() - 1; i += 2) {
                    points.add(new double[]{
                            polyline.getDouble(i + 1), // lng
                            polyline.getDouble(i)      // lat
                    });
                }
                dto.setPolyline(points);
            }

            log.info("路径规划成功: 距离={}km, 时间={}分钟",
                    dto.getDistance(), dto.getDuration());
            return dto;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.warn("调用腾讯地图路径规划API异常，使用演示模式: {}", e.getMessage());
            return buildDemoRoute(fromLng, fromLat, toLng, toLat);
        }
    }

    /**
     * 演示模式：根据起终点坐标生成模拟路线
     */
    private RouteResultDTO buildDemoRoute(double fromLng, double fromLat, double toLng, double toLat) {
        // 使用Haversine公式估算直线距离
        double R = 6371.0;
        double dLat = Math.toRadians(toLat - fromLat);
        double dLng = Math.toRadians(toLng - fromLng);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(fromLat)) * Math.cos(Math.toRadians(toLat))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distanceKm = R * c * 1.3; // 乘以1.3模拟实际行驶距离

        RouteResultDTO dto = new RouteResultDTO();
        dto.setDistance(new BigDecimal(distanceKm).setScale(2, java.math.RoundingMode.HALF_UP));
        dto.setDuration((int) (distanceKm / 0.5)); // 假设30km/h平均速度
        dto.setFromLng(fromLng);
        dto.setFromLat(fromLat);
        dto.setToLng(toLng);
        dto.setToLat(toLat);
        // 简单折线：起点→终点
        dto.setPolyline(java.util.Arrays.asList(
                new double[]{fromLng, fromLat},
                new double[]{toLng, toLat}
        ));
        log.info("演示路线: 距离={}km, 时间={}分钟", dto.getDistance(), dto.getDuration());
        return dto;
    }

    /**
     * 逆地址解析（坐标转地址）
     */
    @Override
    public String reverseGeocode(double lng, double lat) {
        String url = String.format("%s?location=%s,%s&key=%s&output=json",
                GEOCODER_URL, lat, lng, mapKey);
        try {
            String response = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(response);
            if (json.getInt("status") == 0) {
                return json.getJSONObject("result")
                        .getJSONObject("address_component")
                        .getStr("city") + " " +
                        json.getJSONObject("result").getStr("address");
            }
        } catch (Exception e) {
            log.error("逆地址解析异常", e);
        }
        return "未知地址";
    }

    /**
     * 计算两点实际行驶距离
     */
    @Override
    public BigDecimal calculateDistance(double fromLng, double fromLat,
                                         double toLng,   double toLat) {
        RouteResultDTO route = planRoute(fromLng, fromLat, toLng, toLat);
        return route.getDistance();
    }

    /**
     * 附近地点搜索
     */
    @Override
    public List<NearbyPlaceDTO> searchNearby(double lng, double lat,
                                               String keyword, int radius) {
        String url = String.format(
                "%s?keyword=%s&location=%s,%s&radius=%d&key=%s&output=json",
                NEARBY_URL, keyword, lat, lng, radius, mapKey
        );

        List<NearbyPlaceDTO> places = new ArrayList<>();
        try {
            String response = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(response);
            if (json.getInt("status") == 0) {
                JSONArray data = json.getJSONArray("data");
                for (int i = 0; i < data.size(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    NearbyPlaceDTO place = new NearbyPlaceDTO();
                    place.setName(item.getStr("title"));
                    place.setAddress(item.getStr("address"));
                    JSONObject location = item.getJSONObject("location");
                    place.setLng(location.getDouble("lng"));
                    place.setLat(location.getDouble("lat"));
                    places.add(place);
                }
            }
        } catch (Exception e) {
            log.error("附近搜索异常", e);
        }
        return places;
    }
}
