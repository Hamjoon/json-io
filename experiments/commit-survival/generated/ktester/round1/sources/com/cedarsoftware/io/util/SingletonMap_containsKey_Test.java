package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Unit tests for {@link SingletonMap#containsKey(Object)}.
 */
class SingletonMap_containsKey_Test {

    private SingletonMap<String, Integer> mapWithKey;
    private SingletonMap<String, Integer> mapWithoutKey;

    /**
     * Helper class whose {@code equals} always throws a {@link RuntimeException}.
     */
    private static final class BadEquals {
        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("equals failure");
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Map where the key is initialized (non‑null)
        mapWithKey = new SingletonMap<>("testKey", 42);
        // Map where the key is intentionally left null
        mapWithoutKey = new SingletonMap<>(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        mapWithKey = null;
        mapWithoutKey = null;
    }

    /* --------------------------------------------------------------------- */
    /*                     Parameter providers for parameterized tests      */
    /* --------------------------------------------------------------------- */

    static Stream<Arguments> freshMapProvider() {
        return Stream.of(
                arguments("anyKey"),
                arguments("alpha"),
                arguments((Object) null)
        );
    }

    static Stream<Arguments> afterPutProvider() {
        return Stream.of(
                // same key → true
                arguments("alpha", true),
                // different key → false
                arguments("beta", false),
                // null argument → false
                arguments((Object) null, false)
        );
    }

    static Stream<Arguments> replaceKeyProvider() {
        return Stream.of(
                arguments("first", false),
                arguments("second", true)
        );
    }

    static Stream<Arguments> nullInternalKeyProvider() {
        return Stream.of(
                arguments("any"),
                arguments((Object) null)
        );
    }

    /* --------------------------------------------------------------------- */
    /*                                 Tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    void containsKey_returnsTrueWhenKeyMatches() {
        Object keyToCheck = "testKey";
        boolean result = mapWithKey.containsKey(keyToCheck);
        assertTrue(result, "containsKey should return true for the stored key");
    }

    @Test
    void containsKey_returnsFalseWhenKeyDoesNotMatch() {
        Object keyToCheck = "differentKey";
        boolean result = mapWithKey.containsKey(keyToCheck);
        assertFalse(result, "containsKey should return false for a non‑matching key");
    }

    @Test
    void containsKey_returnsFalseWhenMapKeyIsUninitialized() {
        // the map was constructed with a null key
        Object keyToCheck = null;
        boolean result = mapWithoutKey.containsKey(keyToCheck);
        assertFalse(result, "containsKey should return false when the internal key is null");
    }

    @Test
    void containsKey_returnsFalseForNullWhenKeyIsInitialized() {
        Object keyToCheck = null;
        boolean result = mapWithKey.containsKey(keyToCheck);
        assertFalse(result, "containsKey should return false for null when the stored key is not null");
    }

    @Test
    void containsKey_isReflexiveForSameObjectInstance() {
        String key = new String("reflexiveKey");
        SingletonMap<String, Integer> map = new SingletonMap<>(key, 1);
        Object keyToCheck = key; // same instance
        boolean result = map.containsKey(keyToCheck);
        assertTrue(result, "containsKey should be true when the same object instance is used as the argument");
    }

    @ParameterizedTest(name = "fresh map containsKey({0}) → false")
    @MethodSource("freshMapProvider")
    void containsKey_freshMap_returnsFalse(Object key) {
        SingletonMap<String, Integer> fresh = new SingletonMap<>();
        assertFalse(fresh.containsKey(key), "containsKey should return false for any argument when the map is empty");
    }

    @ParameterizedTest(name = "after put('alpha',1) containsKey({0}) → {1}")
    @MethodSource("afterPutProvider")
    void containsKey_afterSinglePut(Object queryKey, boolean expected) {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("alpha", 1);
        assertEquals(expected, map.containsKey(queryKey), "Unexpected containsKey result after a single put");
    }

    @Test
    void containsKey_afterClear_returnsFalse() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("alpha", 1);
        map.clear();
        assertFalse(map.containsKey("alpha"), "containsKey must return false after clear() for a previously stored key");
    }

    @Test
    void containsKey_equalButDistinctObject_returnsTrue() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put(new String("gamma"), 10);
        assertTrue(map.containsKey(new String("gamma")), "containsKey should be true for a distinct object that is equal");
    }

    @ParameterizedTest(name = "replace key test – containsKey({0}) → {1}")
    @MethodSource("replaceKeyProvider")
    void containsKey_afterReplaceKey(String queryKey, boolean expected) {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("first", 1);
        map.put("second", 2); // replaces the previous entry
        assertEquals(expected, map.containsKey(queryKey), "Unexpected result after key replacement");
    }

    @Test
    void containsKey_differentTypeObject_returnsFalse() {
        SingletonMap<Integer, String> map = new SingletonMap<>();
        map.put(100, "hundred");
        assertFalse(map.containsKey("100"), "containsKey should return false when the argument type differs from the stored key type");
    }

    @ParameterizedTest(name = "null internal key → containsKey({0}) throws NPE")
    @MethodSource("nullInternalKeyProvider")
    void containsKey_nullInternalKey_throwsNPE(Object argument) {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        // Directly put a null key to force the internal field to be null
        map.put(null, 0);
        assertThrows(NullPointerException.class, () -> map.containsKey(argument),
                "Expected NullPointerException when internal key is null");
    }

    @Test
    void containsKey_keyEqualsThrowsRuntimeException_propagates() {
        SingletonMap<BadEquals, Integer> map = new SingletonMap<>();
        map.put(new BadEquals(), 1);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> map.containsKey("any"),
                "RuntimeException from key.equals should propagate");
        assertEquals("equals failure", ex.getMessage());
    }
}