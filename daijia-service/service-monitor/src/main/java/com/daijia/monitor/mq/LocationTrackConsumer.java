package com.daijia.monitor.mq;

import com.daijia.monitor.service.MonitorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * GPS 轨迹点 MQ 消费者
 * 接收 service-driver 上报的实时位置，写入 MongoDB location_track 集合
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LocationTrackConsumer {

    private final MonitorService monitorService;

    @RabbitListener(bindings = @QueueBinding(
            value    = @Queue(value = "daijia.monitor.track.queue", durable = "true"),
            exchange = @Exchange(value = "daijia.monitor.exchange", type = "topic"),
            key      = "monitor.track.point"
    ))
    public void onLocationTrackPoint(Map<String, Object> msg) {
        try {
            Long   orderId   = Long.parseLong(String.valueOf(msg.get("orderId")));
            Long   driverId  = Long.parseLong(String.valueOf(msg.get("driverId")));
            Double lng       = Double.parseDouble(String.valueOf(msg.get("lng")));
            Double lat       = Double.parseDouble(String.valueOf(msg.get("lat")));

            monitorService.saveLocationTrack(orderId, driverId,
                    List.of(new double[]{lng, lat}), 0.0);
        } catch (Exception e) {
            log.error("轨迹点消费异常: {}", e.getMessage(), e);
        }
    }
}
