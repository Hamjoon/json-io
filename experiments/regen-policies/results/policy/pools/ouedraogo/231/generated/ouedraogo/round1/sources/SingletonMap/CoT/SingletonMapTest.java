package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class SingletonMapTest {

    /* ----------------------------------------------------------------------
     *  List of public methods (including constructors) in SingletonMap
     * ----------------------------------------------------------------------
     *
     *  public SingletonMap(K key, V value)
     *  public SingletonMap()
     *  public int size()
     *  public boolean isEmpty()
     *  public boolean containsKey(Object key)
     *  public boolean containsValue(Object value)
     *  public V get(Object key)
     *  public V put(K key, V value)
     *  public V remove(Object key)               // throws UnsupportedOperationException
     *  public void putAll(Map<? extends K, ? extends V> m) // throws UnsupportedOperationException
     *  public void clear()                       // throws UnsupportedOperationException
     *  public Set<K> keySet()
     *  public Collection<V> values()
     *  public Set<Map.Entry<K,V>> entrySet()
     *  public boolean equals(Object o)
     *  public int hashCode()
     *
     */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEmptyConstruction() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue(1));
        assertNull(map.get("any"));
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    @Test
    public void testConstructionWithNonNullKeyValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertFalse(map.containsKey("two"));
        assertFalse(map.containsValue(2));
        assertNull(map.get("two"));
    }

    @Test
    public void testConstructionWithNullKeyAndValue() {
        // null key/value are stored as UNINITIALIZED sentinel, therefore map appears empty
        SingletonMap<String, Integer> map = new SingletonMap<>(null, null);
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertNull(map.get(null));
    }

    @Test
    public void testPutIntoEmptyMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Integer previous = map.put("alpha", 10);
        assertNull(previous);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsValue(10));
    }

    @Test
    public void testPutReplaceExistingKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 100);
        Integer old = map.put("key", 200);
        assertEquals(Integer.valueOf(100), old);
        assertEquals(Integer.valueOf(200), map.get("key"));
        assertEquals(1, map.size());
    }

    @Test
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("first", 1);
        try {
            map.put("second", 2);
            fail("Expected UnsupportedOperationException when adding a second distinct key");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add more than one item to a SingletonMap", e.getMessage());
        }
    }

    @Test
    public void testPutNullKeyAndValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put(null, null);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));
    }

    @Test
    public void testKeySetNonEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 5);
        Set<String> ks = map.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("k"));
    }

    @Test
    public void testValuesNonEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 5);
        Collection<Integer> vals = map.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(5));
    }

    @Test
    public void testEntrySetNonEmptyAndSetValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 5);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String, Integer> entry = entries.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals(Integer.valueOf(5), entry.getValue());

        // change value through entry.setValue()
        Integer old = entry.setValue(10);
        assertEquals(Integer.valueOf(5), old);
        assertEquals(Integer.valueOf(10), map.get("k"));
        assertEquals(Integer.valueOf(10), entry.getValue());
    }

    @Test
    public void testEqualsAndHashCode() {
        SingletonMap<String, Integer> map1 = new SingletonMap<>("a", 1);
        SingletonMap<String, Integer> map2 = new SingletonMap<>("a", 1);
        SingletonMap<String, Integer> map3 = new SingletonMap<>("b", 2);
        SingletonMap<String, Integer> empty1 = new SingletonMap<>();
        SingletonMap<String, Integer> empty2 = new SingletonMap<>();

        // equality
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertFalse(map1.equals(map3));
        assertTrue(empty1.equals(empty2));
        assertFalse(map1.equals(empty1));

        // hashCode consistency
        assertEquals(map1.hashCode(), map2.hashCode());
        assertEquals(empty1.hashCode(), empty2.hashCode());
    }

    @Test
    public void testEqualsWithStandardMap() {
        SingletonMap<String, Integer> singleton = new SingletonMap<>("x", 42);
        Map<String, Integer> javaMap = new HashMap<>();
        javaMap.put("x", 42);
        assertTrue(singleton.equals(javaMap));
        assertTrue(javaMap.equals(singleton)); // HashMap's equals should also succeed

        javaMap.put("y", 99);
        assertFalse(singleton.equals(javaMap));
    }

    @Test
    public void testHashCodeWithNullValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", null);
        int expected = "key".hashCode() ^ 0; // value hash treated as 0 when null
        assertEquals(expected, map.hashCode());
    }

    /* ----------------------------------------------------------------------
     *  Exception/unsupported operation tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testRemoveThrowsUnsupportedOperationException() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        try {
            map.remove("k");
            fail("Expected UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot remove item from SingletonMap", e.getMessage());
        }
    }

    @Test
    public void testPutAllThrowsUnsupportedOperationException() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 10);
        try {
            map.putAll(other);
            fail("Expected UnsupportedOperationException from putAll()");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add items to SingletonMap", e.getMessage());
        }
    }

    @Test
    public void testClearThrowsUnsupportedOperationException() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        try {
            map.clear();
            fail("Expected UnsupportedOperationException from clear()");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot clear SingletonMap", e.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     *  Additional edge‑case tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testContainsKeyWithNullWhenMapEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testContainsValueWithNullWhenMapEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertFalse(map.containsValue(null));
    }

    @Test
    public void testGetReturnsNullForNonExistingKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("present", 5);
        assertNull(map.get("absent"));
    }

    @Test
    public void testEntrySetSetValueWhenOriginalValueIsNull() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", null);
        Map.Entry<String, Integer> entry = map.entrySet().iterator().next();
        Integer old = entry.setValue(7);
        assertNull(old);
        assertEquals(Integer.valueOf(7), map.get("k"));
    }
}
