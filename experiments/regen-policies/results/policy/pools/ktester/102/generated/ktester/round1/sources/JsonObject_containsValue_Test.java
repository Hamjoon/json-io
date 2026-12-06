package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonObject_containsValue_Test {

    /**
     * Instance used in the tests – created fresh for each test method.
     */
    private JsonObject jsonObject;

    /**
     * Helper class whose {@code equals} method always throws {@link IllegalStateException}.
     */
    private static final class BadEquals {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalStateException("BadEquals.equals invoked");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the instance reference – helps the GC and makes the intent explicit.
        jsonObject = null;
    }

    /**
     * Provides combinations of a value to search for and the expected result
     * when {@code items} is {@code null} and the map contains a single entry
     * {@code {"key":"foo"}}.
     */
    private static Stream<Arguments> itemsArrayNullProvider() {
        return Stream.of(// value, expectedResult
        // default state, null not present
        Arguments.of(null, false), // present in the map
        Arguments.of("foo", true), // absent from the map
        Arguments.of("bar", false));
    }

    @Test
    void containsValue_returnsTrue_whenValueExistsInItemsArray() {
        // Arrange – populate the internal items array.
        Object[] items = { "alpha", 42, null, new Object() };
        jsonObject.setItems(items);
        // Act & Assert
        assertTrue(jsonObject.containsValue("alpha"));
        assertTrue(jsonObject.containsValue(42));
        assertTrue(jsonObject.containsValue(null));
    }

    @Test
    void containsValue_returnsFalse_whenValueNotInItemsArray() {
        // Arrange
        jsonObject.setItems(new Object[] { "one", "two", "three" });
        // Act & Assert
        assertFalse(jsonObject.containsValue("four"));
        assertFalse(jsonObject.containsValue(99));
    }

    @Test
    void containsValue_returnsTrue_whenValueExistsInMap() {
        // Arrange – put some entries directly into the JsonObject (it
        // implements Map, delegating to its internal jsonStore).
        jsonObject.put("key1", "value1");
        jsonObject.put("key2", 12345);
        jsonObject.put("key3", null);
        // Act & Assert
        assertTrue(jsonObject.containsValue("value1"));
        assertTrue(jsonObject.containsValue(12345));
        assertTrue(jsonObject.containsValue(null));
    }

    @Test
    void containsValue_returnsFalse_whenValueNotInMap() {
        // Arrange – map contains only a single entry.
        jsonObject.put("onlyKey", "onlyValue");
        // Act & Assert
        assertFalse(jsonObject.containsValue("missing"));
        assertFalse(jsonObject.containsValue(0));
    }

    @Test
    void containsValue_handlesNullValueCorrectlyWhenMapIsEmpty() {
        // No entries at all.
        assertFalse(jsonObject.containsValue(null));
    }

    @Test
    void containsValue_handlesNullValueCorrectlyWhenItemsArrayIsEmpty() {
        // Empty items array – should still return false for null.
        jsonObject.setItems(new Object[0]);
        assertFalse(jsonObject.containsValue(null));
    }

    @Test
    void containsValue_prefersItemsArrayOverMapWhenBothPresent() {
        // Arrange – both structures contain different values.
        jsonObject.setItems(new Object[] { "arrayValue" });
        jsonObject.put("mapKey", "mapValue");
        // The method should look at the items array first and ignore the map.
        assertTrue(jsonObject.containsValue("arrayValue"));
        assertFalse(jsonObject.containsValue("mapValue"));
    }

    @ParameterizedTest(name = "containsValue({0}) → {1}")
    @MethodSource("itemsArrayNullProvider")
    void containsValue_itemsArrayNull_cases(Object value, boolean expected) {
        // Arrange – ensure items is null (default) and populate the map with {"key":"foo"}.
        jsonObject.put("key", "foo");
        // Act
        boolean actual = jsonObject.containsValue(value);
        // Assert
        assertEquals(expected, actual, () -> "Expected containsValue(" + value + ") to be " + expected);
    }

    @Test
    void containsValue_itemsArrayException_propagatesIllegalStateException() {
        // Arrange – non‑null items array so that Objects.equals will call value.equals(v).
        jsonObject.setItems(new Object[] { "any" });
        BadEquals bad = new BadEquals();
        // Act & Assert – the exception should bubble up unchanged.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> jsonObject.containsValue(bad), "Expected IllegalStateException to be propagated");
        assertEquals("BadEquals.equals invoked", ex.getMessage());
    }
}
