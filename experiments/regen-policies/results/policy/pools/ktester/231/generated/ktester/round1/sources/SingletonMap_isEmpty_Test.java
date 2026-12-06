package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonMap_isEmpty_Test {

    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> nullKeyMap;

    private SingletonMap<String, String> normalMap;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to guarantee isolation.
        emptyMap = new SingletonMap<>();
        nullKeyMap = new SingletonMap<>(null, "v");
        normalMap = new SingletonMap<>("k", "v");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required but keeps the pattern consistent.
        emptyMap = null;
        nullKeyMap = null;
        normalMap = null;
    }

    private static Stream<Arguments> initialStateProvider() {
        return Stream.of(Arguments.of("Default constructor creates empty map", new SingletonMap<>(), true), Arguments.of("Constructor with null key is treated as empty", new SingletonMap<>(null, "v"), true), Arguments.of("Constructor with non‑null key is not empty", new SingletonMap<>("k", "v"), false));
    }

    @Test
    void emptyMapShouldBeEmpty() {
        assertTrue(emptyMap.isEmpty(), "A map created with the default constructor must be empty");
        assertEquals(0, emptyMap.size(), "Size of an empty SingletonMap must be 0");
    }

    @Test
    void nullKeyMapShouldBeEmpty() {
        assertTrue(nullKeyMap.isEmpty(), "A map constructed with a null key should be treated as empty");
        assertEquals(0, nullKeyMap.size(), "Size of a SingletonMap with a null key must be 0");
    }

    @Test
    void mapWithKeyShouldNotBeEmpty() {
        assertFalse(normalMap.isEmpty(), "A map constructed with a non‑null key must report not empty");
        assertEquals(1, normalMap.size(), "Size of a SingletonMap with a key/value must be 1");
    }

    @Test
    void afterPutTheMapIsNotEmpty() {
        // Start from an empty map, put a value and verify isEmpty changes.
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue(map.isEmpty(), "Initially the map must be empty");
        map.put("a", 1);
        assertFalse(map.isEmpty(), "After a successful put the map must not be empty");
    }

    @Test
    void afterClearTheMapIsEmptyAgain() {
        // Use a map that is initially non‑empty, clear it and verify isEmpty.
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertFalse(map.isEmpty(), "Map should not be empty before clear");
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear");
    }

    /**
     * 1. After remove operation – existing key **
     */
    @Test
    void afterRemoveExistingKeyMapBecomesEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("alpha", "valueAlpha");
        assertFalse(map.isEmpty(), "Map should not be empty after put");
        map.remove("alpha");
        // According to the contract, removal of the stored key resets the internal key.
        assertTrue(map.isEmpty(), "Map should be empty after removing its only entry");
    }

    /**
     * 2. After remove operation – non‑existent key on empty map **
     */
    @Test
    void removeNonExistentKeyOnEmptyMapLeavesItEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertTrue(map.isEmpty(), "Map starts empty");
        map.remove("ghost");
        assertTrue(map.isEmpty(), "Removing a non‑existent key must not change emptiness");
    }

    /**
     * 3. After putAll operation – non‑empty source map **
     */
    @Test
    void putAllWithNonEmptySourceMakesMapNonEmpty() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put("k1", "v1");
        source.put("k2", "v2");
        SingletonMap<String, String> map = new SingletonMap<>();
        assertTrue(map.isEmpty(), "Map starts empty");
        map.putAll(source);
        assertFalse(map.isEmpty(), "Map must be non‑empty after putAll with entries");
        assertEquals(1, map.size(), "SingletonMap always holds at most one entry");
    }

    /**
     * 4. After putAll operation – empty source map **
     */
    @Test
    void putAllWithEmptySourceLeavesMapEmpty() {
        Map<String, String> source = Collections.emptyMap();
        SingletonMap<String, String> map = new SingletonMap<>();
        assertTrue(map.isEmpty(), "Map starts empty");
        map.putAll(source);
        assertTrue(map.isEmpty(), "Map must stay empty after putAll with an empty map");
    }

    /**
     * 5. After put with null value **
     */
    @Test
    void putKeyWithNullValueIsStillNonEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertTrue(map.isEmpty(), "Map starts empty");
        map.put("nullValKey", null);
        assertFalse(map.isEmpty(), "Map must be non‑empty even if the stored value is null");
        assertEquals(1, map.size(), "Size should be 1 after putting a key with null value");
    }

    /**
     * 6. After clear then put again **
     */
    @Test
    void clearThenPutAgainResultsInNonEmptyMap() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("first", "val1");
        assertFalse(map.isEmpty(), "Map should be non‑empty after first put");
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear");
        map.put("second", "val2");
        assertFalse(map.isEmpty(), "Map should be non‑empty after second put");
        assertEquals(1, map.size(), "Size must be 1 after the second put");
    }

    /**
     * 7. After multiple puts (overwrite) **
     */
    @Test
    void multiplePutsWithSameKeyKeepsMapNonEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("dupKey", "firstVal");
        assertFalse(map.isEmpty(), "Map should be non‑empty after first put");
        assertEquals("firstVal", map.get("dupKey"));
        // overwrite
        map.put("dupKey", "secondVal");
        assertFalse(map.isEmpty(), "Map must stay non‑empty after overwriting the same key");
        assertEquals("secondVal", map.get("dupKey"), "Value should be updated to the second one");
        assertEquals(1, map.size(), "Size remains 1 for SingletonMap");
    }

    /* ----------------------------------------------------------------------
     * Additional sanity check – initial state via reflection (private field)
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("initialStateProvider")
    void initialStateVerification(String description, SingletonMap<String, String> map, boolean expected) throws Exception {
        // Directly invoke isEmpty (public) – this is the behavior under test.
        assertEquals(expected, map.isEmpty(), description);
    }
}
