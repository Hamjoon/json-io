package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SingletonMap_containsKey_Test {

    /**
     * Used for tests that need a map already containing a key/value pair.
     */
    private SingletonMap<String, String> populatedMap;

    /**
     * Used for tests that need an empty map (no key/value supplied).
     */
    private SingletonMap<String, String> emptyMap;

    static final class AlwaysEqualKey {

        private final int id;

        AlwaysEqualKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof AlwaysEqualKey;
        }

        @Override
        public int hashCode() {
            // arbitrary constant – not important for the test
            return 42;
        }
    }

    static final class BadEqualsKey {

        @Override
        public boolean equals(Object o) {
            throw new IllegalStateException("BadEqualsKey.equals invoked");
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A map that is already populated via the constructor.
        populatedMap = new SingletonMap<>("expectedKey", "value");
        // An empty map – the internal key/value are UNINITIALIZED.
        emptyMap = new SingletonMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        populatedMap = null;
        emptyMap = null;
    }

    /**
     * Provides a series of lookup keys together with the expected boolean result.
     * The map under test contains a single entry with key {@code "foo"}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> lookupScenarios() {
        return Stream.of(arguments("foo", true, "Exact match should return true"), arguments("baz", false, "Different key should return false"), arguments(null, false, "Null argument should return false"), arguments(new StringBuilder("foo"), false, "StringBuilder with same characters is not equal to stored String"), arguments(new String("foo"), true, "Different String instance but equal by String.equals should return true"));
    }

    @Test
    void containsKey_returnsTrueWhenKeyMatches() {
        assertTrue(populatedMap.containsKey("expectedKey"), "containsKey should return true for the exact key stored in the map");
    }

    @Test
    void containsKey_returnsFalseWhenKeyDoesNotMatch() {
        assertFalse(populatedMap.containsKey("differentKey"), "containsKey should return false for a key that is not stored");
    }

    @Test
    void containsKey_returnsFalseWhenArgumentIsNull() {
        // The map contains a non‑null key, so a null argument must yield false.
        assertFalse(populatedMap.containsKey(null), "containsKey should return false when the argument is null");
    }

    @Test
    void containsKey_returnsFalseOnEmptyMap() {
        // Empty map has its internal key set to UNINITIALIZED, so any argument must be false.
        assertFalse(emptyMap.containsKey("anyKey"), "containsKey should return false for an empty SingletonMap");
        assertFalse(emptyMap.containsKey(null), "containsKey should also return false for null on an empty SingletonMap");
    }

    @Test
    void containsKey_behavesCorrectlyAfterPutInitializesMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        // Initially empty – containsKey must be false.
        assertFalse(map.containsKey("a"));
        // First put initializes the map; previous value is null.
        assertNull(map.put("a", 1));
        assertTrue(map.containsKey("a"), "After put, containsKey should recognise the newly added key");
        // Changing the value does not affect the key lookup.
        map.put("a", 2);
        assertTrue(map.containsKey("a"), "containsKey should still be true after updating the value");
        // A different key must still be false.
        assertFalse(map.containsKey("b"));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("lookupScenarios")
    void containsKey_variousScenarios(Object key, boolean expected, String description) {
        // Arrange: map with a single entry whose key is the literal "foo"
        SingletonMap<Object, String> map = new SingletonMap<>();
        map.put("foo", "value");
        // Act & Assert
        assertEquals(expected, map.containsKey(key), () -> "containsKey(" + key + ") expected: " + expected);
    }

    @Test
    void containsKey_alwaysEqualKeyReturnsTrue() {
        SingletonMap<AlwaysEqualKey, String> map = new SingletonMap<>();
        map.put(new AlwaysEqualKey(1), "value");
        // A different instance should still be considered equal.
        assertTrue(map.containsKey(new AlwaysEqualKey(42)), "AlwaysEqualKey instances should be considered equal by containsKey");
    }

    @Test
    void containsKey_nullStoredKey_throwsNPE_whenArgumentIsNull() {
        SingletonMap<String, String> map = new SingletonMap<>();
        // Directly store a null key (the map's put method permits it)
        map.put(null, "value");
        // containsKey(null) will attempt this.key.equals(null) where this.key == null
        assertThrows(NullPointerException.class, () -> map.containsKey(null), "Calling containsKey(null) when the stored key is null should throw NPE");
    }

    @Test
    void containsKey_nullStoredKey_throwsNPE_whenArgumentIsNonNull() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, "value");
        assertThrows(NullPointerException.class, () -> map.containsKey("anyKey"), "Calling containsKey with any argument when the stored key is null should throw NPE");
    }

    @Test
    void containsKey_badEqualsKey_throwsIllegalStateException() {
        SingletonMap<BadEqualsKey, String> map = new SingletonMap<>();
        map.put(new BadEqualsKey(), "value");
        // The call to containsKey triggers BadEqualsKey.equals, which throws IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.containsKey("trigger"), "containsKey should propagate IllegalStateException thrown by key.equals");
        assertEquals("BadEqualsKey.equals invoked", ex.getMessage());
    }
}
