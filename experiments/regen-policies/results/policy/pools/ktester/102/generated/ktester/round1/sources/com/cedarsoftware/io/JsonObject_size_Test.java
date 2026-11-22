package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Array;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonObject_size_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        jsonObject = null;
    }

    /**
     * Provides test data for the "size with items array" group.
     * Each argument consists of:
     *   - the array to set as items,
     *   - optional map entries to add (to verify precedence),
     *   - the expected size.
     */
    private static Stream<Arguments> itemsArrayProvider() {
        return Stream.of(// Empty array → size 0
        Arguments.of(new Object[0], Collections.emptyMap(), 0), // Array of length 3 → size 3 (map entries ignored)
        Arguments.of(new Object[] { "x", "y", "z" }, Map.of("ignored", 1, "alsoIgnored", 2), 3), // Array length 2, map contains 5 entries → size must be 2 (array wins)
        Arguments.of(new Object[] { "a", "b" }, Map.of("k1", 1, "k2", 2, "k3", 3, "k4", 4, "k5", 5), 2), // Array length 4 with all null elements → size 4
        Arguments.of(new Object[] { null, null, null, null }, Collections.emptyMap(), 4), // Single‑element array → size 1
        Arguments.of(new Object[] { "onlyOne" }, Collections.emptyMap(), 1));
    }

    @Test
    void size_returnsZeroWhenEmptyAndNoArraySet() {
        assertEquals(0, jsonObject.size(), "A newly created JsonObject with no items should have size 0");
    }

    @Test
    void size_reflectsNumberOfMapEntriesWhenItemsIsNull() {
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);
        jsonObject.put("third", 3);
        assertEquals(3, jsonObject.size(), "size() should return the number of entries stored in the internal map when items is null");
    }

    @Test
    void size_returnsArrayLengthWhenItemsIsSet() {
        Object[] array = new Object[] { "a", "b", "c", "d" };
        jsonObject.setItems(array);
        // Even if we add map entries, size() must prefer the array length
        jsonObject.put("extra", "value");
        assertEquals(array.length, jsonObject.size(), "When items is non‑null, size() must return the array length regardless of map contents");
    }

    @Test
    void size_handlesEmptyArrayCorrectly() {
        jsonObject.setItems(new Object[0]);
        assertEquals(0, jsonObject.size(), "An empty array should result in size() returning 0");
    }

    @Test
    void size_isConsistentWithIsEmptyAndHasValue() {
        // Initially empty
        assertTrue(jsonObject.isEmpty());
        assertFalse(jsonObject.hasValue());
        // Set a single value using the special VALUE key (internal constant)
        // The constant is defined in JsonValue; we can obtain it via reflection safely
        // but the test requirement forbids accessing private fields. Instead we use
        // the public API: setValue() and then check hasValue().
        jsonObject.setValue("single");
        // After setting a value, JsonObject reports size 1 via its internal logic
        assertEquals(1, jsonObject.size());
        assertFalse(jsonObject.isEmpty());
        assertTrue(jsonObject.hasValue());
    }

    @ParameterizedTest(name = "[{index}] items length={0.length}")
    @MethodSource("itemsArrayProvider")
    void size_withItemsArray_variousScenarios(Object[] items, Map<Object, Object> extraMap, int expected) {
        // Set the items array
        jsonObject.setItems(items);
        // Populate jsonStore if extra entries are supplied – they must be ignored when items != null
        extraMap.forEach(jsonObject::put);
        assertEquals(expected, jsonObject.size(), "size() should return the length of the items array, ignoring map contents when items is non‑null");
    }

    @Test
    void size_withJsonStoreEmpty_returnsZero() {
        // items is null by default; jsonStore is empty
        assertEquals(0, jsonObject.size(), "When items is null and the map is empty, size() must be 0");
    }

    @Test
    void size_withJsonStoreTwoEntries_returnsTwo() {
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        assertEquals(2, jsonObject.size(), "When items is null and two entries are added via put(), size() must be 2");
    }

    @Test
    void size_withJsonStoreContainingNullKeyAndNullValue() {
        jsonObject.put(null, "nonNullValue");
        jsonObject.put("nonNullKey", null);
        assertEquals(2, jsonObject.size(), "Map entries with null key or null value still count toward size()");
    }

    @Test
    void size_afterPutAllFiveEntries() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        source.put("d", 4);
        source.put("e", 5);
        jsonObject.putAll(source);
        assertEquals(5, jsonObject.size(), "size() must reflect the number of entries added via putAll()");
    }

    @Test
    void size_afterRemovingTwoOfThreeEntries() {
        jsonObject.put("one", 1);
        jsonObject.put("two", 2);
        jsonObject.put("three", 3);
        jsonObject.remove("one");
        jsonObject.remove("two");
        assertEquals(1, jsonObject.size(), "After removing two entries, size() should report the remaining map size");
    }

    @Test
    void size_afterClearingBothArrayAndMap() {
        // Populate map
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        jsonObject.put("k3", "v3");
        jsonObject.put("k4", "v4");
        jsonObject.put("k5", "v5");
        // Populate items array
        jsonObject.setItems(new Object[] { "x", "y", "z" });
        // Clear should reset both structures
        jsonObject.clear();
        assertNull(jsonObject.getItems(), "After clear(), items should be null");
        assertEquals(0, jsonObject.size(), "After clear(), size() must be 0");
        assertTrue(jsonObject.isEmpty(), "After clear(), JsonObject should be empty");
    }

    @Test
    void size_afterResettingItemsToNullFallsBackToMap() {
        // First set a non‑empty items array
        jsonObject.setItems(new Object[] { "a", "b" });
        // Reset items to null (public API)
        jsonObject.setItems(null);
        // Add three map entries
        jsonObject.put("one", 1);
        jsonObject.put("two", 2);
        jsonObject.put("three", 3);
        assertEquals(3, jsonObject.size(), "When items is reset to null, size() must reflect the map size");
    }
}