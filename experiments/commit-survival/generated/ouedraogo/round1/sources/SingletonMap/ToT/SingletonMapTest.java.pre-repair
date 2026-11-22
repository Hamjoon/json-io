package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.Collection;
import static org.junit.Assert.*;

public class SingletonMapTest {

    /* -------------------- size() & isEmpty() -------------------- */

    @Test
    public void testSizeAndIsEmptyWhenUninitialized() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }

    @Test
    public void testSizeAndIsEmptyWhenInitialized() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
    }

    /* -------------------- containsKey() -------------------- */

    @Test
    public void testContainsKeyPositive() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 100);
        assertTrue(map.containsKey("key"));
    }

    @Test
    public void testContainsKeyNegative() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 100);
        assertFalse(map.containsKey("other"));
    }

    @Test
    public void testContainsKeyWhenUninitialized() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertFalse(map.containsKey("any"));
    }

    /* -------------------- containsValue() -------------------- */

    @Test
    public void testContainsValuePositive() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 42);
        assertTrue(map.containsValue(42));
    }

    @Test
    public void testContainsValueNegative() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 42);
        assertFalse(map.containsValue(7));
    }

    @Test
    public void testContainsValueWhenUninitialized() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertFalse(map.containsValue(0));
    }

    /* -------------------- get() -------------------- */

    @Test
    public void testGetExistingKey() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        assertEquals("alpha", map.get("a"));
    }

    @Test
    public void testGetMissingKey() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        assertNull(map.get("b"));
    }

    @Test
    public void testGetWhenUninitialized() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertNull(map.get("anything"));
    }

    /* -------------------- put() -------------------- */

    @Test
    public void testPutIntoEmptyMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Integer old = map.put("x", 10);
        assertNull(old);
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(1, map.size());
    }

    @Test
    public void testPutReplaceExistingValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("x", 10);
        Integer old = map.put("x", 20);
        assertEquals(Integer.valueOf(10), old);
        assertEquals(Integer.valueOf(20), map.get("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("first", 1);
        map.put("second", 2); // should throw
    }

    /* -------------------- remove() -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        map.remove("k");
    }

    /* -------------------- putAll() -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllAlwaysThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Map<String, Integer> other = Collections.singletonMap("new", 2);
        map.putAll(other);
    }

    /* -------------------- clear() -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testClearAlwaysThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        map.clear();
    }

    /* -------------------- keySet() -------------------- */

    @Test
    public void testKeySetWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Set<String> ks = map.keySet();
        assertTrue(ks.isEmpty());
        assertTrue(ks instanceof java.util.Collections.EmptySet);
    }

    @Test
    public void testKeySetWhenPopulated() {
        SingletonMap<String, Integer> map = new SingletonMap<>("only", 99);
        Set<String> ks = map.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("only"));
        // Ensure immutability of the returned set
        try {
            ks.add("another");
            fail("Expected UnsupportedOperationException from keySet().add");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* -------------------- values() -------------------- */

    @Test
    public void testValuesWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Collection<Integer> vals = map.values();
        assertTrue(vals.isEmpty());
        assertTrue(vals instanceof java.util.Collections.EmptyList);
    }

    @Test
    public void testValuesWhenPopulated() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 5);
        Collection<Integer> vals = map.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(5));
        // Ensure immutability
        try {
            vals.add(10);
            fail("Expected UnsupportedOperationException from values().add");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* -------------------- entrySet() -------------------- */

    @Test
    public void testEntrySetWhenEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        assertTrue(es.isEmpty());
        assertTrue(es instanceof java.util.Collections.EmptySet);
    }

    @Test
    public void testEntrySetWhenPopulatedAndSetValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        assertEquals(1, es.size());

        Map.Entry<String, Integer> entry = es.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals(Integer.valueOf(1), entry.getValue());

        // Test setValue updates the underlying map
        Integer old = entry.setValue(42);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(42), map.get("k"));
        assertEquals(Integer.valueOf(42), entry.getValue());
    }

    @Test
    public void testEntrySetImmutabilityOfSetOperations() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        try {
            es.add(null);
            fail("Expected UnsupportedOperationException from entrySet().add");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* -------------------- equals() -------------------- */

    @Test
    public void testEqualsSameInstance() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsAgainstOtherMapSameEntry() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        Map<String, Integer> other = Collections.singletonMap("a", 1);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map)); // symmetry (other uses standard Map.equals)
    }

    @Test
    public void testEqualsAgainstOtherMapDifferentEntry() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        Map<String, Integer> other = Collections.singletonMap("a", 2);
        assertFalse(map.equals(other));
    }

    @Test
    public void testEqualsWhenEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        Map<String, Integer> otherEmpty = Collections.emptyMap();
        assertTrue(empty.equals(otherEmpty));
        assertTrue(otherEmpty.equals(empty));
    }

    @Test
    public void testEqualsWithNonMapObject() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertFalse(map.equals("not a map"));
    }

    /* -------------------- hashCode() -------------------- */

    @Test
    public void testHashCodeWhenEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void testHashCodeMatchesMapContract() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 7);
        // Expected hash per implementation: key.hashCode() ^ value.hashCode()
        int expected = "k".hashCode() ^ Integer.valueOf(7).hashCode();
        assertEquals(expected, map.hashCode());

        // Verify that a standard singleton map has the same hash (per Map contract)
        Map<String, Integer> std = Collections.singletonMap("k", 7);
        assertEquals(std.hashCode(), map.hashCode());
    }

    /* -------------------- Constructor Edge Cases (nulls) -------------------- */

    @Test
    public void testConstructorWithNullKeyAndValue() {
        // Both null become UNINITIALIZED, map should be empty
        SingletonMap<String, Integer> map = new SingletonMap<>(null, null);
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
    }

    @Test
    public void testConstructorWithNullKeyOnly() {
        SingletonMap<String, Integer> map = new SingletonMap<>(null, 5);
        // key is UNINITIALIZED, so map behaves as empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(5));
    }

    @Test
    public void testConstructorWithNullValueOnly() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", null);
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsValue(null));
        assertNull(map.get("key"));
    }
}
