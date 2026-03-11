package com.daijia.monitor.repository;

import com.daijia.monitor.entity.MonitorRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 监控记录MongoDB Repository
 */
@Repository
public interface MonitorRecordRepository extends MongoRepository<MonitorRecord, String> {

    /**
     * 根据订单ID查询监控记录
     */
    List<MonitorRecord> findByOrderId(Long orderId);

    /**
     * 根据风险等级查询高危记录
     */
    List<MonitorRecord> findByRiskLevelGreaterThanEqual(Integer riskLevel);
}
