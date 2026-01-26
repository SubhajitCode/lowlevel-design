package org.lru.decorator;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import org.lru.core.Cache;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Decorator Pattern - Adds TTL (Time To Live) functionality to any Cache.
 * Items automatically expire after a specified duration.
 */
public class TTLCacheDecorator<K, V> extends CacheDecorator<K, V> {

    private final Map<K, Long> expirationTimes;
    private final long defaultTTLMillis;
    private final ScheduledExecutorService cleanupExecutor;

    public TTLCacheDecorator(Cache<K, V> delegate, long ttl, TimeUnit unit) {
        super(delegate);
        this.defaultTTLMillis = unit.toMillis(ttl);
        this.expirationTimes = new ConcurrentHashMap<>();
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "TTLCache-Cleanup");
            t.setDaemon(true);
            return t;
        });

        // Schedule periodic cleanup
        long cleanupInterval = Math.max(defaultTTLMillis / 2, 1000);
        cleanupExecutor.scheduleAtFixedRate(this::cleanup, cleanupInterval, cleanupInterval, TimeUnit.MILLISECONDS);
    }

    @Override
    public void put(K key, V value) {
        expirationTimes.put(key, System.currentTimeMillis() + defaultTTLMillis);
        super.put(key, value);
    }

    public void put(K key, V value, long ttl, TimeUnit unit) {
        expirationTimes.put(key, System.currentTimeMillis() + unit.toMillis(ttl));
        super.put(key, value);
    }

    @Override
    public V get(K key) {
        if (isExpired(key)) {
            remove(key);
            return null;
        }
        return super.get(key);
    }

    @Override
    public void remove(K key) {
        expirationTimes.remove(key);
        super.remove(key);
    }

    @Override
    public void clear() {
        expirationTimes.clear();
        super.clear();
    }

    @Override
    public boolean containsKey(K key) {
        if (isExpired(key)) {
            remove(key);
            return false;
        }
        return super.containsKey(key);
    }

    private boolean isExpired(K key) {
        Long expirationTime = expirationTimes.get(key);
        return expirationTime != null && System.currentTimeMillis() > expirationTime;
    }

    private void cleanup() {
        long now = System.currentTimeMillis();
        expirationTimes.forEach((key, expirationTime) -> {
            if (now > expirationTime) {
                remove(key);
            }
        });
    }

    public void shutdown() {
        cleanupExecutor.shutdown();
    }

    public long getTimeToLive(K key) {
        Long expirationTime = expirationTimes.get(key);
        if (expirationTime == null) {
            return -1;
        }
        long remaining = expirationTime - System.currentTimeMillis();
        return Math.max(0, remaining);
    }
}
