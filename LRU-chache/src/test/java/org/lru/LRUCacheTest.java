package org.lru;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.lru.core.LRUCache;
import org.lru.strategy.LRUEvictionStrategy;
import org.lru.listener.EvictionListener;

import static org.junit.jupiter.api.Assertions.*;

public class LRUCacheTest {
    
    private LRUCache<Integer, String> cache;
    
    @BeforeEach
    void setUp() {
        cache = new LRUCache<>(3);
    }
    
    @Test
    void testPutAndGet() {
        cache.put(1, "one");
        assertEquals("one", cache.get(1));
    }
    
    @Test
    void testGetNonExistentKey() {
        assertNull(cache.get(999));
    }
    
    @Test
    void testCapacityEviction() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals(3, cache.getSize());
        
        cache.put(4, "four");
        
        assertNull(cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals("four", cache.get(4));
        assertEquals(3, cache.getSize());
    }
    
    @Test
    void testUpdateExistingKey() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(1, "updated-one");
        
        assertEquals("updated-one", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals(2, cache.getSize());
    }
    
    @Test
    void testLRUOrdering() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        
        cache.get(1);
        
        cache.put(4, "four");
        
        assertEquals("one", cache.get(1));
        assertNull(cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals("four", cache.get(4));
    }
    
    @Test
    void testRemove() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        
        cache.remove(2);
        
        assertNull(cache.get(2));
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.getSize());
    }
    
    @Test
    void testRemoveNonExistentKey() {
        cache.put(1, "one");
        int initialSize = cache.getSize();
        
        cache.remove(999);
        
        assertEquals(initialSize, cache.getSize());
        assertEquals("one", cache.get(1));
    }
    
    @Test
    void testGetUpdatesRecency() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        
        cache.get(1);
        cache.get(2);
        
        cache.put(4, "four");
        
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
        assertNull(cache.get(3));
        assertEquals("four", cache.get(4));
    }
    
    @Test
    void testCapacityAndSize() {
        assertEquals(3, cache.getCapaCity());
        assertEquals(0, cache.getSize());
        
        cache.put(1, "one");
        assertEquals(1, cache.getSize());
        
        cache.put(2, "two");
        assertEquals(2, cache.getSize());
        
        cache.put(3, "three");
        assertEquals(3, cache.getSize());
        
        cache.put(4, "four");
        assertEquals(3, cache.getSize());
    }
    
    @Test
    void testEmptyCache() {
        assertEquals(0, cache.getSize());
        assertNull(cache.get(1));
    }
    
    @Test
    void testSingleItemCache() {
        LRUCache<Integer, String> singleCache = new LRUCache<>(1);
        
        singleCache.put(1, "one");
        assertEquals("one", singleCache.get(1));
        assertEquals(1, singleCache.getSize());
        
        singleCache.put(2, "two");
        assertNull(singleCache.get(1));
        assertEquals("two", singleCache.get(2));
        assertEquals(1, singleCache.getSize());
    }
    
    @Test
    void testDifferentKeyTypes() {
        LRUCache<String, Integer> stringCache = new LRUCache<>(2);
        
        stringCache.put("a", 1);
        stringCache.put("b", 2);
        
        assertEquals(Integer.valueOf(1), stringCache.get("a"));
        assertEquals(Integer.valueOf(2), stringCache.get("b"));
    }
    
    @Test
    void testNullValues() {
        cache.put(1, null);
        assertNull(cache.get(1));
        assertEquals(1, cache.getSize());
    }
    
    @Test
    void testFrequentAccessPattern() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        
        for (int i = 0; i < 10; i++) {
            cache.get(1);
        }
        
        cache.put(4, "four");
        
        assertEquals("one", cache.get(1));
        assertNull(cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals("four", cache.get(4));
    }
    
    @Test
    void testRemoveAllItems() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        
        cache.remove(1);
        cache.remove(2);
        cache.remove(3);
        
        assertEquals(0, cache.getSize());
        assertNull(cache.get(1));
        assertNull(cache.get(2));
        assertNull(cache.get(3));
    }
}