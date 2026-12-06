package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link JsonValue#clear()} method.
 * The test verifies that the internal state fields {@code id}, {@code type},
 * and {@code refId} are reset to their default values after invoking {@code clear()}.
 */
public class JsonValue_clear_18_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a concrete JsonValue instance via an anonymous subclass
        // and force its internal fields to non‑default values.
        JsonValue jsonValue = new JsonValue() {
            @Override
            public void write(JsonWriter writer) throws IOException {
                // No‑op implementation for testing purposes.
            }
        };

        // Use reflection to set the package‑private fields.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.setInt(jsonValue, 42);

        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(jsonValue, "someType");

        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, Integer.valueOf(99));

        // Pre‑condition checks to ensure the fields were set correctly.
        assertEquals(42, idField.getInt(jsonValue));
        assertEquals("someType", typeField.get(jsonValue));
        assertEquals(Integer.valueOf(99), refIdField.get(jsonValue));

        // Act: clear the JsonValue.
        jsonValue.clear();

        // Assert: the fields have been reset to their default values.
        assertEquals(-1, idField.getInt(jsonValue));
        assertNull(typeField.get(jsonValue));
        assertNull(refIdField.get(jsonValue));
    }
}
