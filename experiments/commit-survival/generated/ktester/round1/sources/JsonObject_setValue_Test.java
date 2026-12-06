package com.cedarsoftware.io;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_setValue_Test {

    /**
     * The object under test – a fresh instance for every test method.
     */
    private JsonObject jsonObject;

    /**
     * Simple POJO used for the custom‑object test case.
     */
    private static class Dummy {

        private final String name;

        Dummy(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Dummy)) return false;
            Dummy dummy = (Dummy) o;
            return Objects.equals(name, dummy.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    /**
     * Helper container for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final Object value;
        final boolean isArray;
        final boolean isCollection;
        final boolean isMap;
        // -1 means length not applicable
        final int expectedLength;

        ArgumentsHolder(Object value, boolean isArray, boolean isCollection, boolean isMap, int expectedLength) {
            this.value = value;
            this.isArray = isArray;
            this.isCollection = isCollection;
            this.isMap = isMap;
            this.expectedLength = expectedLength;
        }

        @Override
        public String toString() {
            return value == null ? "null" : value.getClass().getSimpleName();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /**
     * Parameter source for primitive wrapper, array, collection and map cases.
     */
    private static Stream<ArgumentsHolder> valueProvider() {
        return Stream.of(
                new ArgumentsHolder(Integer.valueOf(42), false, false, false, -1),
                new ArgumentsHolder(new int[]{1, 2, 3}, true, false, false, 3),
                new ArgumentsHolder(List.of("a", "b"), false, true, false, 2),
                new ArgumentsHolder(Collections.singletonMap("k", "v"), false, false, true, 1)
        );
    }

    @Test
    void setValue_storesObjectAndIsRetrievable() {
        String expected = "hello world";
        jsonObject.setValue(expected);
        assertEquals(expected, jsonObject.getValue(), "getValue() should return the object passed to setValue()");
        assertTrue(jsonObject.hasValue(), "hasValue() must be true after setValue() with a non‑null argument");
        assertEquals(1, jsonObject.size(), "JsonObject should contain a single entry after setValue()");
        assertTrue(jsonObject.containsKey(JsonValue.VALUE), "The map must contain the special VALUE key");
        assertEquals(expected, jsonObject.get(JsonValue.VALUE), "The entry stored under VALUE must be the object supplied to setValue()");
    }

    @Test
    void setValue_overwritesPreviousValue() {
        String first = "first";
        String second = "second";
        jsonObject.setValue(first);
        assertEquals(first, jsonObject.getValue());
        jsonObject.setValue(second);
        assertEquals(second, jsonObject.getValue(), "The second call to setValue() must replace the previous value");
        assertEquals(1, jsonObject.size(), "Overwriting the value must not increase the map size");
        assertEquals(second, jsonObject.get(JsonValue.VALUE));
    }

    @Test
    void setValue_withNullClearsValueButKeepsEntry() {
        jsonObject.setValue(null);
        assertNull(jsonObject.getValue(), "getValue() should return null after setValue(null)");
        assertTrue(jsonObject.hasValue(), "hasValue() is defined to be true even when the stored value is null");
        assertEquals(1, jsonObject.size(), "The map must still contain the VALUE entry after setting null");
        assertTrue(jsonObject.containsKey(JsonValue.VALUE));
        assertNull(jsonObject.get(JsonValue.VALUE));
    }

    @Test
    void setValue_withVariousObjectTypes() {
        jsonObject.setValue(42);
        assertEquals(42, jsonObject.getValue());

        jsonObject.setValue(Boolean.TRUE);
        assertEquals(Boolean.TRUE, jsonObject.getValue());

        Dummy dummy = new Dummy("test");
        jsonObject.setValue(dummy);
        assertSame(dummy, jsonObject.getValue(), "The exact object instance supplied must be returned by getValue()");
    }

    @ParameterizedTest(name = "[{index}] value type = {0}")
    @MethodSource("valueProvider")
    void setValue_variousTypes(ArgumentsHolder holder) {
        jsonObject.setValue(holder.value);
        assertEquals(holder.value, jsonObject.getValue(), "Stored value must be returned unchanged by getValue()");
        assertEquals(holder.isArray, jsonObject.isArray(), "isArray() mismatch for value: " + holder.value);
        assertEquals(holder.isCollection, jsonObject.isCollection(), "isCollection() mismatch for value: " + holder.value);
        assertEquals(holder.isMap, jsonObject.isMap(), "isMap() mismatch for value: " + holder.value);
        if (holder.expectedLength >= 0) {
            assertEquals(holder.expectedLength, jsonObject.getLength(), "getLength() should report the correct size for " + holder.value);
        }
    }

    @Test
    void setValue_emptyArrayHandling() {
        Object[] empty = new Object[0];
        jsonObject.setValue(empty);
        assertSame(empty, jsonObject.getValue(), "Empty array instance must be preserved");
        assertTrue(jsonObject.isArray(), "isArray() must be true for empty array");
        assertEquals(0, jsonObject.getLength(), "Length of empty array must be 0");
        assertTrue(jsonObject.hasValue(), "hasValue() should be true even for empty array");
    }

    @Test
    void setValue_emptyCollectionHandling() {
        List<String> emptyList = Collections.emptyList();
        jsonObject.setValue(emptyList);
        assertSame(emptyList, jsonObject.getValue(), "Empty collection instance must be preserved");
        assertTrue(jsonObject.isCollection(), "isCollection() must be true for empty collection");
        assertEquals(0, jsonObject.getLength(), "Length of empty collection must be 0");
        assertTrue(jsonObject.hasValue(), "hasValue() should be true for empty collection");
    }

    @Test
    void setValue_emptyMapHandling() {
        Map<String, String> emptyMap = Collections.emptyMap();
        jsonObject.setValue(emptyMap);
        assertSame(emptyMap, jsonObject.getValue(), "Empty map instance must be preserved");
        assertTrue(jsonObject.isMap(), "isMap() must be true for empty map");
        assertEquals(0, jsonObject.getLength(), "Length of empty map must be 0");
        assertTrue(jsonObject.hasValue(), "hasValue() should be true for empty map");
    }

    @Test
    void setValue_multiDimensionalArrayHandling() {
        int[][] matrix = {{1, 2}, {3, 4, 5}};
        jsonObject.setValue(matrix);
        assertSame(matrix, jsonObject.getValue(), "Multi‑dimensional array instance must be preserved");
        assertTrue(jsonObject.isArray(), "isArray() must be true for multi‑dimensional array");
        assertEquals(2, jsonObject.getLength(), "getLength() for a multi‑dimensional array should report the outer dimension size");
    }

    @Test
    void setValue_preserveExistingEntries() {
        jsonObject.put("extra", 99);
        assertEquals(1, jsonObject.size(), "Pre‑condition: one extra entry present");
        jsonObject.setValue("newValue");
        assertEquals(2, jsonObject.size(), "Map size must be 2 after adding VALUE");
        assertEquals("newValue", jsonObject.get(JsonValue.VALUE));
        assertEquals(99, jsonObject.get("extra"));
    }

    @Test
    void setValue_selfReferentialJsonObject() {
        jsonObject.setValue(jsonObject);
        assertSame(jsonObject, jsonObject.getValue(), "Self‑reference must be stored unchanged");
        assertTrue(jsonObject.hasValue(), "hasValue() should be true for self‑reference");
    }

    @Test
    void setValue_customMapImplementation() {
        TreeMap<String, Integer> treeMap = new TreeMap<>() {{
            put("a", 1);
            put("b", 2);
        }};
        jsonObject.setValue(treeMap);
        assertSame(treeMap, jsonObject.getValue(), "Custom Map instance must be preserved");
        assertTrue(jsonObject.isMap(), "isMap() must be true for TreeMap");
        assertEquals(2, jsonObject.getLength(), "getLength() must reflect number of entries in the map");
    }

    @Test
    void setValue_repeatedIdenticalReferenceDoesNotChangeSize() {
        String repeat = "repeat";
        jsonObject.setValue(repeat);
        assertEquals(1, jsonObject.size(), "Size should be 1 after first setValue");
        jsonObject.setValue(repeat);
        assertEquals(1, jsonObject.size(), "Size must remain 1 after setting the same reference again");
        assertEquals(repeat, jsonObject.getValue(), "Value must still be the original reference");
    }

    @Test
    void setValue_noExceptionOnUnsupportedKeyScenario() {
        assertDoesNotThrow(() -> jsonObject.setValue("any"));
    }

    @Test
    void setValue_interactionWithInternalPutLogic_keyCollision() {
        jsonObject.setValue("first");
        assertEquals("first", jsonObject.get(JsonValue.VALUE));
        jsonObject.setValue("second");
        assertEquals("second", jsonObject.get(JsonValue.VALUE));
        assertEquals(1, jsonObject.size(), "Map size must stay at 1 after overwriting the VALUE entry");
    }
}