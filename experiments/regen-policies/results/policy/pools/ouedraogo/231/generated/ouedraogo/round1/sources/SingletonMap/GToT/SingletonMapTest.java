package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

/**
 * Comprehensive JUnit‑4 test suite for {@link SingletonMap}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic contract of all public methods.</li>
 *   <li>Edge cases such as {@code null} keys/values and the internal UNINITIALIZED state.</li>
 *   <li>Exception scenarios defined by the implementation.</li>
 *   <li>Equality and hash‑code consistency.</li>
 * </ul>
 */
public class SingletonMapTest {

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /** Create a map that is empty (i.e. the internal UNINITIALIZED state). */
    private <K, V> SingletonMap<K, V> emptySingleton() {
        return new SingletonMap<>();
    }

    /** Create a map with a single entry, allowing {@code null} for key/value. */
    private <K, V> SingletonMap<K, V> singleton(K key, V value) {
        return new SingletonMap<>(key, value);
    }

    /* --------------------------------------------------------------------- */
    /*  size() / isEmpty()                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmptyOnEmptyMap() {
        SingletonMap<String, Integer> map = emptySingleton();
        assertThat(map.size(), is(0));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testSizeAndIsEmptyOnPopulatedMap() {
        SingletonMap<String, Integer> map = singleton("one", 1);
        assertThat(map.size(), is(1));
        assertFalse(map.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  containsKey() / containsValue()                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContainsKeyWhenEmpty() {
        SingletonMap<String, Integer> map = emptySingleton();
        assertFalse(map.containsKey("any"));
    }

    @Test
    public void testContainsKeyWhenPresent() {
        SingletonMap<String, Integer> map = singleton("key", 10);
        assertTrue(map.containsKey("key"));
        assertFalse(map.containsKey("other"));
    }

    @Test
    public void testContainsKeyWithNullKey() {
        SingletonMap<String, Integer> map = singleton(null, 5);
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("something"));
    }

    @Test
    public void testContainsValueWhenEmpty() {
        SingletonMap<String, Integer> map = emptySingleton();
        assertFalse(map.containsValue(100));
    }

    @Test
    public void testContainsValueWhenPresent() {
        SingletonMap<String, Integer> map = singleton("k", 100);
        assertTrue(map.containsValue(100));
        assertFalse(map.containsValue(200));
    }

    @Test
    public void testContainsValueWithNullValue() {
        SingletonMap<String, Integer> map = singleton("k", null);
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue(0));
    }

    /* --------------------------------------------------------------------- */
    /*  get()                                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetReturnsValueWhenKeyMatches() {
        SingletonMap<String, String> map = singleton("a", "alpha");
        assertEquals("alpha", map.get("a"));
    }

    @Test
    public void testGetReturnsNullWhenKeyDoesNotMatch() {
        SingletonMap<String, String> map = singleton("a", "alpha");
        assertNull(map.get("b"));
    }

    @Test
    public void testGetOnEmptyMapReturnsNull() {
        SingletonMap<String, String> map = emptySingleton();
        assertNull(map.get("anything"));
    }

    @Test
    public void testGetWithNullKey() {
        SingletonMap<String, String> map = singleton(null, "nullKey");
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("notNull"));
    }

    /* --------------------------------------------------------------------- */
    /*  put()                                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPutOnEmptyMapAddsEntryAndReturnsNull() {
        SingletonMap<String, Integer> map = emptySingleton();
        Integer previous = map.put("x", 42);
        assertNull(previous);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(42), map.get("x"));
    }

    @Test
    public void testPutReplacingExistingKeyReturnsOldValue() {
        SingletonMap<String, Integer> map = singleton("x", 1);
        Integer old = map.put("x", 99);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(99), map.get("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutWithDifferentKeyThrowsException() {
        SingletonMap<String, Integer> map = singleton("a", 10);
        map.put("b", 20); // should fail
    }

    @Test
    public void testPutWithNullKeyAndValue() {
        SingletonMap<String, String> map = emptySingleton();
        map.put(null, null);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertEquals(null, map.get(null));
    }

    /* --------------------------------------------------------------------- */
    /*  remove() / putAll() / clear() – unsupported operations                */
    /* --------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        SingletonMap<String, Integer> map = singleton("k", 1);
        map.remove("k");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllAlwaysThrows() {
        SingletonMap<String, Integer> map = emptySingleton();
        Map<String, Integer> other = Collections.singletonMap("x", 5);
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearAlwaysThrows() {
        SingletonMap<String, Integer> map = singleton("k", 1);
        map.clear();
    }

    /* --------------------------------------------------------------------- */
    /*  keySet(), values(), entrySet()                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testKeySetOnEmptyMap() {
        SingletonMap<String, Integer> map = emptySingleton();
        Set<String> keys = map.keySet();
        assertTrue(keys.isEmpty());
    }

    @Test
    public void testKeySetOnPopulatedMap() {
        SingletonMap<String, Integer> map = singleton("k", 9);
        Set<String> keys = map.keySet();
        assertThat(keys, contains("k"));
        assertEquals(1, keys.size());
    }

    @Test
    public void testValuesOnEmptyMap() {
        SingletonMap<String, Integer> map = emptySingleton();
        Collection<Integer> vals = map.values();
        assertTrue(vals.isEmpty());
    }

    @Test
    public void testValuesOnPopulatedMap() {
        SingletonMap<String, Integer> map = singleton("k", 9);
        Collection<Integer> vals = map.values();
        assertThat(vals, contains(9));
        assertEquals(1, vals.size());
    }

    @Test
    public void testEntrySetOnEmptyMap() {
        SingletonMap<String, Integer> map = emptySingleton();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertTrue(entries.isEmpty());
    }

    @Test
    public void testEntrySetOnPopulatedMapAndSetValue() {
        SingletonMap<String, Integer> map = singleton("k", 1);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(1, entries.size());

        Map.Entry<String, Integer> entry = entries.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals(Integer.valueOf(1), entry.getValue());

        // modify via setValue and verify map reflects change
        Integer old = entry.setValue(42);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(42), map.get("k"));
    }

    /* --------------------------------------------------------------------- */
    /*  equals()                                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        SingletonMap<String, Integer> map = singleton("a", 1);
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsWithNonMapObject() {
        SingletonMap<String, Integer> map = singleton("a", 1);
        assertFalse(map.equals("not a map"));
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, Integer> map1 = emptySingleton();
        SingletonMap<String, Integer> map2 = emptySingleton();
        assertTrue(map1.equals(map2));
    }

    @Test
    public void testEqualsEmptyAndNonEmpty() {
        SingletonMap<String, Integer> empty = emptySingleton();
        SingletonMap<String, Integer> populated = singleton("a", 1);
        assertFalse(empty.equals(populated));
        assertFalse(populated.equals(empty));
    }

    @Test
    public void testEqualsWithSameEntry() {
        SingletonMap<String, Integer> map = singleton("a", 1);
        Map<String, Integer> other = Collections.singletonMap("a", 1);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map)); // HashMap's equals should also succeed
    }

    @Test
    public void testEqualsWithDifferentKey() {
        SingletonMap<String, Integer> map = singleton("a", 1);
        Map<String, Integer> other = Collections.singletonMap("b", 1);
        assertFalse(map.equals(other));
    }

    @Test
    public void testEqualsWithDifferentValue() {
        SingletonMap<String, Integer> map = singleton("a", 1);
        Map<String, Integer> other = Collections.singletonMap("a", 2);
        assertFalse(map.equals(other));
    }

    @Test
    public void testEqualsWhenValueIsNull() {
        SingletonMap<String, String> map = singleton("k", null);
        Map<String, String> other = Collections.singletonMap("k", null);
        assertTrue(map.equals(other));
    }

    /* --------------------------------------------------------------------- */
    /*  hashCode()                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCodeEmptyMapIsZero() {
        SingletonMap<String, Integer> map = emptySingleton();
        assertEquals(0, map.hashCode());
    }

    @Test
    public void testHashCodeMatchesMapEntryHash() {
        String key = "key";
        Integer value = 123;
        SingletonMap<String, Integer> map = singleton(key, value);
        // Expected: key.hashCode() ^ value.hashCode()
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeWhenValueIsNull() {
        String key = "k";
        SingletonMap<String, String> map = singleton(key, null);
        int expected = key.hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeConsistencyAfterPut() {
        SingletonMap<String, Integer> map = emptySingleton();
        map.put("x", 10);
        int first = map.hashCode();
        map.put("x", 20);
        int second = map.hashCode();
        assertNotEquals(first, second);
    }
}
