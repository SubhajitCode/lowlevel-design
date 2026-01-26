package org.lru.decorator;

import org.lru.core.Cache;

/**
 * Decorator Pattern - Abstract base decorator for Cache.
 * Wraps a Cache instance and delegates all operations to it.
 */
public abstract class CacheDecorator<K, V> implements Cache<K, V> {

    protected final Cache<K, V> delegate;

    protected CacheDecorator(Cache<K, V> delegate) {
        this.delegate = delegate;
    }

    @Override
    public void put(K key, V value) {
        delegate.put(key, value);
    }

    @Override
    public V get(K key) {
        return delegate.get(key);
    }

    @Override
    public void remove(K key) {
        delegate.remove(key);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int capacity() {
        return delegate.capacity();
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public void clear() {
        delegate.clear();
    }
}
