package com.daijia.driver.api;

import com.daijia.driver.dto.DriverInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 司机服务 Feign 客户端接口
 */
@FeignClient(name = "service-driver", fallback = DriverInfoFeignClientFallback.class)
public interface DriverInfoFeignClient {

    /**
     * 根据openid查询或创建司机信息
     */
    @PostMapping("/driver/inner/get-or-create")
    DriverInfoDTO getOrCreateByOpenid(@RequestParam("openid") String openid);

    /**
     * 根据ID获取司机信息
     */
    @GetMapping("/driver/inner/{driverId}")
    DriverInfoDTO getDriverById(@PathVariable("driverId") Long driverId);

    /**
     * 更新司机总单数和评分
     */
    @PutMapping("/driver/inner/{driverId}/stats")
    void updateDriverStats(@PathVariable("driverId") Long driverId,
                           @RequestParam("score") Double score);
}
