package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Test that {@link JsonValue#clear()} correctly nulls the internal {@code value}
 * and {@code type} fields.  Because {@code JsonValue} is abstract we create a
 * minimal concrete subclass that simply forwards the constructor and provides a
 * no‑op implementation of the abstract {@code write(JsonWriter)} method.
 */
public class JsonValue_clear_18_STest {

    /** Minimal concrete implementation of the abstract {@code JsonValue}. */
    private static final class ConcreteJsonValue extends JsonValue {
        ConcreteJsonValue(Object v) {
            super(v);
        }

        // The only abstract method in JsonValue (as of json‑io 4.x) is write().
        // A no‑op implementation is sufficient for the purpose of this test.
        @Override
        public void write(JsonWriter writer) {
            // no‑op
        }
    }

    @Test
    public void testClear() throws Exception {
        // Arrange: create a JsonValue with a non‑null value using the concrete subclass
        JsonValue jsonValue = new ConcreteJsonValue("initial");

        // Verify the internal 'value' field is set before clear()
        Field valueField = JsonValue.class.getDeclaredField("value");
        valueField.setAccessible(true);
        assertEquals("initial", valueField.get(jsonValue));

        // Verify the internal 'type' field is set (it should be String.class)
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        assertEquals(String.class, typeField.get(jsonValue));

        // Act: clear the JsonValue
        jsonValue.clear();

        // Assert: after clear() both fields must be null
        assertNull("value should be null after clear()", valueField.get(jsonValue));
        assertNull("type should be null after clear()", typeField.get(jsonValue));
    }
}
