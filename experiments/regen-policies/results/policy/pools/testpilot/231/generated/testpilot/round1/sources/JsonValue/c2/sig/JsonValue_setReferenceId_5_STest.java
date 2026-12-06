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
        // Arrange: create a JsonValue instance (default constructor assumed)
        JsonValue jsonValue = new JsonValue();

        // Act & Assert: set a non‑null reference id and verify the internal field is updated
        Long expectedId = 123L;
        jsonValue.setReferenceId(expectedId);

        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        assertEquals("Reference id should be set to the supplied value", expectedId, refIdField.get(jsonValue));

        // Act & Assert: set a null reference id and verify the internal field is cleared
        jsonValue.setReferenceId(null);
        assertNull("Reference id should be cleared when null is supplied", refIdField.get(jsonValue));
    }
}
