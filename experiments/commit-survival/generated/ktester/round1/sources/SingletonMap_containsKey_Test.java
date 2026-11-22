package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
// <-- added
import static org.junit.jupiter.params.provider.Arguments.arguments;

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
        // Map where the key is intentionally left uninitialized (null key)
        mapWithoutKey = new SingletonMap<>(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        mapWithKey = null;
        mapWithoutKey = null;
    }

    static Stream<Arguments> freshMapProvider() {
        return Stream.of(arguments("anyKey"), arguments("alpha"), arguments((Object) null));
    }

    static Stream<Arguments> afterPutProvider() {
        return Stream.of(// same key → true
        arguments("alpha", true), // different key → false
        arguments("beta", false), // null argument → false
        arguments((Object) null, false));
    }

    static Stream<Arguments> replaceKeyProvider() {
        return Stream.of(arguments("first", false), arguments("second", true));
    }

    static Stream<Arguments> nullInternalKeyProvider() {
        return Stream.of(arguments("any"), arguments((Object) null));
    }

    @Test
    void containsKey_returnsTrueWhenKeyMatches() {
        // given
        Object keyToCheck = "testKey";
        // when
        boolean result = mapWithKey.containsKey(keyToCheck);
        // then
        assertTrue(result, "containsKey should return true for the stored key");
    }

    @Test
    void containsKey_returnsFalseWhenKeyDoesNotMatch() {
        // given
        Object keyToCheck = "differentKey";
        // when
        boolean result = mapWithKey.containsKey(keyToCheck);
        // then
        assertFalse(result, "containsKey should return false for a non‑matching key");
    }

    @Test
    void containsKey_returnsFalseWhenMapKeyIsUninitialized() {
        // given
        // the map was constructed with a null key
        Object keyToCheck = null;
        // when
        boolean result = mapWithoutKey.containsKey(keyToCheck);
        // then
        assertFalse(result, "containsKey should return false when the internal key is UNINITIALIZED");
    }

    @Test
    void containsKey_returnsFalseForNullWhenKeyIsInitialized() {
        // given
        Object keyToCheck = null;
        // when
        boolean result = mapWithKey.containsKey(keyToCheck);
        // then
        assertFalse(result, "containsKey should return false for null when the stored key is not null");
    }

    @Test
    void containsKey_isReflexiveForSameObjectInstance() {
        // given
        String key = new String("reflexiveKey");
        SingletonMap<String, Integer> map = new SingletonMap<>(key, 1);
        // using the same instance reference as the argument
        Object keyToCheck = key;
        // when
        boolean result = map.containsKey(keyToCheck);
        // then
        assertTrue(result, "containsKey should be true when the same object instance is used as the argument");
    }

    /**
     * A freshly created map (no {@code put}) must return {@code false}
     * for any key because its internal key field is {@code UNINITIALIZED}.
     */
    @ParameterizedTest(name = "fresh map containsKey({0}) → false")
    @MethodSource("freshMapProvider")
    void containsKey_freshMap_returnsFalse(Object key) {
        // default ctor → UNINITIALIZED
        SingletonMap<String, Integer> fresh = new SingletonMap<>();
        assertFalse(fresh.containsKey(key), "containsKey should return false for any argument when the map is empty");
    }

    /**
     * After a single {@code put}, {@code containsKey} must behave according
     * to the stored key.
     */
    @ParameterizedTest(name = "after put('alpha',1) containsKey({0}) → {1}")
    @MethodSource("afterPutProvider")
    void containsKey_afterSinglePut(Object queryKey, boolean expected) {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("alpha", 1);
        assertEquals(expected, map.containsKey(queryKey), "Unexpected containsKey result after a single put");
    }

    /**
     * After {@code clear()}, the internal key is reset to {@code UNINITIALIZED},
     * therefore {@code containsKey} must return {@code false} for the previously
     * stored key.
     */
    @Test
    void containsKey_afterClear_returnsFalse() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("alpha", 1);
        map.clear();
        assertFalse(map.containsKey("alpha"), "containsKey must return false after clear() for a previously stored key");
    }

    /**
     * When the stored key is a distinct object with equal content,
     * {@code containsKey} must return {@code true}.
     */
    @Test
    void containsKey_equalButDistinctObject_returnsTrue() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        // distinct instance
        map.put(new String("gamma"), 10);
        assertTrue(map.containsKey(new String("gamma")), "containsKey should be true for a distinct object that is equal");
    }

    /**
     * Replacing the key via a second {@code put} changes the internal key.
     * The old key must no longer be recognised.
     */
    @ParameterizedTest(name = "replace key test – containsKey({0}) → {1}")
    @MethodSource("replaceKeyProvider")
    void containsKey_afterReplaceKey(String queryKey, boolean expected) {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("first", 1);
        // replaces the previous entry
        map.put("second", 2);
        assertEquals(expected, map.containsKey(queryKey), "Unexpected result after key replacement");
    }

    /**
     * A map storing an {@code Integer} key must not match a {@code String}
     * with the same textual representation.
     */
    @Test
    void containsKey_differentTypeObject_returnsFalse() {
        SingletonMap<Integer, String> map = new SingletonMap<>();
        map.put(100, "hundred");
        assertFalse(map.containsKey("100"), "containsKey should return false when the argument type differs from the stored key type");
    }

    /**
     * When the internal key is {@code null}, any call to {@code containsKey}
     * (including with {@code null}) triggers a {@link NullPointerException}
     * because {@code null.equals(...)} is evaluated.
     */
    @ParameterizedTest(name = "null internal key → containsKey({0}) throws NPE")
    @MethodSource("nullInternalKeyProvider")
    void containsKey_nullInternalKey_throwsNPE(Object argument) {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        // Directly put a null key to force the internal field to be null
        map.put(null, 0);
        assertThrows(NullPointerException.class, () -> map.containsKey(argument), "Expected NullPointerException when internal key is null");
    }

    /**
     * If the stored key's {@code equals} method throws a {@link RuntimeException},
     * that exception must propagate out of {@code containsKey}.
     */
    @Test
    void containsKey_keyEqualsThrowsRuntimeException_propagates() {
        SingletonMap<BadEquals, Integer> map = new SingletonMap<>();
        map.put(new BadEquals(), 1);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.containsKey("any"), "RuntimeException from key.equals should propagate");
        assertEquals("equals failure", ex.getMessage());
    }
}
