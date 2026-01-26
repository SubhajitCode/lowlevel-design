package org.lru.core;

/**
 * Cache Interface - Base abstraction for all cache implementations.
 * Enables polymorphism and supports Decorator pattern.
 */
public interface Cache<K, V> {

    void put(K key, V value);

    V get(K key);

    void remove(K key);

    int size();

    int capacity();

    boolean containsKey(K key);

    void clear();
}
