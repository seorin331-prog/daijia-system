package com.daijia.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.daijia.order.dto.*;
import com.daijia.order.entity.OrderInfo;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<OrderInfo> {

    /**
     * 乘客下单
     */
    OrderInfo createOrder(CreateOrderDTO dto);

    /**
     * 司机抢单
     */
    Boolean grabOrder(Long orderId, Long driverId);

    /**
     * 司机到达起点
     */
    void driverArrived(Long orderId, Long driverId);

    /**
     * 开始代驾
     */
    void startDriving(Long orderId, Long driverId, StartDrivingDTO dto);

    /**
     * 结束代驾
     */
    OrderBillDTO endDriving(Long orderId, Long driverId, EndDrivingDTO dto);

    /**
     * 乘客取消订单
     */
    void cancelOrder(Long orderId, Long passengerId, String cancelReason);

    /**
     * 查询待调度订单
     */
    List<OrderDispatchQueryDTO> getWaitingOrders();

    /**
     * 查询超时订单
     */
    List<Long> getTimeoutOrderIds(int seconds);

    /**
     * 查询待分账订单
     */
    List<Long> getPendingSharingOrderIds();

    /**
     * 更新支付状态
     */
    void updatePayStatus(Long orderId, Integer payStatus, String wxTransactionId);

    /**
     * 获取订单的司机ID
     */
    Long getDriverIdByOrderId(Long orderId);

    /**
     * 乘客订单列表
     */
    IPage<OrderInfo> passengerOrderList(Long passengerId, Integer page, Integer size);

    /**
     * 司机订单列表
     */
    IPage<OrderInfo> driverOrderList(Long driverId, Integer page, Integer size);
}
