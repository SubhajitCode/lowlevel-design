package org.lru.strategy;

/**
 * Strategy Pattern - Defines the eviction policy algorithm.
 * Different implementations provide different eviction behaviors.
 */
public interface EvictionStrategy<K> {

    void recordAccess(K key);

    void recordInsertion(K key);

    K getEvictionCandidate();

    void remove(K key);

    void clear();
}
