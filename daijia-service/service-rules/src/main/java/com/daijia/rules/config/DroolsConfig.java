package com.daijia.rules.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

/**
 * Drools 规则引擎配置（保留以兼容，实际费用计算使用纯Java实现）
 */
@Slf4j
@Configuration
public class DroolsConfig {
    // FeeRuleServiceImpl 已改为纯Java实现，无需 Drools KieContainer
}
