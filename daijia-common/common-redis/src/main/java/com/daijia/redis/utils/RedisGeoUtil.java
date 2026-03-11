package com.daijia.redis.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Redis Geo 工具类 - 用于司机位置管理和附近司机搜索
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisGeoUtil {

    /** Redis Geo Key: 在线司机位置 */
    public static final String DRIVER_GEO_KEY = "daijia:driver:geo:online";

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 更新司机位置
     *
     * @param driverId  司机ID
     * @param longitude 经度
     * @param latitude  纬度
     */
    public void updateDriverLocation(Long driverId, double longitude, double latitude) {
        GeoOperations<String, Object> geo = redisTemplate.opsForGeo();
        geo.add(DRIVER_GEO_KEY, new Point(longitude, latitude), driverId.toString());
        log.debug("司机[{}]位置更新: {},{}", driverId, longitude, latitude);
    }

    /**
     * 移除司机位置(下线)
     */
    public void removeDriverLocation(Long driverId) {
        redisTemplate.opsForGeo().remove(DRIVER_GEO_KEY, driverId.toString());
    }

    /**
     * 搜索附近空闲司机
     *
     * @param longitude   搜索中心经度
     * @param latitude    搜索中心纬度
     * @param radiusMeters 搜索半径(米)
     * @param count       最大返回数量
     * @return 司机ID列表（按距离排序）
     */
    public List<Long> searchNearbyDrivers(double longitude, double latitude,
                                           double radiusMeters, int count) {
        GeoOperations<String, Object> geo = redisTemplate.opsForGeo();

        Circle circle = new Circle(new Point(longitude, latitude),
                new Distance(radiusMeters, RedisGeoCommands.DistanceUnit.METERS));

        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs
                .newGeoRadiusArgs()
                .includeDistance()
                .includeCoordinates()
                .sortAscending()
                .limit(count);

        GeoResults<RedisGeoCommands.GeoLocation<Object>> results = geo.radius(DRIVER_GEO_KEY, circle, args);

        if (results == null) return List.of();

        return results.getContent().stream()
                .map(r -> Long.parseLong(r.getContent().getName().toString()))
                .collect(Collectors.toList());
    }

    /**
     * 计算两点距离(米)
     */
    public Double getDistance(double lng1, double lat1, double lng2, double lat2) {
        // Haversine公式计算球面距离
        double earthRadius = 6371000; // 米
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    /**
     * 获取司机当前位置
     */
    public Point getDriverPosition(Long driverId) {
        List<Point> positions = redisTemplate.opsForGeo()
                .position(DRIVER_GEO_KEY, driverId.toString());
        if (positions != null && !positions.isEmpty()) {
            return positions.get(0);
        }
        return null;
    }
}
