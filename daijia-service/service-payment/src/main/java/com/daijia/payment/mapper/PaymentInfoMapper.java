package com.daijia.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daijia.payment.entity.PaymentInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PaymentInfoMapper extends BaseMapper<PaymentInfo> {

    @Select("SELECT * FROM payment_info WHERE out_trade_no = #{outTradeNo} LIMIT 1")
    PaymentInfo selectByOutTradeNo(String outTradeNo);

    @Select("SELECT * FROM payment_info WHERE order_id = #{orderId} ORDER BY id DESC LIMIT 1")
    PaymentInfo selectByOrderId(Long orderId);
}
