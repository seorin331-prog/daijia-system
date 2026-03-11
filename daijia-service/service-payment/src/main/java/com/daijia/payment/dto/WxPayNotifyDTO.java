package com.daijia.payment.dto;

import lombok.Data;

/**
 * 微信支付回调通知DTO
 */
@Data
public class WxPayNotifyDTO {
    private String outTradeNo;
    private String transactionId;
    private String tradeState;
    private String openid;
    private Integer totalAmount;
}
