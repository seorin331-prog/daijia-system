package com.daijia.passenger.api;

import com.daijia.passenger.dto.PassengerInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 乘客服务 Feign 客户端接口
 */
@FeignClient(name = "service-passenger", fallback = PassengerInfoFeignClientFallback.class)
public interface PassengerInfoFeignClient {

    /**
     * 根据openid查询或创建乘客信息
     */
    @PostMapping("/passenger/inner/get-or-create")
    PassengerInfoDTO getOrCreateByOpenid(@RequestParam("openid") String openid);

    /**
     * 根据ID获取乘客信息
     */
    @GetMapping("/passenger/inner/{passengerId}")
    PassengerInfoDTO getPassengerById(@PathVariable("passengerId") Long passengerId);
}
