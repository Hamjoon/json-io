package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonMapTest {

    /* ---------- size() & isEmpty() ---------- */
    @Test
    public void testSizeAndIsEmptyWhenEmpty() {
        SingletonMap<String, String> empty = new SingletonMap<>();
        assertEquals(0, empty.size());
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testSizeAndIsEmptyWhenPopulated() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
    }

    /* ---------- containsKey() ---------- */
    @Test
    public void testContainsKeyPresent() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertTrue(map.containsKey("k"));
    }

    @Test
    public void testContainsKeyAbsent() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertFalse(map.containsKey("other"));
    }

    @Test
    public void testContainsKeyWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertFalse(map.containsKey("any"));
    }

    /* ---------- containsValue() ---------- */
    @Test
    public void testContainsValuePresent() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertTrue(map.containsValue("v"));
    }

    @Test
    public void testContainsValueAbsent() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertFalse(map.containsValue("other"));
    }

    @Test
    public void testContainsValueWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertFalse(map.containsValue("any"));
    }

    /* ---------- get() ---------- */
    @Test
    public void testGetExistingKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 10);
        assertEquals(Integer.valueOf(10), map.get("a"));
    }

    @Test
    public void testGetNonExistingKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 10);
        assertNull(map.get("b"));
    }

    @Test
    public void testGetWhenValueIsNull() {
        // key is non‑null, value is null → value stored as UNINITIALIZED sentinel
        SingletonMap<String, String> map = new SingletonMap<>("k", null);
        // containsKey is true, get returns the sentinel object, which is not null
        Object result = map.get("k");
        assertNotNull(result);
        assertTrue(result != null && result.getClass() == Object.class);
        // but containsValue must be false because value is UNINITIALIZED
        assertFalse(map.containsValue(null));
    }

    /* ---------- put() ---------- */
    @Test
    public void testPutIntoEmptyMap() {
        SingletonMap<String, String> map = new SingletonMap<>();
        String old = map.put("newKey", "newVal");
        assertNull(old);
        assertEquals(1, map.size());
        assertEquals("newVal", map.get("newKey"));
    }

    @Test
    public void testPutReplaceExistingKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Integer old = map.put("k", 2);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(2), map.get("k"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k1", "v1");
        map.put("k2", "v2"); // should throw
    }

    /* ---------- remove() ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        map.remove("k");
    }

    /* ---------- putAll() ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Map<String, String> other = new HashMap<>();
        other.put("a", "b");
        map.putAll(other);
    }

    /* ---------- clear() ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        map.clear();
    }

    /* ---------- keySet() ---------- */
    @Test
    public void testKeySetWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        Set<String> ks = map.keySet();
        assertTrue(ks.isEmpty());
    }

    @Test
    public void testKeySetWhenPopulated() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        Set<String> ks = map.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("one"));
    }

    /* ---------- values() ---------- */
    @Test
    public void testValuesWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        Collection<String> vals = map.values();
        assertTrue(vals.isEmpty());
    }

    @Test
    public void testValuesWhenPopulated() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 99);
        Collection<Integer> vals = map.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(99));
    }

    /* ---------- entrySet() and setValue() ---------- */
    @Test
    public void testEntrySetWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertTrue(entries.isEmpty());
    }

    @Test
    public void testEntrySetWhenPopulated() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals("v", entry.getValue());

        // test setValue updates the underlying map
        String old = entry.setValue("newV");
        assertEquals("v", old);
        assertEquals("newV", map.get("k"));
        // entry.getValue() must reflect the new value
        assertEquals("newV", entry.getValue());
    }

    /* ---------- equals() ---------- */
    @Test
    public void testEqualsSameInstance() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsDifferentMapSameEntry() {
        SingletonMap<String, Integer> map1 = new SingletonMap<>("a", 1);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("a", 1);
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, String> map1 = new SingletonMap<>();
        SingletonMap<String, String> map2 = new SingletonMap<>();
        assertTrue(map1.equals(map2));
    }

    @Test
    public void testEqualsDifferentSize() {
        SingletonMap<String, String> map1 = new SingletonMap<>();
        Map<String, String> map2 = new HashMap<>();
        map2.put("x", "y");
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testEqualsDifferentKeyOrValue() {
        SingletonMap<String, String> map1 = new SingletonMap<>("k1", "v1");
        Map<String, String> map2 = new HashMap<>();
        map2.put("k2", "v1"); // different key
        assertFalse(map1.equals(map2));

        map2.clear();
        map2.put("k1", "v2"); // same key, different value
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testEqualsAgainstNonMap() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertFalse(map.equals("not a map"));
    }

    /* ---------- hashCode() ---------- */
    @Test
    public void testHashCodeWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertEquals(0, map.hashCode());
    }

    @Test
    public void testHashCodeWhenPopulated() {
        String key = "key";
        String value = "value";
        SingletonMap<String, String> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        // value null becomes UNINITIALIZED sentinel, which contributes 0 to hash
        SingletonMap<String, String> map = new SingletonMap<>("k", null);
        int expected = "k".hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }
}
