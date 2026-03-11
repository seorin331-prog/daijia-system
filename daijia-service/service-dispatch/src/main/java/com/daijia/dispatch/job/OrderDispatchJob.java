package com.daijia.dispatch.job;

import com.daijia.common.exception.BusinessException;
import com.daijia.dispatch.service.OrderDispatchService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单调度 XXL-JOB 任务处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderDispatchJob {

    private final OrderDispatchService dispatchService;

    /**
     * 扫描待接单订单，推送给附近司机
     * Cron: 0/5 * * * * ? (每5秒)
     */
    @XxlJob("orderDispatchJobHandler")
    public ReturnT<String> orderDispatch(String param) {
        try {
            log.debug("执行订单调度任务...");
            int dispatchCount = dispatchService.dispatchWaitingOrders();
            return ReturnT.SUCCESS;
        } catch (Exception e) {
            log.error("订单调度任务异常", e);
            return new ReturnT<>(ReturnT.FAIL_CODE, e.getMessage());
        }
    }

    /**
     * Spring Scheduled 兜底调度（无需XxlJob Admin配置）
     * 每5秒执行一次
     */
    @Scheduled(fixedDelay = 5000)
    public void scheduledOrderDispatch() {
        try {
            dispatchService.dispatchWaitingOrders();
        } catch (Exception e) {
            log.error("定时调度任务异常", e);
        }
    }

    /**
     * 超时订单处理（乘客60秒内无人接单）
     * Cron: 0/30 * * * * ? (每30秒)
     */
    @XxlJob("orderTimeoutJobHandler")
    public ReturnT<String> orderTimeout(String param) {
        try {
            dispatchService.handleTimeoutOrders();
            return ReturnT.SUCCESS;
        } catch (Exception e) {
            log.error("超时订单处理异常", e);
            return new ReturnT<>(ReturnT.FAIL_CODE, e.getMessage());
        }
    }

    /**
     * 定时分账任务 - 支付完成24小时后执行
     * Cron: 0 0 2 * * ? (每天凌晨2点)
     */
    @XxlJob("profitSharingJobHandler")
    public ReturnT<String> profitSharing(String param) {
        try {
            dispatchService.executeProfitSharing();
            return ReturnT.SUCCESS;
        } catch (Exception e) {
            log.error("分账任务异常", e);
            return new ReturnT<>(ReturnT.FAIL_CODE, e.getMessage());
        }
    }
}
