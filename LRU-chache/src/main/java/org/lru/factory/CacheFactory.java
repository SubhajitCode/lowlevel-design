package org.lru.factory;

import java.util.concurrent.TimeUnit;
import org.lru.core.Cache;
import org.lru.core.LRUCache;
import org.lru.strategy.LRUEvictionStrategy;
import org.lru.strategy.LFUEvictionStrategy;
import org.lru.strategy.FIFOEvictionStrategy;
import org.lru.strategy.EvictionStrategy;
import org.lru.decorator.LoggingCacheDecorator;
import org.lru.decorator.MetricsCacheDecorator;
import org.lru.decorator.TTLCacheDecorator;

/**
 * Factory Pattern - Creates different types of caches with various configurations.
 * Provides a simple API to create caches without knowing implementation details.
 */
public class CacheFactory {

    public enum CacheType {
        LRU,    // Least Recently Used
        LFU,    // Least Frequently Used
        FIFO    // First In First Out
    }

    /**
     * Create a cache with the specified eviction policy.
     */
    public static <K, V> Cache<K, V> create(CacheType type, int capacity) {
        EvictionStrategy<K> strategy = createStrategy(type);
        return LRUCache.<K, V>builder()
                .capacity(capacity)
                .evictionStrategy(strategy)
                .build();
    }

    /**
     * Create a cache with logging enabled.
     */
    public static <K, V> Cache<K, V> createWithLogging(CacheType type, int capacity, String name) {
        Cache<K, V> cache = create(type, capacity);
        return new LoggingCacheDecorator<>(cache, name);
    }

    /**
     * Create a cache with metrics tracking.
     */
    public static <K, V> MetricsCacheDecorator<K, V> createWithMetrics(CacheType type, int capacity) {
        Cache<K, V> cache = create(type, capacity);
        return new MetricsCacheDecorator<>(cache);
    }

    /**
     * Create a cache with TTL (Time To Live) support.
     */
    public static <K, V> TTLCacheDecorator<K, V> createWithTTL(CacheType type, int capacity,
                                                                long ttl, TimeUnit unit) {
        Cache<K, V> cache = create(type, capacity);
        return new TTLCacheDecorator<>(cache, ttl, unit);
    }

    /**
     * Create a fully-featured cache with logging, metrics, and TTL.
     */
    public static <K, V> Cache<K, V> createFullFeatured(CacheType type, int capacity,
                                                         String name, long ttl, TimeUnit unit) {
        Cache<K, V> cache = create(type, capacity);
        cache = new LoggingCacheDecorator<>(cache, name);
        cache = new MetricsCacheDecorator<>(cache);
        cache = new TTLCacheDecorator<>(cache, ttl, unit);
        return cache;
    }

    /**
     * Create a simple LRU cache (convenience method).
     */
    public static <K, V> Cache<K, V> createLRU(int capacity) {
        return create(CacheType.LRU, capacity);
    }

    /**
     * Create a simple LFU cache (convenience method).
     */
    public static <K, V> Cache<K, V> createLFU(int capacity) {
        return create(CacheType.LFU, capacity);
    }

    /**
     * Create a simple FIFO cache (convenience method).
     */
    public static <K, V> Cache<K, V> createFIFO(int capacity) {
        return create(CacheType.FIFO, capacity);
    }

    @SuppressWarnings("unchecked")
    private static <K> EvictionStrategy<K> createStrategy(CacheType type) {
        return switch (type) {
            case LRU -> new LRUEvictionStrategy<>();
            case LFU -> new LFUEvictionStrategy<>();
            case FIFO -> new FIFOEvictionStrategy<>();
        };
    }
}
