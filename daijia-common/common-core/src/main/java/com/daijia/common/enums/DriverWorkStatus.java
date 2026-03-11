package com.daijia.common.enums;

import lombok.Getter;

/**
 * 司机工作状态
 */
@Getter
public enum DriverWorkStatus {

    OFFLINE(0, "下线"),
    IDLE(1, "空闲"),
    ACCEPTING(2, "接单中"),
    SERVING(3, "服务中");

    private final Integer code;
    private final String  desc;

    DriverWorkStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
