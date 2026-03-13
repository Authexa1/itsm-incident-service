package com.itsm.incident.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Always-on cache enabler.
 * - dev profile    → Spring auto-wires ConcurrentMapCache (simple, no Redis)
 * - prod profile   → RedisConfig provides a RedisCacheManager
 */
@Configuration
@EnableCaching
public class CacheConfig {
    // No beans here — just enables the @Cacheable / @CacheEvict annotations globally.
    // The actual CacheManager bean is provided by:
    //   - RedisConfig   (active on all profiles except dev)
    //   - Spring Boot's auto-configuration for simple cache (dev profile)
}
