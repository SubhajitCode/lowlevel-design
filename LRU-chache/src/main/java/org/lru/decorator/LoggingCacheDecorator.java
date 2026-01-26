package org.lru.decorator;

import java.util.logging.Logger;
import org.lru.core.Cache;

/**
 * Decorator Pattern - Adds logging functionality to any Cache.
 * Logs all cache operations for debugging and monitoring.
 */
public class LoggingCacheDecorator<K, V> extends CacheDecorator<K, V> {

    private static final Logger logger = Logger.getLogger(LoggingCacheDecorator.class.getName());
    private final String cacheName;

    public LoggingCacheDecorator(Cache<K, V> delegate) {
        this(delegate, "Cache");
    }

    public LoggingCacheDecorator(Cache<K, V> delegate, String cacheName) {
        super(delegate);
        this.cacheName = cacheName;
    }

    @Override
    public void put(K key, V value) {
        logger.info(() -> String.format("[%s] PUT key=%s, value=%s", cacheName, key, value));
        super.put(key, value);
        logger.fine(() -> String.format("[%s] PUT complete, size=%d", cacheName, size()));
    }

    @Override
    public V get(K key) {
        V value = super.get(key);
        if (value != null) {
            logger.info(() -> String.format("[%s] GET HIT key=%s, value=%s", cacheName, key, value));
        } else {
            logger.info(() -> String.format("[%s] GET MISS key=%s", cacheName, key));
        }
        return value;
    }

    @Override
    public void remove(K key) {
        logger.info(() -> String.format("[%s] REMOVE key=%s", cacheName, key));
        super.remove(key);
    }

    @Override
    public void clear() {
        logger.info(() -> String.format("[%s] CLEAR (size was %d)", cacheName, size()));
        super.clear();
    }
}
