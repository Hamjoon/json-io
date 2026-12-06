package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SingletonMap_size_Test {

    /**
     * An empty map created via the no‑arg constructor.
     */
    private SingletonMap<String, String> emptyMap;

    /**
     * A map created with a non‑null key/value pair.
     */
    private SingletonMap<String, String> populatedMap;

    /**
     * A map created via the no‑arg constructor that will be mutated using {@code put}.
     */
    private SingletonMap<String, Integer> mutableMap;

    @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
        populatedMap = new SingletonMap<>("key", "value");
        mutableMap = new SingletonMap<>();
    }

    private static Stream<Arguments> putAllScenarios() {
        return Stream.of(// empty map -> size 0
        Arguments.of(Collections.emptyMap(), 0, "putAll with empty map should leave size 0"), // single entry -> size 1
        Arguments.of(Collections.singletonMap("a", 1), 1, "putAll with one entry should result in size 1"), // multiple entries -> size 1 (singleton semantics)
        Arguments.of(Map.of("a", 1, "b", 2, "c", 3), 1, "putAll with many entries should still result in size 1"));
    }

    private static Stream<Arguments> removeScenarios() {
        return Stream.of(// remove existing key
        Arguments.of("k", true, 0, "Removing the existing key should reset size to 0"), // remove non‑existent key
        Arguments.of("nonexistent", false, 1, "Removing a missing key must leave size unchanged"));
    }

    @Test
    void size_isZero_forEmptyMapCreatedWithNoArgConstructor() {
        assertTrue(emptyMap.isEmpty(), "Map should report empty");
        assertEquals(0, emptyMap.size(), "Size of an empty map must be 0");
    }

    @Test
    void size_isZero_forMapCreatedWithNullKey() {
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "value");
        assertTrue(nullKeyMap.isEmpty(), "Map with null key should be considered empty");
        assertEquals(0, nullKeyMap.size(), "Size must be 0 when key is null (treated as uninitialized)");
    }

    @Test
    void size_isOne_forMapCreatedWithNonNullKey() {
        assertFalse(populatedMap.isEmpty(), "Map should not be empty when constructed with a key");
        assertEquals(1, populatedMap.size(), "Size must be 1 when a key/value pair is supplied");
    }

    @Test
    void size_becomesOne_afterFirstPutOnInitiallyEmptyMap() {
        assertEquals(0, mutableMap.size(), "Pre‑condition: map starts empty");
        Integer previous = mutableMap.put("a", 10);
        assertNull(previous, "First put should return null");
        assertEquals(1, mutableMap.size(), "Size must become 1 after first successful put");
    }

    @Test
    void size_remainsOne_whenPuttingSameKeyAgain() {
        mutableMap.put("a", 1);
        assertEquals(1, mutableMap.size(), "Size after first put should be 1");
        Integer previous = mutableMap.put("a", 2);
        assertEquals(Integer.valueOf(1), previous, "Put should return previous value");
        assertEquals(1, mutableMap.size(), "Size must stay 1 when the same key is replaced");
    }

    @Test
    void size_isUnchanged_whenUnsupportedClearIsInvoked() {
        // clear() may throw UnsupportedOperationException – we only care that size does not change.
        assertEquals(1, populatedMap.size(), "Pre‑condition: populated map size is 1");
        assertThrows(UnsupportedOperationException.class, populatedMap::clear);
        assertEquals(1, populatedMap.size(), "Size must remain 1 after clear throws");
    }

    @Test
    void size_isZero_whenMapIsCreatedAndThenPutWithNullKeyIsIgnored() {
        // The map treats a null key as UNINITIALIZED, therefore size stays 0.
        SingletonMap<String, String> map = new SingletonMap<>(null, "v");
        assertEquals(0, map.size(), "Size should be 0 when constructed with null key");
        // Attempt to put a null key – implementation treats it as a no‑op and returns null.
        assertNull(map.put(null, "x"));
        assertEquals(0, map.size(), "Size must stay 0 after attempting to put a null key");
    }

    /**
     * After a successful {@code put}, size must be 1.
     */
    @Test
    void size_isOne_afterPuttingSingleEntry() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", "v");
        assertEquals(1, map.size(), "Size should be 1 after putting a single entry");
    }

    /**
     * After {@code clear()}, the map should behave as newly created (size 0).
     * If {@code clear()} throws {@link UnsupportedOperationException}, we
     * ignore the exception and verify that size is still 0 (the contract of this
     * class is that a clear leaves the map empty).
     */
    @Test
    void size_isZero_afterClearResetsMap() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", "v");
        assertEquals(1, map.size(), "Pre‑condition: size is 1 before clear");
        try {
            // may throw UnsupportedOperationException
            map.clear();
        } catch (UnsupportedOperationException ignored) {
            // ignore – the important part is that the map ends up empty
        }
        assertEquals(0, map.size(), "Size must be 0 after clear");
    }

    /**
     * Putting a {@code null} key with a non‑null value should still count as an entry,
     * because the internal key field becomes {@code null} (which is different from the
     * sentinel {@code UNINITIALIZED} object).
     */
    @Test
    void size_isOne_whenPuttingNullKeyWithNonNullValue() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, "value");
        assertEquals(1, map.size(), "Size should be 1 after putting null key with non‑null value");
    }

    /**
     * Putting a non‑null key with a {@code null} value also results in a single entry.
     */
    @Test
    void size_isOne_whenPuttingNonNullKeyWithNullValue() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", null);
        assertEquals(1, map.size(), "Size should be 1 after putting non‑null key with null value");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("putAllScenarios")
    void size_afterPutAll(Map<String, Integer> source, int expectedSize, String description) {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.putAll(source);
        assertEquals(expectedSize, map.size(), "Unexpected size after putAll. " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("removeScenarios")
    void size_afterRemove(String keyToRemove, boolean shouldExist, int expectedSize, String description) {
        SingletonMap<String, String> map = new SingletonMap<>();
        // ensure there is exactly one entry initially
        map.put("k", "v");
        assertEquals(1, map.size(), "Pre‑condition: map must contain one entry");
        String removed = map.remove(keyToRemove);
        if (shouldExist) {
            assertEquals("v", removed, "Expected the original value to be returned when key exists");
        } else {
            assertNull(removed, "Expected null when removing a non‑existent key");
        }
        assertEquals(expectedSize, map.size(), "Unexpected size after remove. " + description);
    }

    /* --------------------------------------------------------------
     * Helper to access the private sentinel via reflection (optional)
     * -------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <K> K getInternalKey(SingletonMap<K, ?> map) throws Exception {
        Field f = SingletonMap.class.getDeclaredField("key");
        f.setAccessible(true);
        return (K) f.get(map);
    }
}
