package org.lru.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.lru.strategy.EvictionStrategy;
import org.lru.strategy.LRUEvictionStrategy;
import org.lru.listener.EvictionListener;

/**
 * LRU Cache implementation with multiple design patterns:
 * - Implements Cache interface (Interface pattern)
 * - Uses EvictionStrategy (Strategy pattern)
 * - Supports EvictionListener (Observer pattern)
 * - Provides Builder for construction (Builder pattern)
 */
public class LRUCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private final Map<K, V> data;
    private final EvictionStrategy<K> evictionStrategy;
    private final List<EvictionListener<K, V>> listeners;
    private final boolean threadSafe;
    private final Object lock = new Object();

    /**
     * Simple constructor for backward compatibility.
     */
    public LRUCache(Integer capacity) {
        this(capacity, new LRUEvictionStrategy<>(), new ArrayList<>(), true);
    }

    /**
     * Full constructor used by Builder.
     */
    private LRUCache(int capacity, EvictionStrategy<K> evictionStrategy,
                     List<EvictionListener<K, V>> listeners, boolean threadSafe) {
        this.capacity = capacity;
        this.data = new HashMap<>();
        this.evictionStrategy = evictionStrategy;
        this.listeners = listeners;
        this.threadSafe = threadSafe;
    }

    @Override
    public void put(K key, V value) {
        if (threadSafe) {
            synchronized (lock) {
                doPut(key, value);
            }
        } else {
            doPut(key, value);
        }
    }

    private void doPut(K key, V value) {
        if (data.containsKey(key)) {
            data.put(key, value);
            evictionStrategy.recordAccess(key);
        } else {
            if (data.size() >= capacity) {
                evictOne();
            }
            data.put(key, value);
            evictionStrategy.recordInsertion(key);
        }
    }

    @Override
    public V get(K key) {
        if (threadSafe) {
            synchronized (lock) {
                return doGet(key);
            }
        } else {
            return doGet(key);
        }
    }

    private V doGet(K key) {
        if (data.containsKey(key)) {
            evictionStrategy.recordAccess(key);
            return data.get(key);
        }
        return null;
    }

    @Override
    public void remove(K key) {
        if (threadSafe) {
            synchronized (lock) {
                doRemove(key, EvictionListener.EvictionReason.EXPLICIT);
            }
        } else {
            doRemove(key, EvictionListener.EvictionReason.EXPLICIT);
        }
    }

    private void doRemove(K key, EvictionListener.EvictionReason reason) {
        if (data.containsKey(key)) {
            V value = data.remove(key);
            evictionStrategy.remove(key);
            notifyListeners(key, value, reason);
        }
    }

    @Override
    public int size() {
        if (threadSafe) {
            synchronized (lock) {
                return data.size();
            }
        }
        return data.size();
    }

    @Override
    public int capacity() {
        return capacity;
    }

    @Override
    public boolean containsKey(K key) {
        if (threadSafe) {
            synchronized (lock) {
                return data.containsKey(key);
            }
        }
        return data.containsKey(key);
    }

    @Override
    public void clear() {
        if (threadSafe) {
            synchronized (lock) {
                doClear();
            }
        } else {
            doClear();
        }
    }

    private void doClear() {
        for (Map.Entry<K, V> entry : data.entrySet()) {
            notifyListeners(entry.getKey(), entry.getValue(),
                    EvictionListener.EvictionReason.CLEARED);
        }
        data.clear();
        evictionStrategy.clear();
    }

    private void evictOne() {
        K evictionCandidate = evictionStrategy.getEvictionCandidate();
        if (evictionCandidate != null) {
            V value = data.remove(evictionCandidate);
            evictionStrategy.remove(evictionCandidate);
            notifyListeners(evictionCandidate, value,
                    EvictionListener.EvictionReason.CAPACITY);
        }
    }

    private void notifyListeners(K key, V value, EvictionListener.EvictionReason reason) {
        for (EvictionListener<K, V> listener : listeners) {
            listener.onEviction(key, value, reason);
        }
    }

    /**
     * Add an eviction listener at runtime.
     */
    public void addEvictionListener(EvictionListener<K, V> listener) {
        if (threadSafe) {
            synchronized (lock) {
                listeners.add(listener);
            }
        } else {
            listeners.add(listener);
        }
    }

    /**
     * Remove an eviction listener.
     */
    public void removeEvictionListener(EvictionListener<K, V> listener) {
        if (threadSafe) {
            synchronized (lock) {
                listeners.remove(listener);
            }
        } else {
            listeners.remove(listener);
        }
    }

    // Legacy method names for backward compatibility
    public Integer getCapaCity() {
        return capacity;
    }

    public Integer getSize() {
        return size();
    }

    // ==================== Builder Pattern ====================

    public static <K, V> Builder<K, V> builder() {
        return new Builder<>();
    }

    public static class Builder<K, V> {
        private int capacity = 16;
        private EvictionStrategy<K> evictionStrategy;
        private final List<EvictionListener<K, V>> listeners = new ArrayList<>();
        private boolean threadSafe = true;

        public Builder<K, V> capacity(int capacity) {
            this.capacity = capacity;
            return this;
        }

        public Builder<K, V> evictionStrategy(EvictionStrategy<K> strategy) {
            this.evictionStrategy = strategy;
            return this;
        }

        public Builder<K, V> evictionListener(EvictionListener<K, V> listener) {
            this.listeners.add(listener);
            return this;
        }

        public Builder<K, V> threadSafe(boolean threadSafe) {
            this.threadSafe = threadSafe;
            return this;
        }

        public LRUCache<K, V> build() {
            if (evictionStrategy == null) {
                evictionStrategy = new LRUEvictionStrategy<>();
            }
            return new LRUCache<>(capacity, evictionStrategy, listeners, threadSafe);
        }
    }
}
