package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonMap_containsKey_Test {

    private SingletonMap<String, Integer> mapWithKey;

    private SingletonMap<String, Integer> mapWithNullKey;

    /**
     * A key implementation whose {@code equals} method returns {@code true}
     * for any argument. This is used to verify that {@code containsKey} relies
     * on {@code equals} of the stored key.
     */
    private static final class AlwaysTrueKey {

        @Override
        public boolean equals(Object obj) {
            return true;
        }

        @Override
        public int hashCode() {
            // arbitrary constant
            return 1;
        }
    }

    /**
     * A key implementation whose {@code equals} method deliberately throws
     * an {@link IllegalArgumentException}. This allows us to test that
     * {@code containsKey} does not swallow exceptions thrown by the key.
     */
    private static final class ThrowingKey {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalArgumentException("equals deliberately fails");
        }

        @Override
        public int hashCode() {
            // arbitrary constant
            return 2;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Normal map where the key is a non‑null value
        mapWithKey = new SingletonMap<>("testKey", 42);
        // Map created with a null key – the constructor converts it to UNINITIALIZED
        mapWithNullKey = new SingletonMap<>(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern consistent
        mapWithKey = null;
        mapWithNullKey = null;
    }

    @Test
    void containsKey_returnsTrueWhenKeyMatches() {
        // GIVEN a map with key "testKey"
        // WHEN we query containsKey with the exact same key
        boolean result = mapWithKey.containsKey("testKey");
        // THEN the result should be true
        assertTrue(result, "containsKey should return true for the stored key");
    }

    @Test
    void containsKey_returnsFalseWhenKeyDoesNotMatch() {
        // GIVEN a map with key "testKey"
        // WHEN we query containsKey with a different key
        boolean result = mapWithKey.containsKey("otherKey");
        // THEN the result should be false
        assertFalse(result, "containsKey should return false for a non‑matching key");
    }

    @Test
    void containsKey_returnsFalseWhenMapKeyIsUninitialized() {
        // GIVEN a map constructed with a null key (converted to UNINITIALIZED)
        // WHEN we query containsKey with any key (including null)
        boolean resultWithNull = mapWithNullKey.containsKey(null);
        boolean resultWithSomething = mapWithNullKey.containsKey("anything");
        // THEN both queries should return false and must not throw NPE
        assertFalse(resultWithNull, "containsKey should return false when internal key is UNINITIALIZED and argument is null");
        assertFalse(resultWithSomething, "containsKey should return false when internal key is UNINITIALIZED and argument is non‑null");
    }

    @Test
    void containsKey_handlesNullArgumentGracefullyWhenInternalKeyIsInitialized() {
        // GIVEN a map with a non‑null internal key
        // WHEN we query containsKey with a null argument
        boolean result = mapWithKey.containsKey(null);
        // THEN the result should be false (no NPE should be thrown)
        assertFalse(result, "containsKey should return false when argument is null and internal key is not null");
    }

    @Test
    void containsKey_returnsFalseWhenMapIsNewlyCreated() {
        // GIVEN a freshly instantiated map (no entry, internal key = UNINITIALIZED)
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        // WHEN we query containsKey with any key
        boolean result = emptyMap.containsKey("anyKey");
        // THEN the result must be false
        assertFalse(result, "A newly created SingletonMap should return false for any containsKey call");
    }

    @Test
    void containsKey_returnsTrueAfterPuttingAlpha() {
        // GIVEN a map where we put a single entry with key "alpha"
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("alpha", 1);
        // WHEN we query containsKey with the exact same key
        boolean result = map.containsKey("alpha");
        // THEN it should return true
        assertTrue(result, "containsKey should return true for the key that was put into the map");
    }

    @Test
    void containsKey_returnsFalseForDifferentKeyAfterPuttingAlpha() {
        // GIVEN a map containing only the key "alpha"
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("alpha", 1);
        // WHEN we query containsKey with a different key "beta"
        boolean result = map.containsKey("beta");
        // THEN it must return false
        assertFalse(result, "containsKey should return false for a key that was not stored");
    }

    @Test
    void containsKey_returnsFalseWhenArgumentIsNullAndMapHasNonNullKey() {
        // GIVEN a map that holds a non‑null key "alpha"
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("alpha", 1);
        // WHEN we query containsKey with null
        boolean result = map.containsKey(null);
        // THEN it should safely return false
        assertFalse(result, "containsKey should return false when the argument is null even if the map holds a non‑null key");
    }

    @Test
    void containsKey_trueForCustomKeyEqualsAlwaysTrue() {
        // GIVEN a map with a custom key whose equals returns true for any argument
        SingletonMap<AlwaysTrueKey, Integer> map = new SingletonMap<>();
        AlwaysTrueKey customKey = new AlwaysTrueKey();
        map.put(customKey, 10);
        // WHEN we query containsKey with an arbitrary object
        boolean result = map.containsKey("anyObject");
        // THEN the result must be true because equals always succeeds
        assertTrue(result, "containsKey should return true when the stored key's equals method always returns true");
    }

    @Test
    void containsKey_throwsNullPointerExceptionWhenInternalKeyIsNull() {
        // GIVEN a map where we explicitly put a null key (bypassing the UNINITIALIZED sentinel)
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put(null, 5);
        // WHEN we call containsKey with any non‑null argument
        // THEN a NullPointerException is expected because this.key is null and .equals is invoked
        assertThrows(NullPointerException.class, () -> map.containsKey("anyKey"));
    }

    @Test
    void containsKey_throwsNullPointerExceptionWhenArgumentAndInternalKeyAreNull() {
        // GIVEN a map with an internal null key
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put(null, 5);
        // WHEN we call containsKey with null
        // THEN a NullPointerException is expected (this.key is null, .equals(null) is attempted)
        assertThrows(NullPointerException.class, () -> map.containsKey(null));
    }

    @Test
    void containsKey_propagatesIllegalArgumentExceptionFromKeyEquals() {
        // GIVEN a map with a custom key whose equals method throws IllegalArgumentException
        SingletonMap<ThrowingKey, Integer> map = new SingletonMap<>();
        ThrowingKey badKey = new ThrowingKey();
        map.put(badKey, 7);
        // WHEN we invoke containsKey, the exception should bubble up
        assertThrows(IllegalArgumentException.class, () -> map.containsKey("trigger"));
    }
}
