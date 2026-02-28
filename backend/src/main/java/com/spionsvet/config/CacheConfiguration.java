package com.spionsvet.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * 缓存配置
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Configuration
@EnableCaching
public class CacheConfiguration {
    // 使用 Spring Boot 默认的 Caffeine 缓存
    // 缓存配置可在 application.yml 中自定义
}
