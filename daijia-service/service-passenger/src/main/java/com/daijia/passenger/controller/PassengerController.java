package com.daijia.passenger.controller;

import com.daijia.common.result.Result;
import com.daijia.common.utils.UserContext;
import com.daijia.passenger.dto.PassengerInfoDTO;
import com.daijia.passenger.service.PassengerInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 乘客管理接口
 */
@Tag(name = "乘客管理", description = "乘客信息/手机绑定")
@RestController
@RequestMapping("/passenger")
@RequiredArgsConstructor
public class PassengerController {

    private final PassengerInfoService passengerInfoService;

    @Operation(summary = "获取乘客信息")
    @GetMapping("/info")
    public Result<PassengerInfoDTO> getPassengerInfo() {
        return Result.ok(passengerInfoService.getPassengerById(UserContext.getUserId()));
    }

    @Operation(summary = "绑定手机号")
    @PostMapping("/bind-phone")
    public Result<Void> bindPhone(@RequestParam String phone) {
        passengerInfoService.bindPhone(UserContext.getUserId(), phone);
        return Result.ok();
    }

    @Operation(summary = "更新个人信息")
    @PutMapping("/info")
    public Result<Void> updateInfo(@RequestParam(required = false) String nickname,
                                    @RequestParam(required = false) String avatarUrl) {
        passengerInfoService.updateInfo(UserContext.getUserId(), nickname, avatarUrl);
        return Result.ok();
    }
}
