package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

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
        assertEquals(Collections.singleton("one"), map.keySet());
        assertEquals(Collections.singletonList(1), map.values());
    }

    @Test
    public void testConstructorWithNullKeyAndValueResultsInEmptyMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>(null, null);
        // nulls are treated as UNINITIALIZED, therefore map stays empty
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertNull(map.get(null));
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    /* ---------- size / isEmpty ---------- */

    @Test
    public void testSizeAndIsEmptyTransitions() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());

        map.put("k", "v");
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
    }

    /* ---------- containsKey / containsValue ---------- */

    @Test
    public void testContainsKeyAndValue() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertTrue(map.containsKey("k"));
        assertFalse(map.containsKey("x"));
        assertTrue(map.containsValue("v"));
        assertFalse(map.containsValue("y"));
    }

    @Test
    public void testContainsKeyAndValueWhenEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue("any"));
    }

    /* ---------- get ---------- */

    @Test
    public void testGetExistingAndMissingKey() {
        SingletonMap<String, String> map = new SingletonMap<>("alpha", "beta");
        assertEquals("beta", map.get("alpha"));
        assertNull(map.get("gamma"));
    }

    /* ---------- put ---------- */

    @Test
    public void testPutIntoEmptyMap() {
        SingletonMap<String, String> map = new SingletonMap<>();
        String old = map.put("a", "1");
        assertNull(old);
        assertEquals(1, map.size());
        assertEquals("1", map.get("a"));
    }

    @Test
    public void testPutSameKeyUpdatesValue() {
        SingletonMap<String, String> map = new SingletonMap<>("key", "old");
        String returned = map.put("key", "new");
        assertEquals("old", returned);
        assertEquals("new", map.get("key"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("first", "value");
        map.put("second", "another");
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
        Map<String, String> other = new HashMap<>();
        other.put("x", "y");
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        map.clear();
    }

    /* ---------- keySet, values, entrySet ---------- */

    @Test
    public void testKeySetWhenEmptyAndNonEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.keySet().isEmpty());

        SingletonMap<String, Integer> map = new SingletonMap<>("k", 10);
        Set<String> ks = map.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("k"));
        // The set returned by Collections.singleton is immutable
        try {
            ks.clear();
            fail("Expected UnsupportedOperationException when clearing singleton keySet");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testValuesWhenEmptyAndNonEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.values().isEmpty());

        SingletonMap<String, Integer> map = new SingletonMap<>("k", 42);
        Collection<Integer> vals = map.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(42));
        try {
            vals.add(99);
            fail("Expected UnsupportedOperationException when adding to singleton values collection");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testEntrySetAndEntryMutation() {
        SingletonMap<String, String> map = new SingletonMap<>("k1", "v1");
        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(1, entries.size());

        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals("k1", entry.getKey());
        assertEquals("v1", entry.getValue());

        // setValue should update the underlying map and return old value
        String old = entry.setValue("v2");
        assertEquals("v1", old);
        assertEquals("v2", entry.getValue());
        assertEquals("v2", map.get("k1"));
    }

    @Test
    public void testEntrySetIsEmptyWhenMapIsEmpty() {
        SingletonMap<String, String> empty = new SingletonMap<>();
        assertTrue(empty.entrySet().isEmpty());
    }

    /* ---------- equals ---------- */

    @Test
    public void testEqualsReflexiveAndAgainstOtherMapImplementations() {
        SingletonMap<String, Integer> map = new SingletonMap<>("x", 5);
        assertTrue(map.equals(map)); // reflexive

        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("x", 5);
        assertTrue(map.equals(hashMap));
        assertTrue(hashMap.equals(map));

        Map<String, Integer> different = new HashMap<>();
        different.put("y", 5);
        assertFalse(map.equals(different));
    }

    @Test
    public void testEqualsWithEmptyMaps() {
        SingletonMap<String, String> empty1 = new SingletonMap<>();
        SingletonMap<String, String> empty2 = new SingletonMap<>();
        assertTrue(empty1.equals(empty2));

        Map<String, String> emptyStd = Collections.emptyMap();
        assertTrue(empty1.equals(emptyStd));
        assertTrue(emptyStd.equals(empty1));
    }

    @Test
    public void testEqualsWithNullAndNonMap() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "b");
        assertFalse(map.equals(null));
        assertFalse(map.equals("not a map"));
    }

    /* ---------- hashCode ---------- */

    @Test
    public void testHashCodeEmptyMapIsZero() {
        SingletonMap<String, String> empty = new SingletonMap<>();
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void testHashCodeMatchesSpecification() {
        String key = "key";
        String value = "value";
        SingletonMap<String, String> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());

        // value null case
        SingletonMap<String, String> mapWithNull = new SingletonMap<>(key, null);
        int expectedNull = key.hashCode() ^ 0;
        assertEquals(expectedNull, mapWithNull.hashCode());
    }
}
