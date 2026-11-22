package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonMapTest {

    /* ---------- Constructor and basic state ---------- */

    @Test
    public void testEmptySingletonMapCreatedViaNoArgConstructor() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals("Size should be 0 for uninitialized map", 0, map.size());
        assertTrue("Map should be empty", map.isEmpty());
        assertFalse("containsKey should be false", map.containsKey("anything"));
        assertFalse("containsValue should be false", map.containsValue(123));
        assertNull("get should return null", map.get("anything"));
        assertTrue("keySet should be empty", map.keySet().isEmpty());
        assertTrue("values should be empty", map.values().isEmpty());
        assertTrue("entrySet should be empty", map.entrySet().isEmpty());
        assertEquals("hashCode for empty map should be 0", 0, map.hashCode());
    }

    @Test
    public void testSingletonMapWithNonNullKeyAndValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsValue(42));
        assertEquals(Integer.valueOf(42), map.get("key"));
        assertEquals(Collections.singleton("key"), map.keySet());
        assertEquals(Collections.singletonList(42), map.values());

        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String, Integer> entry = entries.iterator().next();
        assertEquals("key", entry.getKey());
        assertEquals(Integer.valueOf(42), entry.getValue());
    }

    @Test
    public void testSingletonMapWithNullKeyAndValueTreatedAsUninitialized() {
        SingletonMap<String, Integer> map = new SingletonMap<>(null, null);
        // Both become UNINITIALIZED, so map behaves as empty
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertNull(map.get(null));
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
        assertEquals(0, map.hashCode());
    }

    /* ---------- put behavior ---------- */

    @Test
    public void testPutIntoEmptyMapAddsEntry() {
        SingletonMap<String, String> map = new SingletonMap<>();
        String old = map.put("a", "alpha");
        assertNull(old);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("a"));
        assertEquals("alpha", map.get("a"));
    }

    @Test
    public void testPutReplacesExistingValueAndReturnsOld() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        String old = map.put("a", "beta");
        assertEquals("alpha", old);
        assertEquals("beta", map.get("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutWithDifferentKeyThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("first", 1);
        map.put("second", 2); // should throw
    }

    /* ---------- unsupported mutating operations ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 10);
        map.remove("k");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 10);
        Map<String, Integer> other = new HashMap<>();
        other.put("x", 5);
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 10);
        map.clear();
    }

    /* ---------- entrySet setValue ---------- */

    @Test
    public void testEntrySetSetValueUpdatesMap() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v1");
        Map.Entry<String, String> entry = map.entrySet().iterator().next();

        String old = entry.setValue("v2");
        assertEquals("v1", old);
        assertEquals("v2", map.get("k"));
        assertEquals("v2", entry.getValue());
    }

    /* ---------- equals contract ---------- */

    @Test
    public void testEqualsSameInstance() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "b");
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsWithOtherMapHavingSameEntry() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "b");
        Map<String, String> other = new HashMap<>();
        other.put("a", "b");
        assertTrue(map.equals(other));
        assertTrue(other.equals(map)); // HashMap's equals should also succeed
    }

    @Test
    public void testEqualsWithEmptyMaps() {
        SingletonMap<String, String> empty1 = new SingletonMap<>();
        SingletonMap<String, String> empty2 = new SingletonMap<>(null, null);
        assertTrue(empty1.equals(empty2));
        assertTrue(empty2.equals(empty1));
    }

    @Test
    public void testEqualsFailsWhenDifferentKey() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "b");
        Map<String, String> other = new HashMap<>();
        other.put("c", "b");
        assertFalse(map.equals(other));
    }

    @Test
    public void testEqualsFailsWhenDifferentValue() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "b");
        Map<String, String> other = new HashMap<>();
        other.put("a", "c");
        assertFalse(map.equals(other));
    }

    @Test
    public void testEqualsFailsWhenOtherIsNotMap() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "b");
        assertFalse(map.equals("not a map"));
    }

    /* ---------- hashCode consistency ---------- */

    @Test
    public void testHashCodeMatchesContractWhenNotEmpty() {
        String key = "key";
        String value = "value";
        SingletonMap<String, String> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeZeroWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertEquals(0, map.hashCode());
    }

    @Test
    public void testHashCodeWhenValueIsNull() {
        SingletonMap<String, String> map = new SingletonMap<>("k", null);
        int expected = "k".hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }

    /* ---------- keySet, values immutability ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testKeySetIsUnmodifiable() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Set<String> ks = map.keySet();
        ks.add("new"); // should throw UnsupportedOperationException from Collections.singleton()
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testValuesIsUnmodifiable() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Collection<Integer> vals = map.values();
        vals.add(2); // should throw UnsupportedOperationException from Collections.singletonList()
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testEntrySetIsUnmodifiableAdd() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        entries.add(new AbstractMap.SimpleEntry<>("x", 2)); // throws
    }
}
