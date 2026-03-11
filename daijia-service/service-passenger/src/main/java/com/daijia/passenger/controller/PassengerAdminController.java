package com.daijia.passenger.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daijia.common.result.Result;
import com.daijia.passenger.entity.PassengerInfo;
import com.daijia.passenger.service.PassengerInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 乘客管理 - 管理后台接口
 */
@Tag(name = "乘客管理(后台)", description = "管理员查询乘客")
@RestController
@RequestMapping("/passenger/admin")
@RequiredArgsConstructor
public class PassengerAdminController {

    private final PassengerInfoService passengerInfoService;

    @Operation(summary = "分页查询乘客列表")
    @GetMapping("/page")
    public Result<IPage<PassengerInfo>> pagePassengers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String nickname) {

        LambdaQueryWrapper<PassengerInfo> wrapper = new LambdaQueryWrapper<PassengerInfo>()
                .eq(PassengerInfo::getIsDeleted, 0)
                .like(phone != null && !phone.isEmpty(), PassengerInfo::getPhone, phone)
                .like(nickname != null && !nickname.isEmpty(), PassengerInfo::getNickname, nickname)
                .orderByDesc(PassengerInfo::getCreateTime);

        IPage<PassengerInfo> result = passengerInfoService.page(new Page<>(page, size), wrapper);
        return Result.ok(result);
    }

    @Operation(summary = "禁用/启用乘客账号")
    @PostMapping("/{passengerId}/status")
    public Result<Void> updateStatus(@PathVariable Long passengerId, @RequestParam Integer status) {
        PassengerInfo passenger = passengerInfoService.getById(passengerId);
        if (passenger != null) {
            passenger.setStatus(status);
            passengerInfoService.updateById(passenger);
        }
        return Result.ok();
    }
}
