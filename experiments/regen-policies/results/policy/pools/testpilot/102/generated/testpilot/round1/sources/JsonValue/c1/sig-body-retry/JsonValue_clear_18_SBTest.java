package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_clear_18_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange – create a concrete JsonValue (anonymous subclass) and give it non‑default state
        JsonValue jsonValue = new JsonValue() {
            // JsonValue has an abstract write(...) method; a no‑op implementation is sufficient for the test.
            @Override
            public void write(JsonWriter writer, JsonWriterContext context) {
                // no‑op
            }
        };

        // Access the private fields that clear() is supposed to reset
        Field idField = JsonValue.class.getDeclaredField("id");
        Field typeField = JsonValue.class.getDeclaredField("type");
        Field refIdField = JsonValue.class.getDeclaredField("refId");

        idField.setAccessible(true);
        typeField.setAccessible(true);
        refIdField.setAccessible(true);

        // Give the instance a non‑default state
        idField.setInt(jsonValue, 42);
        typeField.set(jsonValue, "someType");
        refIdField.set(jsonValue, Integer.valueOf(99));

        // Sanity check – ensure the fields were set correctly
        assertEquals(42, idField.getInt(jsonValue));
        assertEquals("someType", typeField.get(jsonValue));
        assertEquals(Integer.valueOf(99), refIdField.get(jsonValue));

        // Act – clear the JsonValue
        jsonValue.clear();

        // Assert – fields are reset to their default values
        assertEquals(-1, idField.getInt(jsonValue));
        assertNull(typeField.get(jsonValue));
        assertNull(refIdField.get(jsonValue));
    }
}
