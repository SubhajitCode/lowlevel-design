package org.lru.strategy;

import java.util.HashMap;
import java.util.Map;
import org.lru.util.Node;

/**
 * Strategy Pattern - LFU (Least Frequently Used) eviction strategy.
 * Evicts the item that has been accessed the least number of times.
 */
public class LFUEvictionStrategy<K> implements EvictionStrategy<K> {

    private final Map<K, Integer> frequencyMap;
    private final Map<Integer, Node<K>> frequencyListHeads;
    private final Map<Integer, Node<K>> frequencyListTails;
    private final Map<K, Node<K>> nodeMap;
    private int minFrequency;

    public LFUEvictionStrategy() {
        this.frequencyMap = new HashMap<>();
        this.frequencyListHeads = new HashMap<>();
        this.frequencyListTails = new HashMap<>();
        this.nodeMap = new HashMap<>();
        this.minFrequency = 0;
    }

    @Override
    public void recordAccess(K key) {
        if (!frequencyMap.containsKey(key)) {
            return;
        }

        int oldFreq = frequencyMap.get(key);
        int newFreq = oldFreq + 1;
        frequencyMap.put(key, newFreq);

        // Remove from old frequency list
        Node<K> node = nodeMap.get(key);
        removeFromFrequencyList(node, oldFreq);

        // Add to new frequency list
        addToFrequencyList(node, newFreq);

        // Update min frequency if needed
        if (oldFreq == minFrequency && isFrequencyListEmpty(oldFreq)) {
            minFrequency = newFreq;
        }
    }

    @Override
    public void recordInsertion(K key) {
        frequencyMap.put(key, 1);
        Node<K> node = new Node<>(key);
        nodeMap.put(key, node);
        addToFrequencyList(node, 1);
        minFrequency = 1;
    }

    @Override
    public K getEvictionCandidate() {
        if (frequencyMap.isEmpty()) {
            return null;
        }

        Node<K> tail = frequencyListTails.get(minFrequency);
        if (tail == null || tail.prev == frequencyListHeads.get(minFrequency)) {
            return null;
        }
        return tail.prev.val;
    }

    @Override
    public void remove(K key) {
        if (!frequencyMap.containsKey(key)) {
            return;
        }

        int freq = frequencyMap.remove(key);
        Node<K> node = nodeMap.remove(key);
        removeFromFrequencyList(node, freq);

        if (freq == minFrequency && isFrequencyListEmpty(freq)) {
            minFrequency++;
        }
    }

    @Override
    public void clear() {
        frequencyMap.clear();
        frequencyListHeads.clear();
        frequencyListTails.clear();
        nodeMap.clear();
        minFrequency = 0;
    }

    private void addToFrequencyList(Node<K> node, int freq) {
        if (!frequencyListHeads.containsKey(freq)) {
            Node<K> head = new Node<>(null);
            Node<K> tail = new Node<>(null);
            head.next = tail;
            tail.prev = head;
            frequencyListHeads.put(freq, head);
            frequencyListTails.put(freq, tail);
        }

        Node<K> head = frequencyListHeads.get(freq);
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void removeFromFrequencyList(Node<K> node, int freq) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private boolean isFrequencyListEmpty(int freq) {
        Node<K> head = frequencyListHeads.get(freq);
        Node<K> tail = frequencyListTails.get(freq);
        return head == null || head.next == tail;
    }
}
