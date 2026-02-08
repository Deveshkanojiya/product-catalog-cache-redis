package com.example.product_catalog_cache.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
public class RedisTestRunner {

    @Bean
    CommandLineRunner testRedis(RedisTemplate<String, Object> redisTemplate) {
        return args -> {
            redisTemplate.opsForValue().set("ping", "pong");
            Object value = redisTemplate.opsForValue().get("ping");
            System.out.println("🔴 Redis test value: " + value);
        };
    }
}
