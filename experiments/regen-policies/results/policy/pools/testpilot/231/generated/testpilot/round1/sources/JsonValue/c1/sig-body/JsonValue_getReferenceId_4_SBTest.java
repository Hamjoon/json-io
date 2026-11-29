package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getReferenceId()}.
 */
public class JsonValue_getReferenceId_4_SBTest {

    @Test
    public void testGetReferenceId() throws Exception {
        // Create an instance of JsonValue (uses the default constructor)
        JsonValue jsonValue = new JsonValue();

        // Access the private 'refId' field via reflection
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);

        // 1. Verify that a non‑null reference id is returned correctly
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);
        Long actualId = jsonValue.getReferenceId();
        assertEquals("The returned reference id should match the value set via reflection.", expectedId, actualId);

        // 2. Verify that a null reference id is handled correctly
        refIdField.set(jsonValue, null);
        assertNull("The returned reference id should be null when the internal field is null.", jsonValue.getReferenceId());
    }
}
