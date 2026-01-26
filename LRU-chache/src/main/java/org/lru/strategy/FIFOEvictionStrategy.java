package org.lru.strategy;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Strategy Pattern - FIFO (First In First Out) eviction strategy.
 * Evicts the oldest item regardless of access pattern.
 */
public class FIFOEvictionStrategy<K> implements EvictionStrategy<K> {

    private final Queue<K> insertionOrder;

    public FIFOEvictionStrategy() {
        this.insertionOrder = new LinkedList<>();
    }

    @Override
    public void recordAccess(K key) {
        // FIFO doesn't care about access patterns
    }

    @Override
    public void recordInsertion(K key) {
        insertionOrder.offer(key);
    }

    @Override
    public K getEvictionCandidate() {
        return insertionOrder.peek();
    }

    @Override
    public void remove(K key) {
        insertionOrder.remove(key);
    }

    @Override
    public void clear() {
        insertionOrder.clear();
    }
}
