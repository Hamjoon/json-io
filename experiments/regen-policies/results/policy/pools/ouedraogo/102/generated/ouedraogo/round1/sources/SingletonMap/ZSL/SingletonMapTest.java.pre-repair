package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

/**
 * Comprehensive JUnit‑4 test suite for {@link SingletonMap}.
 */
public class SingletonMapTest {

    /* ---------- Constructor & basic state ---------- */

    @Test
    public void testEmptyConstructorCreatesEmptyMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    @Test
    public void testConstructorWithNonNullKeyAndValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));
        assertEquals(Integer.valueOf(1), map.get("one"));
    }

    @Test
    public void testConstructorWithNullKeyTreatsAsEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>(null, 10);
        // null key is stored as UNINITIALIZED -> map appears empty
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(10));
        assertNull(map.get(null));
    }

    @Test
    public void testConstructorWithNullValueKeepsKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", null);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("k"));
        // value stored as UNINITIALIZED, equals check returns false for null
        assertFalse(map.containsValue(null));
        // get returns the internal UNINITIALIZED sentinel (which is not null)
        assertNotNull(map.get("k"));
    }

    /* ---------- put() behavior ---------- */

    @Test
    public void testPutAddsEntryWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Integer old = map.put("a", 5);
        assertNull(old);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(5), map.get("a"));
    }

    @Test
    public void testPutReplacesExistingValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 1);
        Integer old = map.put("key", 2);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(2), map.get("key"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("first", 10);
        map.put("second", 20); // should throw
    }

    /* ---------- Unsupported operations ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("x", 1);
        map.remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("x", 1);
        Map<String, Integer> other = Collections.singletonMap("y", 2);
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("x", 1);
        map.clear();
    }

    /* ---------- keySet, values, entrySet ---------- */

    @Test
    public void testKeySetWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Set<String> ks = map.keySet();
        assertTrue(ks.isEmpty());
        try {
            ks.add("new");
            fail("keySet should be immutable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testKeySetWhenPopulated() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 100);
        Set<String> ks = map.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("k"));
        try {
            ks.remove("k");
            fail("keySet should be immutable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testValuesWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Collection<Integer> vals = map.values();
        assertTrue(vals.isEmpty());
        try {
            vals.add(5);
            fail("values collection should be immutable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testValuesWhenPopulated() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 42);
        Collection<Integer> vals = map.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(42));
        try {
            vals.clear();
            fail("values collection should be immutable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testEntrySetAndSetValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("eKey", 7);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(1, entries.size());

        Map.Entry<String, Integer> entry = entries.iterator().next();
        assertEquals("eKey", entry.getKey());
        assertEquals(Integer.valueOf(7), entry.getValue());

        // Change the value via the entry
        Integer old = entry.setValue(99);
        assertEquals(Integer.valueOf(7), old);
        assertEquals(Integer.valueOf(99), map.get("eKey"));
    }

    @Test
    public void testEntrySetWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue(map.entrySet().isEmpty());
    }

    /* ---------- containsKey / containsValue ---------- */

    @Test
    public void testContainsKeyAndValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k1", 123);
        assertTrue(map.containsKey("k1"));
        assertFalse(map.containsKey("k2"));
        assertTrue(map.containsValue(123));
        assertFalse(map.containsValue(999));
    }

    /* ---------- equals() contract ---------- */

    @Test
    public void testEqualsSameInstance() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsWithDifferentObjectType() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertFalse(map.equals("not a map"));
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, Integer> map1 = new SingletonMap<>();
        SingletonMap<String, Integer> map2 = new SingletonMap<>();
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
    }

    @Test
    public void testEqualsWithSameEntry() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 10);
        Map<String, Integer> other = Collections.singletonMap("key", 10);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map)); // HashMap's equals works with any Map
    }

    @Test
    public void testEqualsWithDifferentSize() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("k", 1);
        other.put("extra", 2);
        assertFalse(map.equals(other));
    }

    @Test
    public void testEqualsWhenKeyIsUninitialized() {
        // map constructed with null key is empty
        SingletonMap<String, Integer> map = new SingletonMap<>(null, 5);
        Map<String, Integer> other = Collections.emptyMap();
        assertTrue(map.equals(other));
    }

    /* ---------- hashCode() ---------- */

    @Test
    public void testHashCodeEmptyMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals(0, map.hashCode());
    }

    @Test
    public void testHashCodeWithNonNullKeyAndValue() {
        String key = "alpha";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        String key = "beta";
        // value is null => stored as UNINITIALIZED, hash code uses 0 for null value
        SingletonMap<String, Integer> map = new SingletonMap<>(key, null);
        int expected = key.hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }
}
