package com.daijia.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daijia.payment.entity.OrderProfitSharing;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrderProfitSharingMapper extends BaseMapper<OrderProfitSharing> {

    @Select("SELECT * FROM order_profit_sharing WHERE order_id = #{orderId} LIMIT 1")
    OrderProfitSharing selectByOrderId(Long orderId);
}
