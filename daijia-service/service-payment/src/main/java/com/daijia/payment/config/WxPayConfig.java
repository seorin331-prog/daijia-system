package com.daijia.payment.config;

import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.Config;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 微信支付V3配置
 * 使用 RSAAutoCertificateConfig 自动管理平台证书（推荐方式）
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "wx.pay")
public class WxPayConfig {

    /** 小程序 AppID */
    private String appid;

    /** 商户号 */
    private String mchid;

    /** 商户API私钥路径，如 classpath:cert/apiclient_key.pem */
    private String privateKeyPath;

    /** 商户证书序列号 */
    private String mchSerialNo;

    /** APIv3密钥（32位） */
    private String apiV3Key;

    /** 支付结果回调地址（必须是公网HTTPS） */
    private String notifyUrl;

    /**
     * 构建微信支付核心配置
     * RSAAutoCertificateConfig 会自动从微信下载并缓存平台证书
     */
    @Bean
    public Config wxPayCoreConfig() {
        // 判断是否已配置真实商户信息
        if (mchid == null || mchid.startsWith("YOUR_") || mchid.isBlank()) {
            log.warn("=== 微信支付未配置真实商户号，将使用演示模式 ===");
            return null;  // 演示模式下返回 null，在 Service 层做判断
        }

        try {
            return new RSAAutoCertificateConfig.Builder()
                    .merchantId(mchid)
                    .privateKeyFromPath(resolveClasspath(privateKeyPath))
                    .merchantSerialNumber(mchSerialNo)
                    .apiV3Key(apiV3Key)
                    .build();
        } catch (Exception e) {
            log.error("微信支付配置初始化失败，请检查证书文件和商户信息: {}", e.getMessage());
            return null;
        }
    }

    /** 处理 classpath: 前缀 */
    private String resolveClasspath(String path) {
        if (path != null && path.startsWith("classpath:")) {
            String relativePath = path.substring("classpath:".length());
            return getClass().getClassLoader().getResource(relativePath).getPath();
        }
        return path;
    }
}
