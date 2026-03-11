package com.daijia.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 登录响应结果
 */
@Data
@Builder
@Schema(description = "登录响应结果")
public class LoginResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "访问Token")
    private String token;

    @Schema(description = "刷新Token")
    private String refreshToken;

    @Schema(description = "用户类型: PASSENGER/DRIVER/SYS_USER")
    private String userType;

    @Schema(description = "昵称")
    private String nickName;

    @Schema(description = "头像URL")
    private String avatarUrl;

    @Schema(description = "认证状态(司机专用): 0待认证,1认证中,2已认证,3认证失败")
    private Integer authStatus;

    @Schema(description = "工作状态(司机专用): 0下线,1空闲,2接单中,3服务中")
    private Integer workStatus;
}
