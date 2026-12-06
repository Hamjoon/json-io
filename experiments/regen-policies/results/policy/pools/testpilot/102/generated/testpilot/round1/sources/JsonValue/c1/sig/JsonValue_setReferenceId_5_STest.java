package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_STest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Create a JsonValue instance (using the no‑arg constructor)
        JsonValue jsonValue = new JsonValue();

        // Set a non‑null reference id and verify the private field is updated
        Long expectedId = 123L;
        jsonValue.setReferenceId(expectedId);

        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        Object actualId = refIdField.get(jsonValue);
        assertEquals("Reference id should be set to the supplied value", expectedId, actualId);

        // Set the reference id to null and verify the field is cleared
        jsonValue.setReferenceId(null);
        Object clearedId = refIdField.get(jsonValue);
        assertNull("Reference id should be null after setting null", clearedId);
    }
}
