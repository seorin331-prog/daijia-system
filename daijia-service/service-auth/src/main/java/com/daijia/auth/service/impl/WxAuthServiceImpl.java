package com.daijia.auth.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.daijia.auth.dto.LoginDTO;
import com.daijia.auth.dto.LoginResult;
import com.daijia.auth.service.WxAuthService;
import com.daijia.common.exception.BusinessException;
import com.daijia.common.result.ResultCode;
import com.daijia.common.utils.JwtUtil;
import com.daijia.common.utils.UserContext;
import com.daijia.driver.api.DriverInfoFeignClient;
import com.daijia.driver.dto.DriverInfoDTO;
import com.daijia.passenger.api.PassengerInfoFeignClient;
import com.daijia.passenger.dto.PassengerInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 微信授权登录服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxAuthServiceImpl implements WxAuthService {

    @Value("${wx.miniapp.appid}")
    private String appId;

    @Value("${wx.miniapp.secret}")
    private String appSecret;

    private static final String WX_CODE2SESSION_URL =
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    private final JwtUtil                  jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;
    private final PassengerInfoFeignClient passengerFeignClient;
    private final DriverInfoFeignClient    driverFeignClient;

    @Override
    public LoginResult passengerLogin(LoginDTO dto) {
        // 1. 调用微信接口获取 openid
        String openid = getWxOpenid(dto.getCode());

        // 2. 查询或创建乘客信息
        PassengerInfoDTO passenger = passengerFeignClient.getOrCreateByOpenid(openid);
        if (passenger == null) {
            throw new BusinessException("乘客信息获取失败");
        }

        // 3. 生成JWT Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("nickName", passenger.getNickname());
        String token = jwtUtil.generateToken(passenger.getId(), UserContext.TYPE_PASSENGER, claims);
        String refreshToken = jwtUtil.generateRefreshToken(passenger.getId(), UserContext.TYPE_PASSENGER);

        // 4. Token存入Redis（方便踢出/刷新）
        String tokenKey = "daijia:token:passenger:" + passenger.getId();
        redisTemplate.opsForValue().set(tokenKey, token, Duration.ofDays(7));

        return LoginResult.builder()
                .userId(passenger.getId())
                .token(token)
                .refreshToken(refreshToken)
                .userType(UserContext.TYPE_PASSENGER)
                .nickName(passenger.getNickname())
                .avatarUrl(passenger.getAvatarUrl())
                .build();
    }

    @Override
    public LoginResult driverLogin(LoginDTO dto) {
        // 1. 获取司机专属小程序openid
        String openid = getWxOpenid(dto.getCode());

        // 2. 查询或创建司机信息
        DriverInfoDTO driver = driverFeignClient.getOrCreateByOpenid(openid);
        if (driver == null) {
            throw new BusinessException("司机信息获取失败");
        }

        // 3. 生成JWT
        Map<String, Object> claims = new HashMap<>();
        claims.put("nickName",    driver.getNickname());
        claims.put("authStatus",  driver.getAuthStatus());
        claims.put("workStatus",  driver.getWorkStatus());
        String token = jwtUtil.generateToken(driver.getId(), UserContext.TYPE_DRIVER, claims);
        String refreshToken = jwtUtil.generateRefreshToken(driver.getId(), UserContext.TYPE_DRIVER);

        String tokenKey = "daijia:token:driver:" + driver.getId();
        redisTemplate.opsForValue().set(tokenKey, token, Duration.ofDays(7));

        return LoginResult.builder()
                .userId(driver.getId())
                .token(token)
                .refreshToken(refreshToken)
                .userType(UserContext.TYPE_DRIVER)
                .nickName(driver.getNickname())
                .avatarUrl(driver.getAvatarUrl())
                .authStatus(driver.getAuthStatus())
                .workStatus(driver.getWorkStatus())
                .build();
    }

    @Override
    public void logout(Long userId, String userType) {
        String prefix = UserContext.TYPE_DRIVER.equals(userType) ? "driver" : "passenger";
        String tokenKey = "daijia:token:" + prefix + ":" + userId;
        redisTemplate.delete(tokenKey);
    }

    /**
     * 调用微信接口获取 openid，失败时降级为演示模式
     */
    private String getWxOpenid(String code) {
        try {
            String url = String.format(WX_CODE2SESSION_URL, appId, appSecret, code);
            String response = HttpUtil.get(url);
            log.debug("微信code2session响应: {}", response);

            JSONObject json = JSONUtil.parseObj(response);
            if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
                log.warn("微信接口错误，降级为演示模式: {}", response);
                return "demo_openid_" + Math.abs(code.hashCode());
            }
            String openid = json.getStr("openid");
            if (openid == null || openid.isEmpty()) {
                log.warn("openid为空，降级为演示模式");
                return "demo_openid_" + Math.abs(code.hashCode());
            }
            return openid;
        } catch (Exception e) {
            log.warn("微信接口调用异常，降级为演示模式: {}", e.getMessage());
            return "demo_openid_" + Math.abs(code.hashCode());
        }
    }
}
