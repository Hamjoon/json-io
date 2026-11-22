package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

/**
 * Comprehensive JUnit‑4 test suite for {@link SingletonMap}.
 * Covers all public methods, edge‑cases (null handling), mutation
 * behaviour, and contract methods {@code equals} and {@code hashCode}.
 */
public class SingletonMapTest {

    /* ---------- Construction & basic size checks ---------- */

    @Test
    public void testEmptyMapCreatedWithDefaultConstructor() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals("Size of freshly created map should be 0", 0, map.size());
        assertTrue("Map should be empty", map.isEmpty());
        assertTrue("keySet should be empty", map.keySet().isEmpty());
        assertTrue("values should be empty", map.values().isEmpty());
        assertTrue("entrySet should be empty", map.entrySet().isEmpty());
    }

    @Test
    public void testSingletonMapWithNonNullKeyAndValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));
        assertEquals(Integer.valueOf(1), map.get("one"));
    }

    @Test
    public void testSingletonMapWithNullKeyAndValueIsEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>(null, null);
        // nulls are converted to the UNINITIALIZED sentinel → map appears empty
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertNull(map.get(null));
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    /* ---------- containsKey / containsValue ---------- */

    @Test
    public void testContainsKeyAndValue() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertTrue(map.containsKey("k"));
        assertFalse(map.containsKey("other"));
        assertTrue(map.containsValue("v"));
        assertFalse(map.containsValue("other"));
    }

    /* ---------- get ---------- */

    @Test
    public void testGetReturnsNullForMissingKey() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertNull(map.get("missing"));
    }

    /* ---------- put ---------- */

    @Test
    public void testPutIntoEmptyMap() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertNull(map.put("a", "alpha"));
        assertEquals(1, map.size());
        assertEquals("alpha", map.get("a"));
    }

    @Test
    public void testPutUpdatesExistingKey() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        String old = map.put("a", "beta");
        assertEquals("alpha", old);
        assertEquals("beta", map.get("a"));
        assertEquals(1, map.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutWithDifferentKeyThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        map.put("b", 2); // should throw
    }

    @Test
    public void testPutNullKeyAfterEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put(null, 42);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertEquals(Integer.valueOf(42), map.get(null));
    }

    /* ---------- remove, putAll, clear ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        map.remove("k");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Map<String, String> other = Collections.singletonMap("x", "y");
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        map.clear();
    }

    /* ---------- keySet, values, entrySet ---------- */

    @Test
    public void testKeySetContentsAndImmutability() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 10);
        Set<String> ks = map.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("key"));
        // The set returned by Collections.singleton is immutable
        try {
            ks.add("other");
            fail("keySet should be immutable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testValuesContentsAndImmutability() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 99);
        Collection<Integer> vals = map.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(99));
        try {
            vals.add(100);
            fail("values collection should be immutable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testEntrySetAndEntrySetMutation() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(1, entries.size());

        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals("v", entry.getValue());

        // setValue should update the underlying map
        String old = entry.setValue("newV");
        assertEquals("v", old);
        assertEquals("newV", map.get("k"));
        assertEquals("newV", entry.getValue());
    }

    @Test
    public void testEntrySetIsEmptyWhenMapIsEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertTrue(map.entrySet().isEmpty());
    }

    /* ---------- equals ---------- */

    @Test
    public void testEqualsSelf() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsWithAnotherSingletonMapSameEntry() {
        SingletonMap<String, Integer> m1 = new SingletonMap<>("a", 1);
        SingletonMap<String, Integer> m2 = new SingletonMap<>("a", 1);
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));
    }

    @Test
    public void testEqualsWithAnotherSingletonMapDifferentKey() {
        SingletonMap<String, Integer> m1 = new SingletonMap<>("a", 1);
        SingletonMap<String, Integer> m2 = new SingletonMap<>("b", 1);
        assertFalse(m1.equals(m2));
    }

    @Test
    public void testEqualsWithStandardMapSameEntry() {
        SingletonMap<String, Integer> singleton = new SingletonMap<>("x", 42);
        Map<String, Integer> hash = new HashMap<>();
        hash.put("x", 42);
        assertTrue(singleton.equals(hash));
        assertTrue(hash.equals(singleton)); // HashMap's equals works with any Map
    }

    @Test
    public void testEqualsWithStandardMapDifferentSize() {
        SingletonMap<String, Integer> singleton = new SingletonMap<>("x", 1);
        Map<String, Integer> larger = new HashMap<>();
        larger.put("x", 1);
        larger.put("y", 2);
        assertFalse(singleton.equals(larger));
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, Integer> emptySingleton = new SingletonMap<>();
        Map<String, Integer> emptyHash = Collections.emptyMap();
        assertTrue(emptySingleton.equals(emptyHash));
        assertTrue(emptyHash.equals(emptySingleton));
    }

    @Test
    public void testEqualsWithNonMapObject() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        assertFalse(map.equals("not a map"));
    }

    /* ---------- hashCode ---------- */

    @Test
    public void testHashCodeEmptyMapIsZero() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void testHashCodeMatchesContract() {
        String key = "myKey";
        Integer value = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        String key = "k";
        SingletonMap<String, String> map = new SingletonMap<>(key, null);
        // value hash contribution is defined as 0 when value is null
        int expected = key.hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }

    /* ---------- Additional edge cases ---------- */

    @Test
    public void testContainsKeyWhenKeyIsNullButMapIsEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>(null, 5);
        // Null key is treated as a real key because we used the constructor that sets it.
        assertTrue(map.containsKey(null));
        assertEquals(Integer.valueOf(5), map.get(null));
    }

    @Test
    public void testContainsValueWhenValueIsNull() {
        SingletonMap<String, String> map = new SingletonMap<>("k", null);
        assertTrue(map.containsValue(null));
        assertNull(map.get("k"));
    }

    @Test
    public void testPutUpdatesNullValue() {
        SingletonMap<String, String> map = new SingletonMap<>("k", null);
        String old = map.put("k", "new");
        assertNull(old);
        assertEquals("new", map.get("k"));
    }

    @Test
    public void testEntrySetSetValueToNull() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Map.Entry<String, String> entry = map.entrySet().iterator().next();
        entry.setValue(null);
        assertNull(map.get("k"));
        assertNull(entry.getValue());
    }

    @Test
    public void testKeySetAndValuesReflectUpdatesViaEntrySet() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Map.Entry<String, String> entry = map.entrySet().iterator().next();
        entry.setValue("changed");
        assertEquals(Collections.singleton("k"), map.keySet());
        assertEquals(Collections.singletonList("changed"), map.values());
    }
}
