package com.daijia.driver.controller;

import com.daijia.driver.dto.DriverInfoDTO;
import com.daijia.driver.service.DriverInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 司机内部接口（供Feign调用，无需鉴权）
 */
@RestController
@RequestMapping("/driver/inner")
@RequiredArgsConstructor
public class DriverInnerController {

    private final DriverInfoService driverInfoService;

    @PostMapping("/get-or-create")
    public DriverInfoDTO getOrCreateByOpenid(@RequestParam("openid") String openid) {
        return driverInfoService.getOrCreateByOpenid(openid);
    }

    @GetMapping("/{driverId}")
    public DriverInfoDTO getDriverById(@PathVariable("driverId") Long driverId) {
        return driverInfoService.getDriverInfo(driverId);
    }

    @PutMapping("/{driverId}/stats")
    public void updateDriverStats(@PathVariable("driverId") Long driverId,
                                   @RequestParam("score") Double score) {
        driverInfoService.updateDriverStats(driverId, score);
    }
}
