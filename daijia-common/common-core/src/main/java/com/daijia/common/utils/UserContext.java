package com.daijia.common.utils;

/**
 * 用户上下文 - 基于ThreadLocal存储当前请求用户信息
 */
public class UserContext {

    private static final ThreadLocal<Long>   USER_ID   = new ThreadLocal<>();
    private static final ThreadLocal<String> USER_TYPE = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static void setUserType(String userType) {
        USER_TYPE.set(userType);
    }

    public static String getUserType() {
        return USER_TYPE.get();
    }

    public static void clear() {
        USER_ID.remove();
        USER_TYPE.remove();
    }

    // 用户类型常量
    public static final String TYPE_PASSENGER = "PASSENGER";
    public static final String TYPE_DRIVER    = "DRIVER";
    public static final String TYPE_SYS_USER  = "SYS_USER";
}
