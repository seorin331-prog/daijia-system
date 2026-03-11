package com.daijia.auth.controller;

import com.daijia.auth.dto.LoginDTO;
import com.daijia.auth.dto.LoginResult;
import com.daijia.auth.service.WxAuthService;
import com.daijia.common.result.Result;
import com.daijia.common.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证接口
 */
@Tag(name = "认证管理", description = "微信登录/退出")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final WxAuthService wxAuthService;

    @Operation(summary = "乘客微信小程序登录")
    @PostMapping("/passenger/login")
    public Result<LoginResult> passengerLogin(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(wxAuthService.passengerLogin(dto));
    }

    @Operation(summary = "乘客微信小程序登录（wx-login）")
    @PostMapping("/passenger/wx-login")
    public Result<LoginResult> passengerWxLogin(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(wxAuthService.passengerLogin(dto));
    }

    @Operation(summary = "司机微信小程序登录")
    @PostMapping("/driver/login")
    public Result<LoginResult> driverLogin(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(wxAuthService.driverLogin(dto));
    }

    @Operation(summary = "司机微信小程序登录（wx-login）")
    @PostMapping("/driver/wx-login")
    public Result<LoginResult> driverWxLogin(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(wxAuthService.driverLogin(dto));
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String token) {
        wxAuthService.logout(UserContext.getUserId(), UserContext.getUserType());
        return Result.ok();
    }
}
