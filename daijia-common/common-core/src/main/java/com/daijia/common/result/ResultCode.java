package com.daijia.common.result;

import lombok.Getter;

/**
 * 统一响应状态码
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),

    // 认证相关
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    TOKEN_INVALID(40001, "Token无效"),
    TOKEN_EXPIRED(40002, "Token已过期"),

    // 参数相关
    PARAM_ERROR(40010, "参数错误"),
    PARAM_NULL(40011, "参数不能为空"),

    // 业务相关
    USER_NOT_FOUND(50001, "用户不存在"),
    DRIVER_NOT_FOUND(50002, "司机不存在"),
    ORDER_NOT_FOUND(50003, "订单不存在"),
    ORDER_STATUS_ERROR(50004, "订单状态异常"),
    DRIVER_NOT_ONLINE(50005, "司机不在线"),
    NO_DRIVER_NEARBY(50006, "附近暂无可用司机"),
    ORDER_GRAB_FAIL(50007, "抢单失败，订单已被接取"),
    PAY_FAIL(50008, "支付失败"),
    DRIVER_AUTH_FAIL(50009, "司机认证不通过"),
    DRIVER_NOT_AUTH(50010, "司机未完成认证"),
    REPEAT_ORDER(50011, "您有未完成的订单"),
    ;

    private final Integer code;
    private final String  message;

    ResultCode(Integer code, String message) {
        this.code    = code;
        this.message = message;
    }
}
