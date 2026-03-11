package com.daijia.map.service;

import com.daijia.map.dto.NearbyPlaceDTO;
import com.daijia.map.dto.RouteResultDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 地图服务接口
 */
public interface MapService {

    /**
     * 路径规划（驾车）
     */
    RouteResultDTO planRoute(double fromLng, double fromLat, double toLng, double toLat);

    /**
     * 逆地址解析（坐标转地址）
     */
    String reverseGeocode(double lng, double lat);

    /**
     * 计算两点实际行驶距离(km)
     */
    BigDecimal calculateDistance(double fromLng, double fromLat, double toLng, double toLat);

    /**
     * 附近地点搜索
     */
    List<NearbyPlaceDTO> searchNearby(double lng, double lat, String keyword, int radius);
}
