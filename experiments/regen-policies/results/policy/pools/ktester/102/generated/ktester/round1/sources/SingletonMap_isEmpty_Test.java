package com.cedarsoftware.io.util;

import java.util.Collections;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link SingletonMap#isEmpty()}.
 */
@ExtendWith(MockitoExtension.class)
class SingletonMap_isEmpty_Test {

    /** The map instance used by tests that need a fresh, empty map. */
    private SingletonMap<String, String> emptyMap;

    @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        emptyMap = null;
    }

    /** Parameter source for the parametrised test. */
    private static Stream<Arguments> putScenarios() {
        return Stream.of(
                Arguments.of("k1", "v1", false),
                Arguments.of(null, "vNull", false)
        );
    }

    @Test
    void isEmpty_returnsTrue_forDefaultConstructor() {
        boolean result = emptyMap.isEmpty();
        Assertions.assertTrue(result, "isEmpty() should return true for a freshly constructed map");
    }

    @Test
    void isEmpty_returnsTrue_whenConstructedWithNullKey() {
        SingletonMap<String, String> map = new SingletonMap<>(null, null);
        boolean result = map.isEmpty();
        Assertions.assertTrue(result, "isEmpty() should return true when the key is null (treated as UNINITIALIZED)");
    }

    @Test
    void isEmpty_returnsFalse_whenKeyIsProvided() {
        SingletonMap<String, String> map = new SingletonMap<>("myKey", "myValue");
        boolean result = map.isEmpty();
        Assertions.assertFalse(result, "isEmpty() should return false when the map contains a key");
    }

    @Test
    void isEmpty_returnsFalse_afterPuttingANewEntry() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("anotherKey", "anotherValue");
        boolean result = map.isEmpty();
        Assertions.assertFalse(result, "isEmpty() should return false after a key/value pair has been added");
    }

    @Test
    void isEmpty_returnsTrue_forNewInstance() {
        boolean result = emptyMap.isEmpty();
        Assertions.assertTrue(result, "Newly created SingletonMap must be empty");
    }

    @Test
    void isEmpty_returnsFalse_afterPutNonNullKey() {
        emptyMap.put("key", "value");
        boolean result = emptyMap.isEmpty();
        Assertions.assertFalse(result, "Map should not be empty after putting a non‑null key/value");
    }

    @Test
    void isEmpty_returnsFalse_afterPutNullKey() {
        emptyMap.put(null, "valueForNullKey");
        boolean result = emptyMap.isEmpty();
        Assertions.assertFalse(result, "Map should not be empty after putting a null key (null != UNINITIALIZED)");
    }

    @Test
    void isEmpty_returnsTrue_afterClear() {
        emptyMap.put("k", "v");
        emptyMap.clear();
        boolean result = emptyMap.isEmpty();
        Assertions.assertTrue(result, "Map should be empty after clear()");
    }

    @Test
    void isEmpty_returnsTrue_afterRemovingExistingNonNullKey() {
        emptyMap.put("present", "value");
        emptyMap.remove("present");
        Assertions.assertTrue(emptyMap.isEmpty(), "Removing the only entry should reset map to empty");
    }

    @Test
    void isEmpty_returnsTrue_afterRemovingExistingNullKey() {
        emptyMap.put(null, "nullValue");
        emptyMap.remove(null);
        Assertions.assertTrue(emptyMap.isEmpty(), "Removing a null key should reset map to empty");
    }

    @Test
    void isEmpty_returnsFalse_whenRemovingNonExistingKey() {
        emptyMap.put("present", "value");
        emptyMap.remove("absent");
        Assertions.assertFalse(emptyMap.isEmpty(), "Removing a non‑existent key must not change emptiness");
    }

    @Test
    void isEmpty_returnsFalse_afterPutAllWithSingleEntry() {
        Map<String, String> source = Collections.singletonMap("a", "b");
        emptyMap.putAll(source);
        Assertions.assertFalse(emptyMap.isEmpty(), "putAll with a non‑empty map should make SingletonMap non‑empty");
    }

    @Test
    void isEmpty_returnsTrue_afterPutAllWithEmptyMap() {
        Map<String, String> source = Collections.emptyMap();
        emptyMap.putAll(source);
        Assertions.assertTrue(emptyMap.isEmpty(), "putAll with an empty map must leave SingletonMap empty");
    }

    @Test
    void isEmpty_returnsFalse_afterTwoDifferentPuts() {
        emptyMap.put("first", "1");
        emptyMap.put("second", "2");
        Assertions.assertFalse(emptyMap.isEmpty(), "Map remains non‑empty after successive puts with different keys");
    }

    @Test
    void isEmpty_returnsFalse_afterPutSameKeyAgain() {
        emptyMap.put("dup", "old");
        emptyMap.put("dup", "new");
        Assertions.assertFalse(emptyMap.isEmpty(), "Map stays non‑empty when the same key is re‑inserted");
    }

    @Test
    void isEmpty_returnsTrue_afterClearOnAlreadyEmptyMap() {
        emptyMap.clear();
        Assertions.assertTrue(emptyMap.isEmpty(), "Calling clear() on an already empty map must keep it empty");
    }

    @Test
    void isEmpty_returnsTrue_afterRemoveOnEmptyMap() {
        emptyMap.remove("doesNotMatter");
        Assertions.assertTrue(emptyMap.isEmpty(), "Removing from an empty map must leave it empty");
    }

    @ParameterizedTest
    @MethodSource("putScenarios")
    void isEmpty_parameterisedPut(String key, String value, boolean expectedEmpty) {
        emptyMap.put(key, value);
        Assertions.assertEquals(expectedEmpty, emptyMap.isEmpty(),
                () -> "After put(" + key + "," + value + ") expected isEmpty()==" + expectedEmpty);
    }
}