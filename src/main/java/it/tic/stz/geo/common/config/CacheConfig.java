package it.tic.stz.geo.common.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import it.tic.stz.geo.common.ApiCacheSpec;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager manager = new SimpleCacheManager();
        List<CaffeineCache> caches = Arrays.stream(ApiCacheSpec.values())
                .map(spec -> new CaffeineCache(
                        spec.getCacheName(),
                        Caffeine.newBuilder()
                                .recordStats()
                                .expireAfterWrite(spec.getTtlSeconds(), TimeUnit.SECONDS)
                                .maximumSize(spec.getMaxSize())
                                .build()
                ))
                .toList();
        manager.setCaches(caches);
        return manager;
    }
}
