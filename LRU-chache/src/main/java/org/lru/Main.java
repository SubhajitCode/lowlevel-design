package org.lru;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.lru.core.Cache;
import org.lru.core.LRUCache;
import org.lru.factory.CacheFactory;
import org.lru.decorator.LoggingCacheDecorator;
import org.lru.decorator.MetricsCacheDecorator;
import org.lru.decorator.TTLCacheDecorator;
import org.lru.listener.EvictionListener;
import org.lru.strategy.LRUEvictionStrategy;
import org.lru.strategy.LFUEvictionStrategy;
import org.lru.strategy.FIFOEvictionStrategy;

/**
 * Demonstrates all implemented design patterns.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Design Patterns Demo ===\n");

        // 1. Builder Pattern Demo
        demoBuilderPattern();

        // 2. Strategy Pattern Demo
        demoStrategyPattern();

        // 3. Observer Pattern Demo
        demoObserverPattern();

        // 4. Decorator Pattern Demo
        demoDecoratorPattern();

        // 5. Factory Pattern Demo
        demoFactoryPattern();

        // 6. Concurrent Access Demo
        demoConcurrentAccess();
    }

    private static void demoBuilderPattern() {
        System.out.println("--- 1. Builder Pattern ---");

        // Using builder for flexible configuration
        LRUCache<String, Integer> cache = LRUCache.<String, Integer>builder()
                .capacity(100)
                .evictionStrategy(new LRUEvictionStrategy<>())
                .evictionListener((key, value, reason) ->
                        System.out.println("  [Builder Demo] Evicted: " + key + " -> " + value))
                .threadSafe(true)
                .build();

        cache.put("one", 1);
        cache.put("two", 2);
        System.out.println("  Created cache with capacity: " + cache.capacity());
        System.out.println("  Cache size: " + cache.size());
        System.out.println();
    }

    private static void demoStrategyPattern() {
        System.out.println("--- 2. Strategy Pattern (Different Eviction Policies) ---");

        // LRU Strategy
        Cache<String, String> lruCache = LRUCache.<String,String>builder()
                .capacity(2)
                .evictionStrategy(new LRUEvictionStrategy<>())
                .build();

        lruCache.put("a", "A");
        lruCache.put("b", "B");
        lruCache.get("a");  // Access 'a' to make it recently used
        lruCache.put("c", "C");  // 'b' should be evicted (least recently used)

        System.out.println("  LRU Cache - after put(a,b), get(a), put(c):");
        System.out.println("    a: " + lruCache.get("a"));  // Should exist
        System.out.println("    b: " + lruCache.get("b"));  // Should be null (evicted)
        System.out.println("    c: " + lruCache.get("c"));  // Should exist

        // FIFO Strategy
        Cache<String, String> fifoCache = LRUCache.<String, String>builder()
                .capacity(2)
                .evictionStrategy(new FIFOEvictionStrategy<>())
                .build();

        fifoCache.put("a", "A");
        fifoCache.put("b", "B");
        fifoCache.get("a");  // Access doesn't matter for FIFO
        fifoCache.put("c", "C");  // 'a' should be evicted (first in)

        System.out.println("  FIFO Cache - after put(a,b), get(a), put(c):");
        System.out.println("    a: " + fifoCache.get("a"));  // Should be null (evicted)
        System.out.println("    b: " + fifoCache.get("b"));  // Should exist
        System.out.println("    c: " + fifoCache.get("c"));  // Should exist
        System.out.println();
    }

    private static void demoObserverPattern() {
        System.out.println("--- 3. Observer Pattern (Eviction Listeners) ---");

        LRUCache<String, String> cache = LRUCache.<String, String>builder()
                .capacity(2)
                .evictionListener((key, value, reason) ->
                        System.out.println("  Listener 1: Evicted '" + key + "' reason: " + reason))
                .evictionListener((key, value, reason) ->
                        System.out.println("  Listener 2: Logging eviction of '" + key + "'"))
                .build();

        cache.put("first", "1");
        cache.put("second", "2");
        System.out.println("  Adding third item (triggers eviction):");
        cache.put("third", "3");  // Triggers eviction notification
        System.out.println();
    }

    private static void demoDecoratorPattern() {
        System.out.println("--- 4. Decorator Pattern ---");

        // Base cache
        Cache<String, Integer> baseCache = CacheFactory.createLRU(10);

        // Wrap with logging
        Cache<String, Integer> loggingCache = new LoggingCacheDecorator<>(baseCache, "MyCache");

        // Wrap with metrics
        MetricsCacheDecorator<String, Integer> metricsCache =
                new MetricsCacheDecorator<>(loggingCache);

        System.out.println("  Performing cache operations (with logging):");
        metricsCache.put("key1", 100);
        metricsCache.put("key2", 200);
        metricsCache.get("key1");  // Hit
        metricsCache.get("key3");  // Miss

        System.out.println("\n  Metrics:");
        System.out.println("    " + metricsCache.getStats());

        // TTL Demo
        System.out.println("\n  TTL Cache Demo:");
        TTLCacheDecorator<String, String> ttlCache = new TTLCacheDecorator<>(
                CacheFactory.createLRU(10), 500, TimeUnit.MILLISECONDS);

        ttlCache.put("temp", "value");
        System.out.println("    Immediately after put: " + ttlCache.get("temp"));
        System.out.println("    TTL remaining: " + ttlCache.getTimeToLive("temp") + "ms");

        try {
            Thread.sleep(600);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("    After 600ms: " + ttlCache.get("temp") + " (expired)");
        ttlCache.shutdown();
        System.out.println();
    }

    private static void demoFactoryPattern() {
        System.out.println("--- 5. Factory Pattern ---");

        // Simple cache creation
        Cache<String, String> lruCache = CacheFactory.createLRU(100);
        Cache<String, String> lfuCache = CacheFactory.createLFU(100);
        Cache<String, String> fifoCache = CacheFactory.createFIFO(100);

        System.out.println("  Created caches using factory:");
        System.out.println("    LRU Cache capacity: " + lruCache.capacity());
        System.out.println("    LFU Cache capacity: " + lfuCache.capacity());
        System.out.println("    FIFO Cache capacity: " + fifoCache.capacity());

        // Create with metrics using factory
        MetricsCacheDecorator<String, Integer> metricsCache =
                CacheFactory.createWithMetrics(CacheFactory.CacheType.LRU, 50);
        metricsCache.put("test", 1);
        System.out.println("    Metrics Cache puts: " + metricsCache.getPuts());
        System.out.println();
    }

    private static void demoConcurrentAccess() {
        System.out.println("--- 6. Concurrent Access Demo ---");

        LRUCache<String, String> cache = LRUCache.<String, String>builder()
                .capacity(10)
                .threadSafe(true)
                .build();

        try (ExecutorService executorService = Executors.newFixedThreadPool(5)) {
            for (int i = 0; i < 5; i++) {
                int threadId = i;
                executorService.submit(() -> {
                    for (int j = 0; j < 3; j++) {
                        String key = "Thread-" + threadId + "-Key-" + j;
                        cache.put(key, "Value-" + threadId + "-" + j);
                    }
                });
            }
            executorService.shutdown();
            executorService.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("  After concurrent access, cache size: " + cache.size());
        System.out.println("\n=== Demo Complete ===");
    }
}
