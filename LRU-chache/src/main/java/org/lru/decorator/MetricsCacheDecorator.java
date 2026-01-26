package org.lru.decorator;

import java.util.concurrent.atomic.AtomicLong;
import org.lru.core.Cache;

/**
 * Decorator Pattern - Adds metrics/statistics tracking to any Cache.
 * Tracks hits, misses, puts, and evictions.
 */
public class MetricsCacheDecorator<K, V> extends CacheDecorator<K, V> {

    private final AtomicLong hits = new AtomicLong(0);
    private final AtomicLong misses = new AtomicLong(0);
    private final AtomicLong puts = new AtomicLong(0);
    private final AtomicLong removals = new AtomicLong(0);

    public MetricsCacheDecorator(Cache<K, V> delegate) {
        super(delegate);
    }

    @Override
    public void put(K key, V value) {
        puts.incrementAndGet();
        super.put(key, value);
    }

    @Override
    public V get(K key) {
        V value = super.get(key);
        if (value != null) {
            hits.incrementAndGet();
        } else {
            misses.incrementAndGet();
        }
        return value;
    }

    @Override
    public void remove(K key) {
        removals.incrementAndGet();
        super.remove(key);
    }

    @Override
    public void clear() {
        removals.addAndGet(size());
        super.clear();
    }

    // Metrics accessors

    public long getHits() {
        return hits.get();
    }

    public long getMisses() {
        return misses.get();
    }

    public long getPuts() {
        return puts.get();
    }

    public long getRemovals() {
        return removals.get();
    }

    public long getTotalRequests() {
        return hits.get() + misses.get();
    }

    public double getHitRate() {
        long total = getTotalRequests();
        return total == 0 ? 0.0 : (double) hits.get() / total;
    }

    public double getMissRate() {
        long total = getTotalRequests();
        return total == 0 ? 0.0 : (double) misses.get() / total;
    }

    public void resetMetrics() {
        hits.set(0);
        misses.set(0);
        puts.set(0);
        removals.set(0);
    }

    public CacheStats getStats() {
        return new CacheStats(hits.get(), misses.get(), puts.get(), removals.get());
    }

    public record CacheStats(long hits, long misses, long puts, long removals) {
        public long totalRequests() {
            return hits + misses;
        }

        public double hitRate() {
            long total = totalRequests();
            return total == 0 ? 0.0 : (double) hits / total;
        }

        @Override
        public String toString() {
            return String.format("CacheStats{hits=%d, misses=%d, puts=%d, removals=%d, hitRate=%.2f%%}",
                    hits, misses, puts, removals, hitRate() * 100);
        }
    }
}
