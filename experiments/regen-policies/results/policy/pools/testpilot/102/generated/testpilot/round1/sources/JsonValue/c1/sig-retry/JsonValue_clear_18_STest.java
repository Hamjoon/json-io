package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that {@link JsonValue#clear()} correctly resets the stored value and type.
 * The {@code JsonValue} class is abstract and does not expose public setters/getters for
 * the internal {@code value} and {@code type} fields, so the test uses reflection to
 * manipulate and verify those fields.
 */
public class JsonValue_clear_18_STest {

    @Test
    public void testClear() throws Exception {
        // Create a concrete instance of the abstract JsonValue class.
        JsonValue jsonValue = new JsonValue() {};

        // --------------------------------------------------------------------
        // Arrange: set the internal "value" field via reflection.
        // --------------------------------------------------------------------
        Field valueField = JsonValue.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(jsonValue, "initial value");

        // Verify that the value was set correctly.
        assertEquals("initial value", valueField.get(jsonValue));

        // --------------------------------------------------------------------
        // Act: clear the JsonValue.
        // --------------------------------------------------------------------
        jsonValue.clear();

        // --------------------------------------------------------------------
        // Assert: the stored value must be null after clear().
        // --------------------------------------------------------------------
        assertNull("Value should be null after clear()", valueField.get(jsonValue));

        // --------------------------------------------------------------------
        // Additionally, the type information should be reset.
        // The library defines a JsonType enum with an UNDEFINED constant.
        // After clear() the "type" field is expected to be null or UNDEFINED.
        // --------------------------------------------------------------------
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        Object type = typeField.get(jsonValue);
        assertTrue("Type should be null or UNDEFINED after clear()",
                type == null || "UNDEFINED".equals(type.toString()));
    }
}
