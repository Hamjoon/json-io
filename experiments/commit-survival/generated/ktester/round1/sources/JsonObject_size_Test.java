package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonObject_size_Test {

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// 1. No ITEMS key, empty map → size 0
        Arguments.of("No ITEMS key and empty internal map", new JsonObject(), 0), // 2. No ITEMS key, three map entries → size 3
        Arguments.of("No ITEMS key, three regular map entries", withEntries(new JsonObject(), new Object[][] { { "k1", 1 }, { "k2", 2 }, { "k3", 3 } }), 3), // 3. ITEMS key present, jsonArray == null → size 0
        Arguments.of("ITEMS key present but jsonArray is null", withItemsKeyAndArray(new JsonObject(), null), 0), // 4. ITEMS key present, jsonArray length 2 → size 2
        Arguments.of("ITEMS key present with non‑null array of length 2", withItemsKeyAndArray(new JsonObject(), new Object[] { "a", "b" }), 2), // 5. ITEMS key present, empty jsonArray → size 0
        Arguments.of("ITEMS key present with empty array (length 0)", withItemsKeyAndArray(new JsonObject(), new Object[0]), 0), // 6. ITEMS key present, array length 5, plus map entries → size 5 (array wins)
        Arguments.of("ITEMS key present, array length 5, map also contains entries", withItemsKeyAndArray(withEntries(new JsonObject(), new Object[][] { { "x", 1 }, { "y", 2 }, { "z", 3 } }), new Object[] { "a", "b", "c", "d", "e" }), 5));
    }

    private static Stream<Arguments> mapEdgeCasesProvider() {
        return Stream.of(// Null key and null value counted as entries
        Arguments.of("Map without ITEMS key, contains a null key and a null value", withEntries(new JsonObject(), new Object[][] { { null, "value" }, { "key", null } }), 2), // Large map (1000 entries)
        Arguments.of("Map without ITEMS key, 1000 entries added", populateLargeMap(new JsonObject(), 1000), 1000));
    }

    private static Stream<Arguments> arrayEdgeCasesProvider() {
        return Stream.of(// Array length 3, all elements null
        Arguments.of("Array length 3, all elements are null", withItemsKeyAndArray(new JsonObject(), new Object[] { null, null, null }), 3), // Initially non‑null array length 4, then setJsonArray(null) → size 0
        Arguments.of("Array initially length 4, then replaced with null", replaceArrayAfterCreation(new JsonObject(), new Object[] { 1, 2, 3, 4 }, null), 0), // Large array length 2000
        Arguments.of("Large array of length 2000", withItemsKeyAndArray(new JsonObject(), new Object[2000]), 2000));
    }

    /**
     * Adds a collection of key/value pairs to the given JsonObject.
     */
    private static JsonObject withEntries(JsonObject json, Object[][] entries) {
        for (Object[] pair : entries) {
            json.put(pair[0], pair[1]);
        }
        return json;
    }

    /**
     * Puts the special ITEMS key (if not already added by setJsonArray) and sets the array.
     */
    private static JsonObject withItemsKeyAndArray(JsonObject json, Object[] array) {
        // The public API setJsonArray registers the ITEMS key internally.
        json.setJsonArray(array);
        return json;
    }

    /**
     * Populates a JsonObject with a large number of entries (no ITEMS key).
     */
    private static JsonObject populateLargeMap(JsonObject json, int count) {
        for (int i = 0; i < count; i++) {
            json.put("k" + i, i);
        }
        return json;
    }

    /**
     * Creates a JsonObject, sets an initial array, then replaces it with another array (or null).
     */
    private static JsonObject replaceArrayAfterCreation(JsonObject json, Object[] first, Object[] second) {
        json.setJsonArray(first);
        // second may be null
        json.setJsonArray(second);
        return json;
    }

    /**
     * An empty JsonObject should report size {@code 0}.
     */
    @Test
    void emptyObjectHasSizeZero() {
        JsonObject json = new JsonObject();
        assertEquals(0, json.size(), "Empty JsonObject must have size 0");
    }

    /**
     * When entries are added via {@code put}, the size reflects the number of entries.
     */
    @Test
    void mapEntriesIncreaseSize() {
        JsonObject json = new JsonObject();
        json.put("first", 1);
        json.put("second", 2);
        json.put("third", 3);
        assertEquals(3, json.size(), "Size must equal number of map entries");
    }

    /**
     * When a JSON array is supplied, {@code size()} returns the array length.
     */
    @Test
    void jsonArraySizeIsArrayLength() {
        JsonObject json = new JsonObject();
        Object[] array = new Object[] { "alpha", "beta", "gamma", "delta" };
        // registers the array under the internal ITEMS key
        json.setJsonArray(array);
        assertEquals(array.length, json.size(), "Size must equal the length of the JSON array");
    }

    /**
     * A JSON array that is {@code null} should be treated as an empty array (size 0).
     */
    @Test
    void nullJsonArrayReportsSizeZero() {
        JsonObject json = new JsonObject();
        // still registers the ITEMS key but with a null value
        json.setJsonArray(null);
        assertEquals(0, json.size(), "When the JSON array is null, size() should return 0");
    }

    /**
     * Mixing map entries and a JSON array – the array takes precedence for size calculation.
     */
    @Test
    void arrayTakesPrecedenceOverMapEntries() {
        JsonObject json = new JsonObject();
        // add regular map entries
        json.put("a", 1);
        json.put("b", 2);
        // now turn the object into an array representation
        Object[] array = new Object[] { "x", "y" };
        json.setJsonArray(array);
        // According to the implementation, when the ITEM key is present,
        // size() must ignore the map and return the array length.
        assertEquals(array.length, json.size(), "When the object represents an array, map entries must be ignored for size()");
    }

    /**
     * Branch‑coverage cases for size().
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("branchCoverageProvider")
    void size_branchCoverage(String description, JsonObject json, int expected) {
        assertEquals(expected, json.size(), "Branch‑coverage case failed: " + description);
    }

    /**
     * Edge‑case tests for map‑only behaviour.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mapEdgeCasesProvider")
    void size_mapEdgeCases(String description, JsonObject json, int expected) {
        assertEquals(expected, json.size(), "Map edge‑case failed: " + description);
    }

    /**
     * Edge‑case tests for array‑only behaviour.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("arrayEdgeCasesProvider")
    void size_arrayEdgeCases(String description, JsonObject json, int expected) {
        assertEquals(expected, json.size(), "Array edge‑case failed: " + description);
    }
}