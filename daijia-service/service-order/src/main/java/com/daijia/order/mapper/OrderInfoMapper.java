package com.daijia.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daijia.order.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfo> {

    /**
     * 查询超时未接单的订单
     */
    @Select("SELECT id FROM order_info WHERE order_status = 1 " +
            "AND TIMESTAMPDIFF(SECOND, create_time, NOW()) > #{seconds} AND is_deleted = 0")
    List<Long> selectTimeoutOrderIds(int seconds);

    /**
     * 查询待分账的订单
     */
    @Select("SELECT id FROM order_info WHERE order_status = 5 AND pay_status = 1 AND is_deleted = 0 LIMIT 100")
    List<Long> selectPendingSharingOrderIds();
}
