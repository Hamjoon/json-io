package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class JsonObject_getValue_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        jsonObject = null;
    }

    private static Stream<Arguments> provideBasicValues() {
        return Stream.of(// empty string
        Arguments.of("", ""), // Boolean true
        Arguments.of(Boolean.TRUE, true), // int array (identity check later)
        Arguments.of(new int[] { 1, 2, 3 }, new int[] { 1, 2, 3 }), // another JsonObject instance
        Arguments.of(new JsonObject(), new JsonObject()), // regular string
        Arguments.of("Hello World", "Hello World"));
    }

    @Test
    @DisplayName("getValue() returns null when no value has been set")
    void getValueReturnsNullWhenUnset() {
        assertNull(jsonObject.getValue(), "Expected getValue() to return null when no value has been stored");
    }

    @Test
    @DisplayName("getValue() returns the object previously set via setValue(Object)")
    void getValueReturnsPreviouslySetObject() {
        String expected = "test-value";
        jsonObject.setValue(expected);
        Object actual = jsonObject.getValue();
        assertSame(expected, actual, "getValue() should return the exact object that was stored with setValue()");
    }

    @Test
    @DisplayName("getValue() reflects the most recent value after multiple setValue calls")
    void getValueReflectsLatestValue() {
        String first = "first";
        String second = "second";
        jsonObject.setValue(first);
        assertEquals(first, jsonObject.getValue(), "Initial value should be returned after first setValue");
        jsonObject.setValue(second);
        assertEquals(second, jsonObject.getValue(), "After overwriting, getValue() should return the latest stored value");
    }

    @Test
    @DisplayName("getValue() works with null as an explicit stored value")
    void getValueHandlesExplicitNull() {
        jsonObject.setValue(null);
        assertNull(jsonObject.getValue(), "When null is explicitly stored, getValue() should return null");
    }

    @Test
    @DisplayName("getValue() does not interfere with other map entries")
    void getValueDoesNotAffectOtherEntries() {
        // Populate the JsonObject with additional keys using the Map interface
        jsonObject.put("extraKey", 42);
        jsonObject.setValue("myValue");
        assertEquals("myValue", jsonObject.getValue(), "Stored value should be retrievable");
        assertEquals(42, jsonObject.get("extraKey"), "Other entries must remain unchanged");
    }

    @ParameterizedTest(name = "{index}: setValue({0}) → getValue() = {1}")
    @MethodSource("provideBasicValues")
    @DisplayName("setValue() followed by getValue() returns the same object")
    void basicSetValueReturnsSame(Object valueToSet, Object expected) {
        jsonObject.setValue(valueToSet);
        Object actual = jsonObject.getValue();
        // For array types we need identity comparison, otherwise equals is fine.
        if (valueToSet != null && valueToSet.getClass().isArray()) {
            assertSame(valueToSet, actual, "Array instance should be returned unchanged");
        } else {
            assertEquals(expected, actual, "Returned value should match the one that was set");
        }
    }

    @Test
    @DisplayName("Direct put with the reserved VALUE key is reflected by getValue()")
    void directPutWithReservedKey() throws Exception {
        // Obtain the constant key defined in JsonValue (normally "value")
        Field valueField = JsonValue.class.getDeclaredField("VALUE");
        valueField.setAccessible(true);
        // static field, instance not needed
        Object valueKey = valueField.get(null);
        // Use the Map API to insert directly
        jsonObject.put(valueKey, "DirectPut");
        assertEquals("DirectPut", jsonObject.getValue(), "getValue() must read the entry placed directly via the reserved key");
    }

    @Test
    @DisplayName("Removing the VALUE entry makes getValue() return null")
    void removeValueKeyResultsInNull() throws Exception {
        jsonObject.setValue("toBeRemoved");
        // Retrieve the reserved key via reflection
        Field valueField = JsonValue.class.getDeclaredField("VALUE");
        valueField.setAccessible(true);
        Object valueKey = valueField.get(null);
        jsonObject.remove(valueKey);
        assertNull(jsonObject.getValue(), "After removing the VALUE entry, getValue() should return null");
    }

    @Test
    @DisplayName("clear() empties the map and getValue() returns null")
    void clearEmptiesMap() {
        jsonObject.setValue("willBeCleared");
        jsonObject.clear();
        assertNull(jsonObject.getValue(), "After clear(), the internal map is empty and getValue() must return null");
    }

    @Test
    @DisplayName("Other map modifications do not affect stored VALUE")
    void otherModificationsDoNotAffectValue() {
        jsonObject.setValue("Survives");
        jsonObject.put("other", 123);
        jsonObject.put("another", "abc");
        assertEquals("Survives", jsonObject.getValue(), "Stored VALUE must survive unrelated map changes");
    }

    @Test
    @DisplayName("Multiple setValue calls keep only the latest value")
    void multipleSetValueCallsKeepLatest() {
        jsonObject.setValue(1);
        jsonObject.setValue(2);
        jsonObject.setValue(42);
        assertEquals(42, jsonObject.getValue(), "The last setValue call should overwrite previous ones");
    }
}
