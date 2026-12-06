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

        // Act: set a non‑null reference id
        Long firstId = 123L;
        jsonValue.setReferenceId(firstId);

        // Assert: the private field that stores the reference id now holds the expected value
        Field refField = JsonValue.class.getDeclaredField("referenceId");
        refField.setAccessible(true);
        Object stored = refField.get(jsonValue);
        assertEquals("Reference id should be set to the value passed to setReferenceId", firstId, stored);

        // Act: set the reference id to null (clearing it)
        jsonValue.setReferenceId(null);

        // Assert: the field is now null
        stored = refField.get(jsonValue);
        assertNull("Reference id should be cleared when setReferenceId(null) is called", stored);
    }
}
