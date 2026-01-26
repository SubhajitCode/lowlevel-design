package org.lru.listener;

/**
 * Observer Pattern - Listener interface for cache eviction events.
 * Implementations can react when items are evicted from the cache.
 */
@FunctionalInterface
public interface EvictionListener<K, V> {

    void onEviction(K key, V value, EvictionReason reason);

    enum EvictionReason {
        CAPACITY,   // Evicted due to capacity limit
        EXPLICIT,   // Explicitly removed via remove()
        EXPIRED,    // TTL expired (for TTL-enabled caches)
        CLEARED     // Cache was cleared
    }
}
