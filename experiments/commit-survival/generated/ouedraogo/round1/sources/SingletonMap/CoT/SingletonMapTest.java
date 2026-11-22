package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class SingletonMapTest {

    /* --------------------------------------------------------------------- */
    /*  size() & isEmpty()                                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEmptyMapSizeAndIsEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }

    @Test
    public void testNonEmptyMapSizeAndIsEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  containsKey / containsValue                                          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testContainsKeyAndValue() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertTrue(map.containsKey("k"));
        assertFalse(map.containsKey("other"));
        assertTrue(map.containsValue("v"));
        assertFalse(map.containsValue("other"));
    }

    @Test
    public void testContainsKeyAndValueWhenConstructedWithNulls() {
        SingletonMap<String, String> map = new SingletonMap<>(null, null);
        // Both are treated as UNINITIALIZED → map is empty
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertEquals(0, map.size());
    }

    @Test
    public void testContainsKeyAndValueAfterPuttingNulls() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, "value");
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue("value"));

        map = new SingletonMap<>();
        map.put("key", null);
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsValue(null));
    }

    /* --------------------------------------------------------------------- */
    /*  get()                                                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGet() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 10);
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertNull(map.get("b"));
    }

    @Test
    public void testGetWithEqualButNotSameString() {
        SingletonMap<String, Integer> map = new SingletonMap<>(new String("x"), 5);
        assertEquals(Integer.valueOf(5), map.get(new String("x")));
    }

    /* --------------------------------------------------------------------- */
    /*  put()                                                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPutFirstInsertion() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Integer old = map.put("k", 1);
        assertNull(old);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(1), map.get("k"));
    }

    @Test
    public void testPutReplaceSameKey() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Integer old = map.put("k", 2);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(2), map.get("k"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k1", 1);
        map.put("k2", 2); // should throw
    }

    @Test
    public void testPutNullKeyAndValueOnEmptyMap() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, null);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
    }

    /* --------------------------------------------------------------------- */
    /*  remove(), putAll(), clear() – unsupported operations                  */
    /* --------------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        new SingletonMap<>("x", 1).remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllThrows() {
        new SingletonMap<>("x", 1).putAll(Collections.singletonMap("y", 2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        new SingletonMap<>("x", 1).clear();
    }

    /* --------------------------------------------------------------------- */
    /*  keySet()                                                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testKeySetEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Set<String> ks = map.keySet();
        assertTrue(ks.isEmpty());
    }

    @Test
    public void testKeySetSingleton() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 5);
        Set<String> ks = map.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("key"));
    }

    /* --------------------------------------------------------------------- */
    /*  values()                                                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testValuesEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Collection<Integer> vals = map.values();
        assertTrue(vals.isEmpty());
    }

    @Test
    public void testValuesSingleton() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 99);
        Collection<Integer> vals = map.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(99));
    }

    /* --------------------------------------------------------------------- */
    /*  entrySet() – also tests mutable entry                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEntrySetEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        assertTrue(es.isEmpty());
    }

    @Test
    public void testEntrySetSingletonAndSetValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 1);
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        assertEquals(1, es.size());
        Map.Entry<String, Integer> entry = es.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals(Integer.valueOf(1), entry.getValue());

        // mutate via entry.setValue
        Integer old = entry.setValue(42);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(42), map.get("k"));
        assertEquals(Integer.valueOf(42), entry.getValue());
    }

    /* --------------------------------------------------------------------- */
    /*  equals()                                                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 10);
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsWithSameContentDifferentMapImplementation() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 10);
        Map<String, Integer> other = Collections.singletonMap("a", 10);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map)); // note: other’s equals may not know about SingletonMap, but contract requires map.equals(other) true
    }

    @Test
    public void testEqualsDifferentKeyOrValue() {
        SingletonMap<String, Integer> map1 = new SingletonMap<>("a", 1);
        SingletonMap<String, Integer> map2 = new SingletonMap<>("b", 1);
        SingletonMap<String, Integer> map3 = new SingletonMap<>("a", 2);
        assertFalse(map1.equals(map2));
        assertFalse(map1.equals(map3));
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, Integer> empty1 = new SingletonMap<>();
        SingletonMap<String, Integer> empty2 = new SingletonMap<>();
        assertTrue(empty1.equals(empty2));
        assertTrue(empty1.equals(Collections.emptyMap()));
    }

    @Test
    public void testEqualsWithNonMapObject() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertFalse(map.equals("not a map"));
    }

    /* --------------------------------------------------------------------- */
    /*  hashCode()                                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testHashCodeEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals(0, map.hashCode());
    }

    @Test
    public void testHashCodeWithNonNullValue() {
        String key = "k";
        Integer value = 7;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        String key = "k";
        SingletonMap<String, Integer> map = new SingletonMap<>(key, null);
        int expected = key.hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  Additional edge‑case: default constructor followed by put(null)      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPutNullKeyAfterDefaultConstruction() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, "value");
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertEquals("value", map.get(null));
    }

    @Test
    public void testPutNullValueAfterDefaultConstruction() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("key", null);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsValue(null));
        assertNull(map.get("key"));
    }
}
