package com.cedarsoftware.io.util;

import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonMap_keySet_Test {

    private SingletonMap<String, Integer> mapWithKey;

    private SingletonMap<String, Integer> mapWithoutKey;

    /**
     * Marker object used to indicate that the map has not been initialised yet.
     */
    private static final Object UNINITIALIZED = new Object();

    @BeforeEach
    void setupBeforeEach() {
        // Map with a concrete key/value.
        mapWithKey = new SingletonMap<>("myKey", 42);
        // Map constructed with the no‑arg constructor – key is UNINITIALIZED.
        mapWithoutKey = new SingletonMap<>();
    }

    private static Stream<String> singletonNonNullKeyImmutabilityOperations() {
        return Stream.of("add", "remove", "clear");
    }

    private static Stream<String> singletonNullKeyImmutabilityOperations() {
        return Stream.of("add", "remove", "clear");
    }

    private static Stream<String> emptySetImmutabilityOperations() {
        return Stream.of("add", "remove", "clear");
    }

    @Test
    void keySet_ReturnsEmptySet_WhenKeyIsUninitialized() {
        // given
        SingletonMap<String, Integer> sut = mapWithoutKey;
        // when
        Set<String> result = sut.keySet();
        // then
        assertNotNull(result, "keySet should never be null");
        assertTrue(result.isEmpty(), "keySet should be empty when the map has no key");
        // The returned set should be immutable – attempting to add should throw.
        assertThrows(UnsupportedOperationException.class, () -> result.add("any"));
    }

    @Test
    void keySet_ReturnsSingletonSet_WhenKeyIsInitialized() {
        // given
        SingletonMap<String, Integer> sut = mapWithKey;
        // when
        Set<String> result = sut.keySet();
        // then
        assertNotNull(result, "keySet should never be null");
        assertEquals(1, result.size(), "keySet should contain exactly one element");
        assertTrue(result.contains("myKey"), "keySet should contain the stored key");
        // The returned set should be immutable – attempting to remove should throw.
        assertThrows(UnsupportedOperationException.class, () -> result.remove("myKey"));
    }

    @ParameterizedTest(name = "{index} => operation={0}")
    @MethodSource("singletonNonNullKeyImmutabilityOperations")
    void keySet_SingletonSetImmutability_NonNullKey(String operation) {
        Set<String> set = mapWithKey.keySet();
        switch (operation) {
            case "add" ->
                assertThrows(UnsupportedOperationException.class, () -> set.add("another"));
            case "remove" ->
                assertThrows(UnsupportedOperationException.class, () -> set.remove("myKey"));
            case "clear" ->
                assertThrows(UnsupportedOperationException.class, set::clear);
            default -> fail("Unexpected operation: " + operation);
        }
    }

    /* -------------------------------------------------------------
     *  Map with a null key
     * ------------------------------------------------------------- */
    @Test
    void keySet_ReturnsSingletonSet_WhenKeyIsNull() {
        // given a map whose key is null
        SingletonMap<String, Integer> sut = new SingletonMap<>(null, 0);
        // when
        Set<String> result = sut.keySet();
        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(null));
        // Immutability check.
        assertThrows(UnsupportedOperationException.class, () -> result.add("any"));
    }

    @ParameterizedTest(name = "{index} => operation={0}")
    @MethodSource("singletonNullKeyImmutabilityOperations")
    void keySet_SingletonSetImmutability_NullKey(String operation) {
        // Explicit generic types to avoid raw type inference when key is null
        Set<String> set = new SingletonMap<String, Integer>(null, 0).keySet();
        switch (operation) {
            case "add" ->
                assertThrows(UnsupportedOperationException.class, () -> set.add("any"));
            case "remove" ->
                assertThrows(UnsupportedOperationException.class, () -> set.remove(null));
            case "clear" ->
                assertThrows(UnsupportedOperationException.class, set::clear);
            default -> fail("Unexpected operation: " + operation);
        }
    }

    /* -------------------------------------------------------------
     *  Behaviour after clear()
     * ------------------------------------------------------------- */
    @Test
    void keySet_ReturnsEmptySet_AfterClear() {
        // clear a previously populated map
        mapWithKey.clear();
        Set<String> result = mapWithKey.keySet();
        assertNotNull(result);
        assertTrue(result.isEmpty(), "keySet should be empty after clear()");
        // Immutability of the empty set.
        assertThrows(UnsupportedOperationException.class, () -> result.remove("any"));
        assertThrows(UnsupportedOperationException.class, result::clear);
    }

    @ParameterizedTest(name = "{index} => operation={0}")
    @MethodSource("emptySetImmutabilityOperations")
    void keySet_EmptySetImmutability_AfterClear(String operation) {
        mapWithKey.clear();
        Set<String> emptySet = mapWithKey.keySet();
        switch (operation) {
            case "add" ->
                assertThrows(UnsupportedOperationException.class, () -> emptySet.add("any"));
            case "remove" ->
                assertThrows(UnsupportedOperationException.class, () -> emptySet.remove("any"));
            case "clear" ->
                assertThrows(UnsupportedOperationException.class, emptySet::clear);
            default -> fail("Unexpected operation: " + operation);
        }
    }
}