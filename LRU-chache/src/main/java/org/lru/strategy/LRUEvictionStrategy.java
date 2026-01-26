package org.lru.strategy;

import java.util.HashMap;
import java.util.Map;
import org.lru.util.Node;
import org.lru.util.DoublyLinkedList;

/**
 * Strategy Pattern - LRU (Least Recently Used) eviction strategy.
 * Uses a doubly linked list to track access order.
 */
public class LRUEvictionStrategy<K> implements EvictionStrategy<K> {

    private final Node<K> head;
    private final Node<K> tail;
    private final Map<K, Node<K>> nodeMap;

    public LRUEvictionStrategy() {
        this.head = new Node<>(null);
        this.tail = new Node<>(null);
        head.next = tail;
        tail.prev = head;
        this.nodeMap = new HashMap<>();
    }

    @Override
    public void recordAccess(K key) {
        Node<K> node = nodeMap.get(key);
        if (node != null) {
            moveToFront(node);
        }
    }

    @Override
    public void recordInsertion(K key) {
        Node<K> node = new Node<>(key);
        nodeMap.put(key, node);
        addToFront(node);
    }

    @Override
    public K getEvictionCandidate() {
        if (tail.prev == head) {
            return null;
        }
        return tail.prev.val;
    }

    @Override
    public void remove(K key) {
        Node<K> node = nodeMap.remove(key);
        if (node != null) {
            removeNode(node);
        }
    }

    @Override
    public void clear() {
        nodeMap.clear();
        head.next = tail;
        tail.prev = head;
    }

    private void addToFront(Node<K> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void removeNode(Node<K> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void moveToFront(Node<K> node) {
        removeNode(node);
        addToFront(node);
    }
}
