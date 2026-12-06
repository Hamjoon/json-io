package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.Objects;
import java.util.stream.Stream;

class JsonObject_containsValue_Test {

    private JsonObject jsonObject;

    /**
     * Simple class that defines equality based on an internal int value.
     */
    static final class CustomEquals {

        private final int value;

        CustomEquals(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomEquals) && ((CustomEquals) o).value == this.value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }

        @Override
        public String toString() {
            return "CustomEquals{" + value + '}';
        }
    }

    /**
     * Class whose {@code equals} method always throws a {@link RuntimeException}.
     */
    static final class ThrowingEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("equals() deliberately throws");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        jsonObject = null;
    }

    static Stream<Arguments> nonNullItemsArrayProvider() {
        return Stream.of(// items = ["a","b","c"]
        Arguments.of(new Object[] { "a", "b", "c" }, "b", true), Arguments.of(new Object[] { "a", "b", "c" }, "z", false), // items = [null, "x"]
        Arguments.of(new Object[] { null, "x" }, null, true), Arguments.of(new Object[] { null, "x" }, "x", true), // items = [] (empty)
        Arguments.of(new Object[] {}, "anything", false));
    }

    static Stream<Arguments> nullItemsArrayProvider() {
        return Stream.of(Arguments.of("k1", "val1", "val1", true), Arguments.of("k1", "val1", "absent", false), Arguments.of("k2", null, null, true), Arguments.of("k3", "onlyInStore", "onlyInItems", false));
    }

    static Stream<Arguments> duplicateItemsArrayProvider() {
        Object[] dupArray = new Object[] { "dup", "dup", "other" };
        return Stream.of(Arguments.of(dupArray, "dup", true), Arguments.of(dupArray, "missing", false));
    }

    static Stream<Arguments> numericItemsArrayProvider() {
        return Stream.of(// Integer matches Integer
        Arguments.of(5, true), // Long does NOT equal Integer 5
        Arguments.of(5L, false));
    }

    static Stream<Arguments> customEqualsProvider() {
        return Stream.of(Arguments.of(new CustomEquals(10), true), Arguments.of(new CustomEquals(30), false));
    }

    static Stream<Arguments> nanItemsProvider() {
        return Stream.of(// NaN present
        Arguments.of(true, true), // NaN absent
        Arguments.of(false, false));
    }

    @Test
    void containsValue_delegatesToJsonStore_whenItemsIsNull() {
        // Arrange – populate the internal map (jsonStore) via the public put method
        jsonObject.put("key1", "value1");
        jsonObject.put("key2", 42);
        jsonObject.put("key3", null);
        // Act & Assert
        assertTrue(jsonObject.containsValue("value1"), "Should find existing String value");
        assertTrue(jsonObject.containsValue(42), "Should find existing Integer value");
        assertTrue(jsonObject.containsValue(null), "Should find existing null value");
        assertFalse(jsonObject.containsValue("missing"), "Should not find a value that is not present");
    }

    @Test
    void containsValue_checksItemsArray_whenPresent_andIgnoresJsonStore() {
        // Arrange – set an items array that contains some values
        Object[] items = new Object[] { "alpha", 123, null };
        jsonObject.setItems(items);
        // Also put a different value into the map to verify it is ignored
        jsonObject.put("unusedKey", "beta");
        // Act & Assert – only the items array is consulted
        assertTrue(jsonObject.containsValue("alpha"), "Should find value present in items array");
        assertTrue(jsonObject.containsValue(123), "Should find numeric value present in items array");
        assertTrue(jsonObject.containsValue(null), "Should find null value present in items array");
        assertFalse(jsonObject.containsValue("beta"), "Should NOT find value that is only in jsonStore");
        assertFalse(jsonObject.containsValue("missing"), "Should not find a value that is not present anywhere");
    }

    @Test
    void containsValue_returnsFalseWhenItemsArrayIsEmpty() {
        // Arrange – set an empty items array
        jsonObject.setItems(new Object[0]);
        // Act & Assert
        assertFalse(jsonObject.containsValue("anything"), "Empty items array must yield false for any value");
    }

    @Test
    void containsValue_handlesNullArgumentWhenItemsIsNull() {
        // Arrange – map contains a null value
        jsonObject.put("k1", null);
        // Act & Assert
        assertTrue(jsonObject.containsValue(null), "Should return true when null is stored in jsonStore");
    }

    @Test
    void containsValue_handlesNullArgumentWhenItemsIsNonNull() {
        // Arrange – items array contains null
        jsonObject.setItems(new Object[] { null });
        // Act & Assert
        assertTrue(jsonObject.containsValue(null), "Should return true when null is stored in items array");
    }

    @ParameterizedTest(name = "[{index}] items={0}, search={1} → {2}")
    @MethodSource("nonNullItemsArrayProvider")
    void containsValue_withNonNullItemsArray(Object[] items, Object search, boolean expected) {
        // set the items array
        jsonObject.setItems(items);
        // also put a different value into jsonStore to verify it is ignored
        jsonObject.put("unusedKey", "shouldBeIgnored");
        assertEquals(expected, jsonObject.containsValue(search), () -> "items=" + java.util.Arrays.toString(items) + ", search=" + search);
    }

    @ParameterizedTest(name = "[{index}] jsonStore contains {1} → {2}")
    @MethodSource("nullItemsArrayProvider")
    void containsValue_delegatesToJsonStore(Object key, Object valueInStore, Object search, boolean expected) {
        // items is left null (default)
        // populate jsonStore
        jsonObject.put(key, valueInStore);
        assertEquals(expected, jsonObject.containsValue(search), () -> "search=" + search + ", storeValue=" + valueInStore);
    }

    @ParameterizedTest(name = "[{index}] items={0}, search={1} → {2}")
    @MethodSource("duplicateItemsArrayProvider")
    void containsValue_duplicateValuesInItems(Object[] items, Object search, boolean expected) {
        jsonObject.setItems(items);
        assertEquals(expected, jsonObject.containsValue(search));
    }

    @Test
    void containsValue_nullInItemsArray_precedesJsonStoreNull() {
        jsonObject.setItems(new Object[] { null, "x" });
        // also present in jsonStore
        jsonObject.put("k", null);
        assertTrue(jsonObject.containsValue(null), "Should find null in items array before checking jsonStore");
    }

    @ParameterizedTest(name = "[{index}] search={0} (type {0.getClass().getSimpleName()}) → {1}")
    @MethodSource("numericItemsArrayProvider")
    void containsValue_numericTypes(Object search, boolean expected) {
        Object[] items = new Object[] { 5, 6L, 7 };
        jsonObject.setItems(items);
        assertEquals(expected, jsonObject.containsValue(search));
    }

    @ParameterizedTest(name = "[{index}] search={0} → {1}")
    @MethodSource("customEqualsProvider")
    void containsValue_customObjectEquality(Object search, boolean expected) {
        jsonObject.setItems(new Object[] { new CustomEquals(10), new CustomEquals(20) });
        assertEquals(expected, jsonObject.containsValue(search));
    }

    @ParameterizedTest(name = "[{index}] search={0} → false")
    @ValueSource(strings = { "anything", "null" })
    void containsValue_emptyJsonStore_returnsFalse(String ignored) {
        // items stays null, jsonStore is empty
        assertFalse(jsonObject.containsValue(ignored));
    }

    @Test
    void containsValue_emptyJsonStore_nullSearchReturnsFalse() {
        assertFalse(jsonObject.containsValue(null));
    }

    @Test
    void containsValue_jsonStoreDuplicateValues() {
        jsonObject.put("a", "dupVal");
        jsonObject.put("b", "dupVal");
        assertTrue(jsonObject.containsValue("dupVal"));
    }

    @ParameterizedTest(name = "[{index}] items contain NaN={0} → {1}")
    @MethodSource("nanItemsProvider")
    void containsValue_doubleNaN(boolean includeNaN, boolean expected) {
        Object[] items = includeNaN ? new Object[] { Double.NaN, 1.0 } : new Object[] { 1.0, 2.0 };
        jsonObject.setItems(items);
        assertEquals(expected, jsonObject.containsValue(Double.NaN));
    }

    @Test
    void containsValue_throwingEquals_inItemsArray_propagatesException() {
        // non‑null items array
        jsonObject.setItems(new Object[] { "a", "b" });
        ThrowingEquals throwing = new ThrowingEquals();
        assertThrows(RuntimeException.class, () -> jsonObject.containsValue(throwing));
    }

    @Test
    void containsValue_throwingEquals_withNullElementInItemsArray_propagatesException() {
        // array contains null
        jsonObject.setItems(new Object[] { null });
        ThrowingEquals throwing = new ThrowingEquals();
        assertThrows(RuntimeException.class, () -> jsonObject.containsValue(throwing));
    }

    @Test
    void containsValue_throwingEquals_delegatesToJsonStore_propagatesException() {
        // populate jsonStore
        jsonObject.put("k1", "v1");
        ThrowingEquals throwing = new ThrowingEquals();
        assertThrows(RuntimeException.class, () -> jsonObject.containsValue(throwing));
    }

    @Test
    void containsValue_throwingEquals_emptyJsonStore_propagatesException() {
        // items == null, jsonStore empty
        ThrowingEquals throwing = new ThrowingEquals();
        assertThrows(RuntimeException.class, () -> jsonObject.containsValue(throwing));
    }
}
