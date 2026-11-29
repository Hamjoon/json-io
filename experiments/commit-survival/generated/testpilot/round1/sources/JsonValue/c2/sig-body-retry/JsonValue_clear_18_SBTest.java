package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#clear()} method.
 */
public class JsonValue_clear_18_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a concrete JsonValue (JsonObject) and set its internal state to non‑default values.
        JsonValue jsonValue = new JsonObject();

        // Use reflection to set the private fields declared in JsonValue.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.setInt(jsonValue, 42);

        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        javaTypeField.set(jsonValue, String.class);

        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, 123L);

        // Verify the fields were set correctly (sanity check).
        assertEquals(42, idField.getInt(jsonValue));
        assertEquals(String.class, javaTypeField.get(jsonValue));
        assertEquals(123L, refIdField.get(jsonValue));

        // Act: clear the JsonValue.
        jsonValue.clear();

        // Assert: the fields have been reset to their default values.
        assertEquals(-1, idField.getInt(jsonValue));
        assertNull(javaTypeField.get(jsonValue));
        assertNull(refIdField.get(jsonValue));
    }
}
