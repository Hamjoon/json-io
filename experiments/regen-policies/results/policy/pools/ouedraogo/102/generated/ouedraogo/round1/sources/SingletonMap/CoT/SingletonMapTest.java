package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class SingletonMapTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from SingletonMap
     * ---------------------------------------------------------------------- */
    // Constructors
    // public SingletonMap(K key, V value)
    // public SingletonMap()

    // Map interface methods (public)
    // public int size()
    // public boolean isEmpty()
    // public boolean containsKey(Object key)
    // public boolean containsValue(Object value)
    // public V get(Object key)
    // public V put(K key, V value)
    // public V remove(Object key)
    // public void putAll(Map<? extends K, ? extends V> m)
    // public void clear()
    // public Set<K> keySet()
    // public Collection<V> values()
    // public Set<Map.Entry<K, V>> entrySet()
    // public boolean equals(Object o)
    // public int hashCode()

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEmptyMapCreatedWithNoArgs() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    @Test
    public void testMapCreatedWithNonNullKeyValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertNull(map.get("two"));
    }

    @Test
    public void testMapCreatedWithNullKeyOrValueTreatsAsEmpty() {
        SingletonMap<String, Integer> mapWithNullKey = new SingletonMap<>(null, 10);
        assertEquals(0, mapWithNullKey.size());
        assertTrue(mapWithNullKey.isEmpty());

        SingletonMap<String, Integer> mapWithNullValue = new SingletonMap<>("key", null);
        // value is null but key is non‑null, map is considered populated
        assertEquals(1, mapWithNullValue.size());
        assertTrue(mapWithNullValue.containsKey("key"));
        assertTrue(mapWithNullValue.containsValue(null));
        assertNull(mapWithNullValue.get("key"));
    }

    @Test
    public void testPutWhenMapIsEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Integer previous = map.put("a", 100);
        assertNull(previous);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(100), map.get("a"));
    }

    @Test
    public void testPutUpdatesExistingKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        Integer old = map.put("a", 2);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(2), map.get("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        map.put("b", 2); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        map.remove("a");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("b", 2);
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        map.clear();
    }

    @Test
    public void testKeySet() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.keySet().isEmpty());

        SingletonMap<String, Integer> populated = new SingletonMap<>("k", 5);
        Set<String> ks = populated.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("k"));
    }

    @Test
    public void testValues() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.values().isEmpty());

        SingletonMap<String, Integer> populated = new SingletonMap<>("k", 5);
        Collection<Integer> vals = populated.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(5));
    }

    @Test
    public void testEntrySetAndSetValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 10);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(1, entries.size());

        Map.Entry<String, Integer> entry = entries.iterator().next();
        assertEquals("key", entry.getKey());
        assertEquals(Integer.valueOf(10), entry.getValue());

        // setValue should modify the underlying map
        Integer old = entry.setValue(20);
        assertEquals(Integer.valueOf(10), old);
        assertEquals(Integer.valueOf(20), map.get("key"));
    }

    @Test
    public void testEqualsAndHashCode() {
        SingletonMap<String, Integer> map1 = new SingletonMap<>("x", 9);
        SingletonMap<String, Integer> map2 = new SingletonMap<>("x", 9);
        SingletonMap<String, Integer> map3 = new SingletonMap<>("y", 9);
        Map<String, Integer> javaMap = new HashMap<>();
        javaMap.put("x", 9);

        // Reflexive
        assertTrue(map1.equals(map1));

        // Symmetric & transitive with another SingletonMap having same entry
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));

        // Different key
        assertFalse(map1.equals(map3));

        // Equality with a standard Map having same entry
        assertTrue(map1.equals(javaMap));
        assertTrue(javaMap.equals(map1)); // javaMap's equals will check entry set, works

        // Empty maps
        SingletonMap<String, Integer> empty1 = new SingletonMap<>();
        SingletonMap<String, Integer> empty2 = new SingletonMap<>();
        assertTrue(empty1.equals(empty2));
        assertEquals(0, empty1.hashCode());
        assertEquals(0, empty2.hashCode());

        // hashCode consistency
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testPutNullKeyThenContainsKeyThrowsNPE() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put(null, 1);          // map now holds a null key
        // containsKey internally calls key.equals(..) which NPEs for null key
        map.containsKey("anything");
    }

    @Test(expected = NullPointerException.class)
    public void testGetWithNullKeyWhenStoredKeyIsNull() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put(null, 5);
        // get() delegates to containsKey which will NPE
        map.get(null);
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsWithNullValueInOtherMap() {
        // Our map has a non‑null value, the other map returns null for that key
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("k", null); // null value

        // In equals(), m.get(key).equals(value) will NPE because m.get(key) is null
        map.equals(other);
    }

    @Test
    public void testHashCodeWithNullValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", null);
        // Expected: key.hashCode() ^ 0
        int expected = "k".hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testContainsKeyWhenMapIsEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertFalse(empty.containsKey("any"));
    }

    @Test
    public void testContainsValueWhenMapIsEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertFalse(empty.containsValue(123));
    }

    @Test
    public void testContainsValueWithNull() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", null);
        assertTrue(map.containsValue(null));
    }

    @Test
    public void testEntrySetSetValueToNull() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 5);
        Map.Entry<String, Integer> entry = map.entrySet().iterator().next();
        Integer old = entry.setValue(null);
        assertEquals(Integer.valueOf(5), old);
        assertNull(map.get("k"));
    }

    @Test
    public void testEqualsWithNonMapObject() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertFalse(map.equals("not a map"));
    }

    @Test
    public void testEqualsWithSelfWhenEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.equals(empty));
    }
}
