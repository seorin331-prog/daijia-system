package com.daijia.payment.dto;

import lombok.Data;

/**
 * 微信支付JSAPI参数DTO（返回给小程序调用wx.requestPayment）
 */
@Data
public class WxPayOrderDTO {
    private String appId;
    private String timeStamp;
    private String nonceStr;
    private String packageStr;
    private String signType;
    private String paySign;
}
