package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;

class SingletonMap_entrySet_Test {

    private SingletonMap<String, Integer> emptyMap;

    private SingletonMap<String, Integer> populatedMap;

    @BeforeEach
    void setupBeforeEach() {
        // Map constructed with no arguments – both key and value are UNINITIALIZED
        emptyMap = new SingletonMap<>();
        // Map constructed with a concrete key/value pair
        populatedMap = new SingletonMap<>("one", 1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        emptyMap = null;
        populatedMap = null;
    }

    @Test
    void entrySetReturnsEmptyWhenMapIsUninitialized() {
        Set<Map.Entry<String, Integer>> entrySet = emptyMap.entrySet();
        assertNotNull(entrySet, "entrySet should never be null");
        assertTrue(entrySet.isEmpty(), "entrySet must be empty when the map has no key/value");
    }

    @Test
    void entrySetReturnsSingletonWhenMapIsInitialized() {
        Set<Map.Entry<String, Integer>> entrySet = populatedMap.entrySet();
        assertNotNull(entrySet, "entrySet should never be null");
        assertEquals(1, entrySet.size(), "entrySet must contain exactly one entry");
        Map.Entry<String, Integer> entry = entrySet.iterator().next();
        assertEquals("one", entry.getKey(), "Entry key should match the map's key");
        assertEquals(1, entry.getValue(), "Entry value should match the map's value");
        // Verify that setValue updates the underlying map
        Integer oldValue = entry.setValue(42);
        assertEquals(1, oldValue, "setValue should return the previous value");
        assertEquals(42, populatedMap.get("one"), "Underlying map must reflect the new value");
    }

    @Test
    void entrySetReflectsChangesAfterPut() {
        // Start with an empty map, then put a value
        emptyMap.put("two", 2);
        Set<Map.Entry<String, Integer>> entrySet = emptyMap.entrySet();
        assertEquals(1, entrySet.size(), "After put, entrySet should contain one entry");
        Map.Entry<String, Integer> entry = entrySet.iterator().next();
        assertEquals("two", entry.getKey());
        assertEquals(2, entry.getValue());
        // Change the value via the entry and verify map state
        entry.setValue(99);
        assertEquals(99, emptyMap.get("two"));
    }

    // ----------  Empty map immutability ----------
    @Test
    void emptyEntrySetIsImmutable_AddThrowsUnsupportedOperationException() {
        Set<Map.Entry<String, Integer>> entrySet = emptyMap.entrySet();
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>("x", 10)), "Adding to the empty entrySet must throw UnsupportedOperationException");
    }

    // ----------  Populated map immutability ----------
    @ParameterizedTest
    @ValueSource(strings = { "add", "iteratorRemove" })
    void populatedEntrySetIsImmutable(String operation) {
        Set<Map.Entry<String, Integer>> entrySet = populatedMap.entrySet();
        switch(operation) {
            case "add":
                assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>("foo", 42)), "Adding to a populated entrySet must throw UnsupportedOperationException");
                break;
            case "iteratorRemove":
                Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
                assertTrue(it.hasNext(), "Iterator should have one element");
                // move to the sole element
                it.next();
                assertThrows(UnsupportedOperationException.class, it::remove, "Calling iterator.remove() on the entrySet must throw UnsupportedOperationException");
                break;
        }
    }

    @Test
    void populatedEntrySetContainsTheReturnedEntry() {
        Set<Map.Entry<String, Integer>> entrySet = populatedMap.entrySet();
        // Retrieve the exact entry instance from the set
        Map.Entry<String, Integer> entry = entrySet.iterator().next();
        // contains should be true for the same instance
        assertTrue(entrySet.contains(entry), "Set must contain the entry instance it returns");
        // contains must be false for a different entry with a non‑matching key
        Map.Entry<String, Integer> differentKey = new AbstractMap.SimpleEntry<>("bar", 1);
        assertFalse(entrySet.contains(differentKey), "Set must not contain an entry with a different key");
    }

    @Test
    void entrySetBecomesEmptyAfterClear() {
        // Ensure map is populated first
        assertFalse(populatedMap.isEmpty(), "Pre‑condition: map should be populated");
        // Clear the map and verify entrySet reflects the empty state
        populatedMap.clear();
        Set<Map.Entry<String, Integer>> entrySet = populatedMap.entrySet();
        assertTrue(entrySet.isEmpty(), "After clear(), entrySet must be empty");
        assertEquals(Collections.emptySet(), entrySet, "After clear(), entrySet should be exactly Collections.emptySet()");
    }

    // ----------  Entry mutation via setValue ----------
    @Test
    void setValueReturnsOldValueAndUpdatesMap() {
        Set<Map.Entry<String, Integer>> entrySet = populatedMap.entrySet();
        Map.Entry<String, Integer> entry = entrySet.iterator().next();
        Integer old = entry.setValue(99);
        assertEquals(1, old, "setValue should return the previous value");
        assertEquals(99, populatedMap.get("one"), "Map must reflect the new value after setValue");
        assertEquals(99, entry.getValue(), "Entry.getValue() must return the updated value");
    }

    @Test
    void setValueAllowsNullWithoutException() {
        Set<Map.Entry<String, Integer>> entrySet = populatedMap.entrySet();
        Map.Entry<String, Integer> entry = entrySet.iterator().next();
        // Null is a legal value for this map implementation
        Integer old = entry.setValue(null);
        assertEquals(1, old, "Old value should be returned even when setting null");
        assertNull(populatedMap.get("one"), "Map should now contain null as the value");
        assertNull(entry.getValue(), "Entry.getValue() must reflect the null value");
    }

    // ----------  Empty map iterator next ----------
    @Test
    void iteratorNextOnEmptyEntrySetThrowsNoSuchElementException() {
        Set<Map.Entry<String, Integer>> entrySet = emptyMap.entrySet();
        Iterator<Map.Entry<String, Integer>> iterator = entrySet.iterator();
        assertFalse(iterator.hasNext(), "Iterator over empty set must report hasNext() == false");
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }
}
