package com.daijia.common.enums;

import lombok.Getter;

/**
 * 订单状态枚举
 */
@Getter
public enum OrderStatus {

    WAITING_ACCEPT(1, "待接单"),
    ACCEPTED(2, "已接单"),
    DRIVER_ARRIVED(3, "司机已到达"),
    DRIVING(4, "代驾中"),
    FINISHED(5, "已完成"),
    CANCELLED(6, "已取消"),
    TIMEOUT_CANCELLED(7, "超时取消");

    private final Integer code;
    private final String  desc;

    OrderStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderStatus of(Integer code) {
        for (OrderStatus s : values()) {
            if (s.code.equals(code)) return s;
        }
        return null;
    }
}
