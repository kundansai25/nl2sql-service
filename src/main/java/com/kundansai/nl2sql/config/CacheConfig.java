package com.kundansai.nl2sql.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configures Caffeine-backed caches.
 *
 * <ul>
 *   <li>{@code schema} — long-lived; the database shape rarely changes.</li>
 *   <li>{@code sqlGeneration} — bounded with TTL; reuses generated SQL for repeated
 *       questions to avoid redundant LLM calls.</li>
 * </ul>
 */
@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.registerCustomCache("schema",
                Caffeine.newBuilder()
                        .maximumSize(16)
                        .expireAfterWrite(Duration.ofHours(1))
                        .build());
        manager.registerCustomCache("sqlGeneration",
                Caffeine.newBuilder()
                        .maximumSize(1_000)
                        .expireAfterWrite(Duration.ofMinutes(30))
                        .recordStats()
                        .build());
        return manager;
    }
}
