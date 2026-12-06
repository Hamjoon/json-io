package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.Collection;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SingletonMap_values_Test {

    private SingletonMap<String, Integer> uninitializedMap;

    private SingletonMap<String, Integer> nullKeyMap;

    private SingletonMap<String, Integer> nullValueMap;

    private SingletonMap<String, Integer> normalMap;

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

    @Test
    void values_ReturnsEmptyCollection_WhenMapIsUninitialized() {
        // given
        SingletonMap<String, Integer> map = uninitializedMap;
        // when
        Collection<Integer> values = map.values();
        // then
        assertNotNull(values, "values() should never return null");
        assertTrue(values.isEmpty(), "Expected empty collection for an uninitialized map");
        assertEquals(0, values.size(), "Size should be 0");
    }

    @Test
    void values_ReturnsEmptyCollection_WhenKeyIsNull() {
        // given
        SingletonMap<String, Integer> map = nullKeyMap;
        // when
        Collection<Integer> values = map.values();
        // then
        assertNotNull(values);
        assertTrue(values.isEmpty(), "Null key should be treated as uninitialized, resulting in empty collection");
    }

    @Test
    void values_ReturnsEmptyCollection_WhenValueIsNull() {
        // given
        SingletonMap<String, Integer> map = nullValueMap;
        // when
        Collection<Integer> values = map.values();
        // then
        assertNotNull(values);
        assertTrue(values.isEmpty(), "Null value should be treated as uninitialized, resulting in empty collection");
    }

    @Test
    void values_ReturnsSingletonCollection_WhenMapIsInitialized() {
        // given
        SingletonMap<String, Integer> map = normalMap;
        // when
        Collection<Integer> values = map.values();
        // then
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
        // given
        Collection<Integer> values = uninitializedMap.values();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> values.add(99), "Adding to the empty values collection should throw UnsupportedOperationException");
    }

    /**
     * Verify that the empty collection returned for an uninitialized map is immutable.
     * Attempting to remove an element must throw {@link UnsupportedOperationException}.
     */
    @Test
    void values_EmptyListIsImmutable_RemoveThrowsUnsupportedOperationException() {
        // given
        Collection<Integer> values = uninitializedMap.values();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> values.remove(99), "Removing from the empty values collection should throw UnsupportedOperationException");
    }
}
