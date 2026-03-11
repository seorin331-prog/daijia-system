package com.daijia.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 微信小程序登录请求DTO
 */
@Data
@Schema(description = "微信小程序登录请求")
public class LoginDTO {

    @NotBlank(message = "微信code不能为空")
    @Schema(description = "微信小程序授权code", required = true)
    private String code;

    @Schema(description = "用户昵称")
    private String nickName;

    @Schema(description = "用户头像URL")
    private String avatarUrl;
}
