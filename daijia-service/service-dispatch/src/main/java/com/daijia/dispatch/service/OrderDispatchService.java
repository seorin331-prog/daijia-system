package com.daijia.dispatch.service;

/**
 * 订单调度服务接口
 */
public interface OrderDispatchService {

    /**
     * 调度待接单订单（搜索附近司机并推送）
     * @return 推送次数
     */
    int dispatchWaitingOrders();

    /**
     * 处理超时未接单订单（自动取消）
     */
    void handleTimeoutOrders();

    /**
     * 执行分账任务
     */
    void executeProfitSharing();
}
