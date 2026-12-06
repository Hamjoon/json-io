package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getReferenceId()}.
 */
public class JsonValue_getReferenceId_4_STest {

    @Test
    public void testGetReferenceId() throws Exception {
        // Create an instance of JsonValue using the no‑arg constructor (may be private)
        JsonValue jsonValue = (JsonValue) JsonValue.class.getDeclaredConstructor().newInstance();

        // Verify the default state returns null
        assertNull("Reference id should be null before it is set", jsonValue.getReferenceId());

        // Use reflection to set the private 'referenceId' field
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);

        // Verify that getReferenceId returns the value we set
        assertEquals("Reference id should match the value set via reflection", expectedId, jsonValue.getReferenceId());
    }
}
