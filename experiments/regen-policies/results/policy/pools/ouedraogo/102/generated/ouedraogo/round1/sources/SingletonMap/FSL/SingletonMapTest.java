package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonMapTest {

    /* ---------- Constructor and basic state ---------- */

    @Test
    public void testEmptyConstructor() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals(0, map.size());
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
        assertEquals(0, map.hashCode());
        assertEquals(Collections.emptyMap(), map);
    }

    @Test
    public void testConstructorWithNullKeyAndValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>(null, null);
        // nulls are treated as UNINITIALIZED, so map behaves as empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertNull(map.get(null));
    }

    @Test
    public void testConstructorWithNonNullKeyAndValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));
        assertEquals(Integer.valueOf(1), map.get("one"));
    }

    /* ---------- put() behavior ---------- */

    @Test
    public void testPutIntoEmptyMap() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertNull(map.put("k", "v"));
        assertEquals(1, map.size());
        assertEquals("v", map.get("k"));
    }

    @Test
    public void testPutReplaceExistingKey() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v1");
        String old = map.put("k", "v2");
        assertEquals("v1", old);
        assertEquals("v2", map.get("k"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k1", "v1");
        map.put("k2", "v2"); // should throw
    }

    @Test
    public void testPutNullValueAfterConstruction() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", null);
        assertTrue(map.containsKey("k"));
        assertTrue(map.containsValue(null));
        assertNull(map.get("k"));
    }

    /* ---------- Unsupported mutating operations ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        map.remove("k");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Map<String, String> other = new HashMap<>();
        other.put("a", "b");
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        map.clear();
    }

    /* ---------- keySet, values, entrySet ---------- */

    @Test
    public void testKeySetWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Set<String> ks = map.keySet();
        assertTrue(ks.isEmpty());
        assertEquals(Collections.emptySet(), ks);
    }

    @Test
    public void testKeySetWhenNotEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 10);
        Set<String> ks = map.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("key"));
        assertEquals(Collections.singleton("key"), ks);
    }

    @Test
    public void testValuesWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Collection<Integer> vals = map.values();
        assertTrue(vals.isEmpty());
        assertEquals(Collections.emptyList(), vals);
    }

    @Test
    public void testValuesWhenNotEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 5);
        Collection<Integer> vals = map.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(5));
        assertEquals(Collections.singletonList(5), new ArrayList<>(vals));
    }

    @Test
    public void testEntrySetWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        assertTrue(es.isEmpty());
        assertEquals(Collections.emptySet(), es);
    }

    @Test
    public void testEntrySetWhenNotEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 99);
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        assertEquals(1, es.size());
        Map.Entry<String, Integer> entry = es.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals(Integer.valueOf(99), entry.getValue());

        // test setValue updates underlying map
        Integer old = entry.setValue(100);
        assertEquals(Integer.valueOf(99), old);
        assertEquals(Integer.valueOf(100), map.get("k"));
        // entry reflects new value as well
        assertEquals(Integer.valueOf(100), entry.getValue());
    }

    /* ---------- containsKey / containsValue ---------- */

    @Test
    public void testContainsKeyAndValue() {
        SingletonMap<String, String> map = new SingletonMap<>("alpha", "beta");
        assertTrue(map.containsKey("alpha"));
        assertFalse(map.containsKey("gamma"));
        assertTrue(map.containsValue("beta"));
        assertFalse(map.containsValue("delta"));
    }

    @Test
    public void testContainsKeyAndValueWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue("any"));
    }

    /* ---------- equals() ---------- */

    @Test
    public void testEqualsSameInstance() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsWithOtherMapSameEntry() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map)); // HashMap's equals should also succeed
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, Integer> empty1 = new SingletonMap<>();
        SingletonMap<String, Integer> empty2 = new SingletonMap<>(null, null);
        assertTrue(empty1.equals(empty2));
        assertTrue(empty2.equals(empty1));
        assertTrue(empty1.equals(Collections.emptyMap()));
    }

    @Test
    public void testEqualsDifferentSize() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);
        assertFalse(map.equals(other));
    }

    @Test
    public void testEqualsDifferentKeyOrValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        Map<String, Integer> otherKey = new HashMap<>();
        otherKey.put("b", 1);
        Map<String, Integer> otherValue = new HashMap<>();
        otherValue.put("a", 2);
        assertFalse(map.equals(otherKey));
        assertFalse(map.equals(otherValue));
    }

    @Test
    public void testEqualsAgainstNonMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertFalse(map.equals("not a map"));
    }

    /* ---------- hashCode() ---------- */

    @Test
    public void testHashCodeEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void testHashCodeNonEmpty() {
        String key = "key";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", null); // now map has a null value
        int expected = "k".hashCode() ^ 0; // value == null contributes 0
        assertEquals(expected, map.hashCode());
    }
}
