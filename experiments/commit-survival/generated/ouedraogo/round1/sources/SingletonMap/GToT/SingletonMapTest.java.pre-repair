package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class SingletonMapTest {

    /*--------------------------------------------------------------------
     *  Basic construction and size / emptiness checks
     *--------------------------------------------------------------------*/

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals("size should be 0", 0, map.size());
        assertTrue("map should be empty", map.isEmpty());
        assertTrue("keySet should be empty", map.keySet().isEmpty());
        assertTrue("values should be empty", map.values().isEmpty());
        assertTrue("entrySet should be empty", map.entrySet().isEmpty());
    }

    @Test
    public void testConstructorWithNonNullKeyValue() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertNull(map.get("two")); // missing key
        assertThat(map.keySet(), contains("one"));
        assertThat(map.values(), contains(1));
        Map.Entry<String, Integer> entry = map.entrySet().iterator().next();
        assertEquals("one", entry.getKey());
        assertEquals(Integer.valueOf(1), entry.getValue());
    }

    @Test
    public void testConstructorWithNullKeyOrValueTreatsAsEmpty() {
        SingletonMap<String, Integer> map1 = new SingletonMap<>(null, 10);
        SingletonMap<String, Integer> map2 = new SingletonMap<>("key", null);
        SingletonMap<String, Integer> map3 = new SingletonMap<>(null, null);

        // All three should behave as empty maps
        for (SingletonMap<String, Integer> m : Arrays.asList(map1, map2, map3)) {
            assertEquals(0, m.size());
            assertTrue(m.isEmpty());
            assertFalse(m.containsKey("any"));
            assertFalse(m.containsValue(10));
            assertNull(m.get("any"));
            assertTrue(m.keySet().isEmpty());
            assertTrue(m.values().isEmpty());
            assertTrue(m.entrySet().isEmpty());
        }
    }

    /*--------------------------------------------------------------------
     *  put() behavior
     *--------------------------------------------------------------------*/

    @Test
    public void testPutOnEmptyMapAddsEntry() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertNull(map.put("k", "v"));
        assertEquals(1, map.size());
        assertEquals("v", map.get("k"));
    }

    @Test
    public void testPutReplacesExistingValueAndReturnsOld() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v1");
        String old = map.put("k", "v2");
        assertEquals("v1", old);
        assertEquals("v2", map.get("k"));
    }

    @Test
    public void testPutWithDifferentKeyThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k1", "v1");
        try {
            map.put("k2", "v2");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ex) {
            assertEquals("Cannot add more than one item to a SingletonMap", ex.getMessage());
        }
    }

    /*--------------------------------------------------------------------
     *  Unsupported mutating operations
     *--------------------------------------------------------------------*/

    @Test
    public void testRemoveAlwaysThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        try {
            map.remove("k");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ex) {
            assertEquals("Cannot remove item from SingletonMap", ex.getMessage());
        }
    }

    @Test
    public void testPutAllAlwaysThrows() {
        SingletonMap<String, String> map = new SingletonMap<>();
        try {
            map.putAll(Collections.singletonMap("a", "b"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ex) {
            assertEquals("Cannot add items to SingletonMap", ex.getMessage());
        }
    }

    @Test
    public void testClearAlwaysThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        try {
            map.clear();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ex) {
            assertEquals("Cannot clear SingletonMap", ex.getMessage());
        }
    }

    /*--------------------------------------------------------------------
     *  keySet, values, entrySet collections
     *--------------------------------------------------------------------*/

    @Test
    public void testKeySetOnEmptyAndNonEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.keySet().isEmpty());

        SingletonMap<String, Integer> nonEmpty = new SingletonMap<>("key", 5);
        assertThat(nonEmpty.keySet(), contains("key"));
        // ensure immutability of returned set (it should be unmodifiable)
        try {
            nonEmpty.keySet().add("another");
            fail("keySet should be immutable");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testValuesOnEmptyAndNonEmpty() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.values().isEmpty());

        SingletonMap<String, Integer> nonEmpty = new SingletonMap<>("k", 7);
        assertThat(nonEmpty.values(), contains(7));
        try {
            nonEmpty.values().add(9);
            fail("values collection should be immutable");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testEntrySetSetValueUpdatesMap() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v1");
        Map.Entry<String, String> entry = map.entrySet().iterator().next();

        // setValue should change the map's stored value and return old value
        String old = entry.setValue("v2");
        assertEquals("v1", old);
        assertEquals("v2", map.get("k"));
    }

    @Test
    public void testEntrySetImmutabilityOfAddRemove() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("x", "y"));
            fail("entrySet should be immutable");
        } catch (UnsupportedOperationException ignored) { }

        try {
            entrySet.remove(entrySet.iterator().next());
            fail("entrySet should be immutable");
        } catch (UnsupportedOperationException ignored) { }
    }

    /*--------------------------------------------------------------------
     *  equals() contract
     *--------------------------------------------------------------------*/

    @Test
    public void testEqualsSameInstance() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertTrue(map.equals(map));
    }

    @Test
    public void testEqualsDifferentMapSameEntry() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map)); // HashMap's equals handles this
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, Integer> empty1 = new SingletonMap<>();
        SingletonMap<String, Integer> empty2 = new SingletonMap<>();
        assertTrue(empty1.equals(empty2));
        assertTrue(empty1.equals(Collections.emptyMap()));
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
    public void testEqualsWithNonMapObject() {
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertFalse(map.equals("not a map"));
    }

    /*--------------------------------------------------------------------
     *  hashCode() contract
     *--------------------------------------------------------------------*/

    @Test
    public void testHashCodeEmptyMapIsZero() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void testHashCodeMatchesSpecification() {
        String key = "k";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        String key = "key";
        SingletonMap<String, String> map = new SingletonMap<>(key, null);
        int expected = key.hashCode() ^ 0; // value null contributes 0
        assertEquals(expected, map.hashCode());
    }

    /*--------------------------------------------------------------------
     *  containsKey / containsValue edge cases
     *--------------------------------------------------------------------*/

    @Test
    public void testContainsKeyWhenKeyIsNullIsAlwaysFalse() {
        // Because a null key is treated as UNINITIALIZED, it never exists in the map
        SingletonMap<String, Integer> map = new SingletonMap<>(null, 5);
        assertFalse(map.containsKey(null));
        assertFalse(map.containsKey("any"));
    }

    @Test
    public void testContainsValueWhenValueIsNullIsAlwaysFalse() {
        SingletonMap<String, String> map = new SingletonMap<>("k", null);
        assertFalse(map.containsValue(null));
        assertFalse(map.containsValue("any"));
    }

    @Test
    public void testGetReturnsNullWhenKeyNotPresent() {
        SingletonMap<String, String> map = new SingletonMap<>("present", "value");
        assertNull(map.get("absent"));
    }
}
