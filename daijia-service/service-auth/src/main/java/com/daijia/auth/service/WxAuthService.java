package com.daijia.auth.service;

import com.daijia.auth.dto.LoginDTO;
import com.daijia.auth.dto.LoginResult;

/**
 * 微信授权登录服务接口
 */
public interface WxAuthService {

    /**
     * 乘客微信登录
     */
    LoginResult passengerLogin(LoginDTO dto);

    /**
     * 司机微信登录
     */
    LoginResult driverLogin(LoginDTO dto);

    /**
     * 退出登录
     */
    void logout(Long userId, String userType);
}
