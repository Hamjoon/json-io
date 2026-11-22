package com.cedarsoftware.io.util;

import java.util.Collection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;

class SingletonMap_values_Test {

    private SingletonMap<String, Integer> uninitializedMap;

    private SingletonMap<String, Integer> nullKeyMap;

    private SingletonMap<String, Integer> nullValueMap;

    private SingletonMap<String, Integer> normalMap;

    /**
     * Sentinel object used to indicate that the map has not been initialized.
     */
    private static final Object UNINITIALIZED = new Object();

//     private K key;

//     private V value;

    @BeforeEach
    void setupBeforeEach() {
        // Map created with the no‑arg constructor – both key and value are UNINITIALIZED
        uninitializedMap = new SingletonMap<>();
        // Map created with a null key – treated as UNINITIALIZED
        nullKeyMap = new SingletonMap<>(null, 42);
        // Map created with a null value – treated as UNINITIALIZED
        nullValueMap = new SingletonMap<>("answer", null);
        // Map created with proper key/value – should expose a singleton collection
        normalMap = new SingletonMap<>("answer", 42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references for GC; not strictly required but keeps the pattern consistent
        uninitializedMap = null;
        nullKeyMap = null;
        nullValueMap = null;
        normalMap = null;
    }

    /**
     * Returns {@code true} if the map is considered uninitialized.
     */
    private boolean isUninitialized() {
        return key == UNINITIALIZED || value == UNINITIALIZED || key == null || value == null;
    }

    @Test
    void values_ReturnsEmptyCollection_WhenMapIsUninitialized() {
        Collection<Integer> values = uninitializedMap.values();
        assertNotNull(values, "values() should never return null");
        assertTrue(values.isEmpty(), "Expected empty collection for an uninitialized map");
        assertEquals(0, values.size(), "Size should be 0");
    }

    @Test
    void values_ReturnsEmptyCollection_WhenKeyIsNull() {
        Collection<Integer> values = nullKeyMap.values();
        assertNotNull(values);
        assertTrue(values.isEmpty(), "Null key should be treated as uninitialized, resulting in empty collection");
    }

    @Test
    void values_ReturnsEmptyCollection_WhenValueIsNull() {
        Collection<Integer> values = nullValueMap.values();
        assertNotNull(values);
        assertTrue(values.isEmpty(), "Null value should be treated as uninitialized, resulting in empty collection");
    }

    @Test
    void values_ReturnsSingletonCollection_WhenMapIsInitialized() {
        Collection<Integer> values = normalMap.values();
        assertNotNull(values);
        assertEquals(1, values.size(), "Expected a singleton collection when map is initialized");
        // The collection returned by Collections.singletonList is a List, safe to cast for element check
        Integer singleValue = ((List<Integer>) values).get(0);
        assertEquals(42, singleValue, "The singleton collection should contain the value supplied to the constructor");
    }

    /**
     * Verify that the empty collection returned for an uninitialized map is immutable.
     * Attempting to add an element must throw {@link UnsupportedOperationException}.
     */
    @Test
    void values_EmptyListIsImmutable_AddThrowsUnsupportedOperationException() {
        Collection<Integer> values = uninitializedMap.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add(99), "Adding to the empty values collection should throw UnsupportedOperationException");
    }

    /**
     * Verify that the empty collection returned for an uninitialized map is immutable.
     * Attempting to remove an element must throw {@link UnsupportedOperationException}.
     */
    @Test
    void values_EmptyListIsImmutable_RemoveThrowsUnsupportedOperationException() {
        Collection<Integer> values = uninitializedMap.values();
        assertThrows(UnsupportedOperationException.class, () -> values.remove(99), "Removing from the empty values collection should throw UnsupportedOperationException");
    }

//     @Override
//     public int size() {
//         return isUninitialized() ? 0 : 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public V get(Object k) {
//         if (isUninitialized())
//             return null;
//         return (key == null ? null : key.equals(k)) ? value : null;
//     }

//     @Override
//     public V put(K k, V v) {
//         // The map can hold only one entry.  If we are currently uninitialized we simply
//         // store the new key/value; otherwise we replace the existing value and return it.
//         V old = isUninitialized() ? null : value;
//         this.key = k;
//         this.value = v;
//         return old;
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (isUninitialized())
//             return Collections.emptySet();
//         return Collections.singleton(new SimpleEntry<>(key, value));
//     }

//     @Override
//     public Set<K> keySet() {
//         if (isUninitialized())
//             return Collections.emptySet();
//         return Collections.singleton(key);
//     }

//     @Override
//     public Collection<V> values() {
//         /*
//          * The tests expect the following behaviour:
//          *   • When the map is uninitialized (key or value is null or the sentinel)
//          *     → an empty, immutable collection.
//          *   • When the map is initialized → a singleton immutable collection containing the value.
//          *
//          * Collections.emptyList() and Collections.singletonList(...) both satisfy the
//          * immutability contract (add/remove throw UnsupportedOperationException).
//          */
//         if (isUninitialized())
//             return Collections.emptyList();
//         return Collections.singletonList(value);
//     }
}