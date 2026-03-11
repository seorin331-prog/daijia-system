package com.daijia.common.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 订单号生成工具 - 日期+序列号方式
 * 格式: DJ + yyyyMMddHHmmss + 4位序列 = 20位
 */
public class OrderNoUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final AtomicInteger SEQ = new AtomicInteger(0);

    public static String generate() {
        int seq = SEQ.incrementAndGet() % 10000;
        return "DJ" + LocalDateTime.now().format(FMT) + String.format("%04d", seq);
    }
}
