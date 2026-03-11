package com.daijia.passenger.controller;

import com.daijia.passenger.dto.PassengerInfoDTO;
import com.daijia.passenger.service.PassengerInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 乘客内部接口（供Feign调用，无需鉴权）
 */
@RestController
@RequestMapping("/passenger/inner")
@RequiredArgsConstructor
public class PassengerInnerController {

    private final PassengerInfoService passengerInfoService;

    @PostMapping("/get-or-create")
    public PassengerInfoDTO getOrCreateByOpenid(@RequestParam("openid") String openid) {
        return passengerInfoService.getOrCreateByOpenid(openid);
    }

    @GetMapping("/{passengerId}")
    public PassengerInfoDTO getPassengerById(@PathVariable("passengerId") Long passengerId) {
        return passengerInfoService.getPassengerById(passengerId);
    }
}
