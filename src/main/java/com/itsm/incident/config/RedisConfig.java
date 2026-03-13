package com.itsm.incident.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Map;

/**
 * Azure Cache for Redis Configuration
 *
 * Connection: SSL/TLS on port 6380 (Azure Cache for Redis default)
 *
 * Required env variables:
 *   REDIS_HOST     - Azure Cache hostname, e.g. itsm-redis.redis.cache.windows.net
 *   REDIS_PORT     - 6380 (SSL) or 6379 (non-SSL for Azure VM Redis)
 *   REDIS_PASSWORD - Azure Cache access key or VM Redis password
 *   REDIS_SSL      - true for Azure Cache, false for VM-hosted Redis
 *
 * Cache TTLs:
 *   incidents       - 10 minutes  (frequently read, low volatility per record)
 *   sla-policies    - 60 minutes  (rarely changes)
 *   user-profiles   - 30 minutes
 */
@Slf4j
@Configuration
@org.springframework.context.annotation.Profile("!dev")  // dev profile uses simple in-memory cache
public class RedisConfig {

    @Value("${redis.host}")
    private String host;

    @Value("${redis.port:6380}")
    private int port;

    @Value("${redis.password}")
    private String password;

    @Value("${redis.ssl:true}")
    private boolean useSsl;

    @Bean
    public LettuceConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration redisConfig = new RedisStandaloneConfiguration();
        redisConfig.setHostName(host);
        redisConfig.setPort(port);
        redisConfig.setPassword(password);

        LettuceClientConfiguration.LettuceClientConfigurationBuilder builder =
                LettuceClientConfiguration.builder()
                        .commandTimeout(Duration.ofSeconds(5));

        if (useSsl) {
            builder.useSsl().disablePeerVerification(); // for dev; enable peer verification in prod with cert
        }

        log.info("[Redis] Connecting to Azure Cache for Redis: host={} port={} ssl={}", host, port, useSsl);
        return new LettuceConnectionFactory(redisConfig, builder.build());
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(LettuceConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public RedisCacheManager cacheManager(LettuceConnectionFactory factory) {
        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer();

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration
                .defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer))
                .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> cacheConfigs = Map.of(
            "incidents",    defaultConfig.entryTtl(Duration.ofMinutes(10)),
            "sla-policies", defaultConfig.entryTtl(Duration.ofMinutes(60)),
            "users",        defaultConfig.entryTtl(Duration.ofMinutes(30))
        );

        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }
}
