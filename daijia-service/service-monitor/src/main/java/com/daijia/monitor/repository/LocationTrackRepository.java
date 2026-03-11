package com.daijia.monitor.repository;

import com.daijia.monitor.entity.LocationTrack;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 位置轨迹MongoDB Repository
 */
@Repository
public interface LocationTrackRepository extends MongoRepository<LocationTrack, String> {

    /**
     * 根据订单ID查询轨迹
     */
    Optional<LocationTrack> findByOrderId(Long orderId);
}
