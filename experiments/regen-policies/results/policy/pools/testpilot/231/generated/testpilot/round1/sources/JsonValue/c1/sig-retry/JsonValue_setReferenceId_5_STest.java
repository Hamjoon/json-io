package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_STest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Arrange: create a concrete JsonValue instance (JsonObject is a concrete subclass)
        JsonValue jsonValue = new JsonObject();

        // Act & Assert: set a non‑null reference id and verify the internal state
        Long expectedId = 12345L;
        jsonValue.setReferenceId(expectedId);

        // Use reflection to read the private field that stores the reference id
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        Object actual = refIdField.get(jsonValue);
        assertEquals("Reference id should be set to the value passed to setReferenceId", expectedId, actual);

        // Act & Assert: set the reference id to null and verify the field is cleared
        jsonValue.setReferenceId(null);
        Object cleared = refIdField.get(jsonValue);
        assertNull("Reference id should be null after setting null", cleared);
    }
}
