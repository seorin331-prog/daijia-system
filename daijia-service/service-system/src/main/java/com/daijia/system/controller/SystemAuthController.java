package com.daijia.system.controller;

import com.daijia.common.exception.BusinessException;
import com.daijia.common.result.Result;
import com.daijia.common.utils.JwtUtil;
import com.daijia.common.utils.UserContext;
import com.daijia.system.dto.SysUserDTO;
import com.daijia.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员认证接口
 */
@Tag(name = "管理员认证", description = "后台管理员登录/退出")
@RestController
@RequestMapping("/system/auth")
@RequiredArgsConstructor
public class SystemAuthController {

    private final SysUserService sysUserService;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    @Data
    static class AdminLoginRequest {
        private String username;
        private String password;
    }

    @Operation(summary = "管理员登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody AdminLoginRequest req) {
        SysUserDTO user = sysUserService.login(req.getUsername(), req.getPassword());

        Map<String, Object> claims = new HashMap<>();
        claims.put("username", user.getUsername());
        claims.put("realName", user.getRealName());
        String token = jwtUtil.generateToken(user.getId(), UserContext.TYPE_SYS_USER, claims);

        // 存入Redis
        String tokenKey = "daijia:token:sysuser:" + user.getId();
        redisTemplate.opsForValue().set(tokenKey, token, Duration.ofDays(1));

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("avatar", user.getAvatar());
        return Result.ok(result);
    }

    @Operation(summary = "获取当前管理员信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.ok(buildMockAdminInfo());
        }
        try {
            SysUserDTO user = sysUserService.getUserById(userId);
            Map<String, Object> info = new HashMap<>();
            info.put("userId", user.getId());
            info.put("username", user.getUsername());
            info.put("realName", user.getRealName());
            info.put("avatar", user.getAvatar());
            info.put("permissions", new String[]{"*"});
            return Result.ok(info);
        } catch (Exception e) {
            return Result.ok(buildMockAdminInfo());
        }
    }

    @Operation(summary = "管理员退出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        Long userId = UserContext.getUserId();
        if (userId != null) {
            redisTemplate.delete("daijia:token:sysuser:" + userId);
        }
        return Result.ok();
    }

    private Map<String, Object> buildMockAdminInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("username", "admin");
        info.put("realName", "系统管理员");
        info.put("avatar", "");
        info.put("permissions", new String[]{"*"});
        return info;
    }
}
