package com.daijia.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daijia.order.dto.EndDrivingDTO;
import com.daijia.order.dto.OrderBillDTO;
import com.daijia.order.entity.OrderBill;
import com.daijia.order.entity.OrderInfo;

/**
 * 订单账单服务接口
 */
public interface OrderBillService extends IService<OrderBill> {

    /**
     * 计算并保存账单
     */
    OrderBillDTO calculateAndSaveBill(OrderInfo order, EndDrivingDTO dto);

    /**
     * 根据订单ID获取账单
     */
    OrderBillDTO getBillByOrderId(Long orderId);
}
