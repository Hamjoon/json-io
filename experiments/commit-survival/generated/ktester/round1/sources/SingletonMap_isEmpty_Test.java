package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonMap_isEmpty_Test {

    // but the fields are kept for possible future extensions.
    private SingletonMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a fresh instance for each test when the default constructor is used.
        map = new SingletonMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up after each test (none needed at the moment)
        map = null;
    }

    private static Stream<Arguments> basicPutScenarios() {
        return Stream.of(// After inserting a non‑null key/value pair, map must be non‑empty.
        Arguments.of("Non‑null key/value pair -> isEmpty() == false", false, "firstKey", 1), // After inserting a null key (allowed by generic type), map must be non‑empty.
        Arguments.of("Null key with non‑null value -> isEmpty() == false", false, null, 2));
    }

    private static Stream<Arguments> clearScenarios() {
        return Stream.of(// clear on a freshly created map – still empty
        Arguments.of("clear() on new map -> isEmpty() == true", true, false), // clear after a put – should become empty again
        Arguments.of("clear() after put() -> isEmpty() == true", true, true));
    }

    private static Stream<Arguments> removeScenarios() {
        return Stream.of(// Insert then remove the same key → empty
        Arguments.of("remove existing key -> isEmpty() == true", true, true, "myKey", "myKey"), // Remove on an already empty map → still empty
        Arguments.of("remove on empty map -> isEmpty() == true", true, false, "anyKey", null), // Remove a non‑existent key → map stays non‑empty
        Arguments.of("remove non‑existent key -> isEmpty() == false", false, true, "otherKey", "myKey"));
    }

    @Test
    @DisplayName("isEmpty() returns true for a newly created map using the default constructor")
    void testIsEmptyWithDefaultConstructor() {
        // given – map is created in @BeforeEach using the default constructor
        // when
        boolean result = map.isEmpty();
        // then
        assertTrue(result, "A map created with the default constructor should be empty");
    }

    @Test
    @DisplayName("isEmpty() returns true when constructed with a null key")
    void testIsEmptyWithNullKey() {
        // given
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, null);
        // when
        boolean result = nullKeyMap.isEmpty();
        // then
        assertTrue(result, "A map constructed with a null key should be considered empty");
    }

    @Test
    @DisplayName("isEmpty() returns false when constructed with a non‑null key")
    void testIsEmptyWithNonNullKey() {
        // given
        SingletonMap<String, Integer> nonNullKeyMap = new SingletonMap<>("myKey", 42);
        // when
        boolean result = nonNullKeyMap.isEmpty();
        // then
        assertFalse(result, "A map constructed with a non‑null key should not be empty");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("basicPutScenarios")
    @DisplayName("isEmpty() after put() operations")
    void testIsEmptyAfterPut(String description, boolean expected, String key, Integer value) {
        // given
        map.put(key, value);
        // when
        boolean result = map.isEmpty();
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("clearScenarios")
    @DisplayName("isEmpty() after clear()")
    void testIsEmptyAfterClear(String description, boolean expected, boolean putBeforeClear) {
        // optionally put a value before clear
        if (putBeforeClear) {
            map.put("key", 10);
        }
        // clear should reset the sentinel
        map.clear();
        boolean result = map.isEmpty();
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("removeScenarios")
    @DisplayName("isEmpty() after remove()")
    void testIsEmptyAfterRemove(String description, boolean expected, boolean putBeforeRemove, String keyToRemove, String keyInserted) {
        // optionally insert a key/value pair first
        if (putBeforeRemove) {
            map.put(keyInserted, 99);
        }
        map.remove(keyToRemove);
        boolean result = map.isEmpty();
        assertEquals(expected, result, description);
    }

    @Test
    @DisplayName("isEmpty() after putting a second different key/value pair (replace scenario)")
    void testIsEmptyAfterReplace() {
        // first insertion
        map.put("firstKey", 1);
        // second insertion with a different key – SingletonMap still holds a key
        map.put("secondKey", 2);
        assertFalse(map.isEmpty(), "After putting a second key, the map must still be non‑empty");
    }

    @Test
    @DisplayName("isEmpty() returns false when a key is associated with a null value")
    void testIsEmptyWithNullValue() {
        map.put("keyWithNullValue", null);
        assertFalse(map.isEmpty(), "Presence of a key (even with a null value) should make the map non‑empty");
    }
}
