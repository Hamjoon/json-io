package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class SingletonMapTest {

    /* ---------- Constructors & basic state ---------- */

    @Test
    public void testEmptyMapAfterDefaultConstructor() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
        assertTrue("keySet should be empty", map.keySet().isEmpty());
        assertTrue("values should be empty", map.values().isEmpty());
        assertTrue("entrySet should be empty", map.entrySet().isEmpty());
    }

    @Test
    public void testConstructorWithNonNullKeyAndValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertFalse("Map should not be empty", map.isEmpty());
        assertEquals("Size should be 1", 1, map.size());
        assertTrue("Contains key", map.containsKey("one"));
        assertTrue("Contains value", map.containsValue(1));
        assertEquals("Get returns correct value", Integer.valueOf(1), map.get("one"));
    }

    @Test
    public void testConstructorWithNullKeyAndValue() {
        // null key/value are treated as UNINITIALIZED
        SingletonMap<String, Integer> map = new SingletonMap<>(null, null);
        assertTrue("Map should be empty when key is null", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
        assertFalse("containsKey(null) should be false", map.containsKey(null));
        assertFalse("containsValue(null) should be false", map.containsValue(null));
        assertNull("get(null) should return null", map.get(null));
    }

    /* ---------- size & isEmpty ---------- */

    @Test
    public void testSizeAndIsEmptyTransitions() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("k", "v");
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());
    }

    /* ---------- containsKey / containsValue ---------- */

    @Test
    public void testContainsKeyAndValue() {
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");
        assertTrue(map.containsKey("key"));
        assertFalse(map.containsKey("other"));
        assertTrue(map.containsValue("value"));
        assertFalse(map.containsValue("other"));
    }

    @Test
    public void testContainsKeyAndValueWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertFalse(map.containsKey("anything"));
        assertFalse(map.containsValue("anything"));
    }

    /* ---------- get ---------- */

    @Test
    public void testGet() {
        SingletonMap<Integer, String> map = new SingletonMap<>(42, "answer");
        assertEquals("answer", map.get(42));
        assertNull("get with non‑matching key returns null", map.get(43));
    }

    /* ---------- put ---------- */

    @Test
    public void testPutIntoEmptyMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Integer old = map.put("a", 10);
        assertNull("First put should return null", old);
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(1, map.size());
    }

    @Test
    public void testPutUpdateSameKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        Integer old = map.put("a", 2);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(2), map.get("a"));
    }

    @Test
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        try {
            map.put("b", 2);
            fail("Expected UnsupportedOperationException for different key");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot add more than one item"));
        }
    }

    /* ---------- remove, putAll, clear (unsupported) ---------- */

    @Test
    public void testRemoveUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        try {
            map.remove("k");
            fail("Expected UnsupportedOperationException from remove");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot remove item"));
        }
    }

    @Test
    public void testPutAllUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Map<String, String> other = new HashMap<>();
        other.put("x", "y");
        try {
            map.putAll(other);
            fail("Expected UnsupportedOperationException from putAll");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot add items"));
        }
    }

    @Test
    public void testClearUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        try {
            map.clear();
            fail("Expected UnsupportedOperationException from clear");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot clear"));
        }
    }

    /* ---------- keySet, values ---------- */

    @Test
    public void testKeySetWhenEmptyAndNonEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.keySet().isEmpty());

        SingletonMap<String, Integer> nonEmpty = new SingletonMap<>("k", 1);
        Set<String> ks = nonEmpty.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("k"));
        // The set should be immutable – attempts to modify should throw UnsupportedOperationException
        try {
            ks.remove("k");
            fail("Expected UnsupportedOperationException from keySet.remove");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testValuesWhenEmptyAndNonEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.values().isEmpty());

        SingletonMap<String, Integer> nonEmpty = new SingletonMap<>("k", 5);
        Collection<Integer> vals = nonEmpty.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(5));
        try {
            vals.clear();
            fail("Expected UnsupportedOperationException from values.clear");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------- entrySet and entry mutation ---------- */

    @Test
    public void testEntrySetEmptyAndSingleton() {
        SingletonMap<String, String> empty = new SingletonMap<>();
        assertTrue(empty.entrySet().isEmpty());

        SingletonMap<String, String> map = new SingletonMap<>("key", "val");
        Set<Map.Entry<String, String>> set = map.entrySet();
        assertEquals(1, set.size());
        Map.Entry<String, String> entry = set.iterator().next();
        assertEquals("key", entry.getKey());
        assertEquals("val", entry.getValue());

        // Test setValue updates the map
        String old = entry.setValue("newVal");
        assertEquals("val", old);
        assertEquals("newVal", map.get("key"));
        // The entry object reflects the new value
        assertEquals("newVal", entry.getValue());
    }

    @Test
    public void testEntrySetIsImmutableRegardingAddRemove() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        try {
            set.add(new AbstractMap.SimpleEntry<>("x", 2));
            fail("Expected UnsupportedOperationException from entrySet.add");
        } catch (UnsupportedOperationException ignored) { }
        try {
            set.remove(map.entrySet().iterator().next());
            fail("Expected UnsupportedOperationException from entrySet.remove");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------- equals ---------- */

    @Test
    public void testEqualsSameInstance() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 10);
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsWithOtherMapSameEntry() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 10);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 10);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map)); // HashMap's equals should also succeed
    }

    @Test
    public void testEqualsWithOtherMapDifferentEntry() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 10);
        Map<String, Integer> other = new HashMap<>();
        other.put("b", 20);
        assertFalse(map.equals(other));
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, String> empty1 = new SingletonMap<>();
        SingletonMap<String, String> empty2 = new SingletonMap<>();
        assertTrue(empty1.equals(empty2));
        assertTrue(empty1.equals(Collections.emptyMap()));
    }

    @Test
    public void testEqualsAgainstNonMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertFalse(map.equals("not a map"));
    }

    /* ---------- hashCode ---------- */

    @Test
    public void testHashCodeEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void testHashCodeNonEmpty() {
        String key = "k";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        String key = "k";
        SingletonMap<String, String> map = new SingletonMap<>(key, null);
        int expected = key.hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }

    /* ---------- Additional edge cases ---------- */

    @Test
    public void testPutNullKeyAndValueWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, null);
        // Null key is stored as null (not UNINITIALIZED) because we passed null explicitly
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));
    }

    @Test
    public void testPutNullKeyWhenAlreadyHasNonNullKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        try {
            map.put(null, 2);
            fail("Expected UnsupportedOperationException when adding null key to non‑empty map");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testEqualsWhenValuesAreNull() {
        SingletonMap<String, String> map1 = new SingletonMap<>("k", null);
        Map<String, String> other = new HashMap<>();
        other.put("k", null);
        assertTrue(map1.equals(other));
    }
}
