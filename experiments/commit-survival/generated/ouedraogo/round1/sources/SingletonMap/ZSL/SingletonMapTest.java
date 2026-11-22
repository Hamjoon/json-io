package com.cedarsoftware.io.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class SingletonMapTest {

    /* -------------------------------------------------------------
     * Constructor and basic state tests
     * ------------------------------------------------------------- */

    @Test
    public void testEmptyMapCreatedWithNoArgConstructor() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals("size should be 0", 0, map.size());
        assertTrue("map should be empty", map.isEmpty());
        assertTrue("keySet should be empty", map.keySet().isEmpty());
        assertTrue("values collection should be empty", map.values().isEmpty());
        assertTrue("entrySet should be empty", map.entrySet().isEmpty());
    }

    @Test
    public void testSingletonCreatedWithNonNullKeyAndValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));
        assertEquals(Integer.valueOf(1), map.get("one"));
    }

    @Test
    public void testSingletonCreatedWithNullKeyIsTreatedAsEmpty() {
        SingletonMap<String, Integer> map = new SingletonMap<>(null, 5);
        // Null key is converted to UNINITIALIZED, therefore map behaves as empty
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey(null));
        assertNull(map.get(null));
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    @Test
    public void testSingletonCreatedWithNullValueStoresSentinel() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", null);
        // key is present, size is 1, but value is the internal UNINITIALIZED sentinel
        assertEquals(1, map.size());
        assertTrue(map.containsKey("key"));
        // containsValue should be false because the sentinel is not equal to null
        assertFalse(map.containsValue(null));
        // get returns the sentinel object (which is not null)
        Object internalValue = map.get("key");
        assertNotNull("Internal value should not be null (sentinel)", internalValue);
        assertTrue("Internal value should be the sentinel object",
                internalValue != null && internalValue != null && internalValue.getClass() != Integer.class);
    }

    /* -------------------------------------------------------------
     * put() behavior tests
     * ------------------------------------------------------------- */

    @Test
    public void testPutIntoEmptyMapAddsEntry() {
        SingletonMap<String, String> map = new SingletonMap<>();
        String old = map.put("a", "alpha");
        assertNull("old value should be null when inserting into empty map", old);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("a"));
        assertEquals("alpha", map.get("a"));
    }

    @Test
    public void testPutWithSameKeyReplacesValue() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "first");
        String old = map.put("a", "second");
        assertEquals("first", old);
        assertEquals("second", map.get("a"));
    }

    @Test
    public void testPutWithDifferentKeyThrowsException() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "value");
        try {
            map.put("b", "other");
            fail("Expected UnsupportedOperationException when adding a second distinct key");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add more than one item to a SingletonMap", e.getMessage());
        }
    }

    /* -------------------------------------------------------------
     * Unsupported operations
     * ------------------------------------------------------------- */

    @Test
    public void testRemoveUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        try {
            map.remove("k");
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot remove item from SingletonMap", e.getMessage());
        }
    }

    @Test
    public void testPutAllUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Map<String, String> other = new HashMap<>();
        other.put("x", "y");
        try {
            map.putAll(other);
            fail("putAll() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add items to SingletonMap", e.getMessage());
        }
    }

    @Test
    public void testClearUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        try {
            map.clear();
            fail("clear() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot clear SingletonMap", e.getMessage());
        }
    }

    /* -------------------------------------------------------------
     * Collection view tests (keySet, values, entrySet)
     * ------------------------------------------------------------- */

    @Test
    public void testKeySetContents() {
        SingletonMap<Integer, String> map = new SingletonMap<>(42, "answer");
        Set<Integer> keys = map.keySet();
        assertEquals(1, keys.size());
        assertTrue(keys.contains(42));
        // The set returned by Collections.singleton is immutable – attempting to add should fail
        try {
            keys.add(99);
            fail("Adding to immutable keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testValuesContents() {
        SingletonMap<Integer, String> map = new SingletonMap<>(7, "seven");
        Collection<String> values = map.values();
        assertEquals(1, values.size());
        assertTrue(values.contains("seven"));
        // The collection from Collections.singletonList is immutable
        try {
            values.remove("seven");
            fail("Removing from immutable values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testEntrySetAndSetValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("x", 10);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(1, entries.size());

        Map.Entry<String, Integer> entry = entries.iterator().next();
        assertEquals("x", entry.getKey());
        assertEquals(Integer.valueOf(10), entry.getValue());

        // setValue should update the underlying map and return the old value
        Integer old = entry.setValue(20);
        assertEquals(Integer.valueOf(10), old);
        assertEquals(Integer.valueOf(20), map.get("x"));
        assertEquals(Integer.valueOf(20), entry.getValue());

        // Verify that the entry set is still size 1 and immutable regarding add/remove
        try {
            entries.add(new AbstractMap.SimpleEntry<>("y", 30));
            fail("Adding to immutable entrySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testEmptyEntrySetWhenMapIsEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.entrySet().isEmpty());
    }

    /* -------------------------------------------------------------
     * Equality and hashCode tests
     * ------------------------------------------------------------- */

    @Test
    public void testEqualsSelf() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsAnotherMapWithSameEntry() {
        SingletonMap<String, String> map1 = new SingletonMap<>("k", "v");
        Map<String, String> map2 = new HashMap<>();
        map2.put("k", "v");
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
    }

    @Test
    public void testEqualsDifferentKey() {
        SingletonMap<String, String> map1 = new SingletonMap<>("a", "v");
        Map<String, String> map2 = new HashMap<>();
        map2.put("b", "v");
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testEqualsDifferentValue() {
        SingletonMap<String, String> map1 = new SingletonMap<>("k", "v1");
        Map<String, String> map2 = new HashMap<>();
        map2.put("k", "v2");
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, String> empty1 = new SingletonMap<>();
        SingletonMap<String, String> empty2 = new SingletonMap<>();
        assertTrue(empty1.equals(empty2));
        assertTrue(empty1.equals(Collections.emptyMap()));
    }

    @Test
    public void testEqualsWithNonMapObject() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertFalse(map.equals("not a map"));
    }

    @Test
    public void testHashCodeConsistency() {
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 123);
        int expected = "key".hashCode() ^ Integer.valueOf(123).hashCode();
        assertEquals(expected, map.hashCode());

        // Empty map hashCode should be 0
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void testHashCodeWhenValueIsNull() {
        // value null is stored as sentinel, hash code uses 0 for null value case
        SingletonMap<String, Integer> map = new SingletonMap<>("k", null);
        int expected = "k".hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }
}
