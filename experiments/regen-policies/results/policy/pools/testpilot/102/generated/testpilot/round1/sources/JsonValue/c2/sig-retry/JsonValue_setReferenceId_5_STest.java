package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#setReferenceId(Long)} method.
 * <p>
 * {@code JsonValue} is abstract, so we use the concrete {@code JsonString}
 * implementation for the test.
 */
public class JsonValue_setReferenceId_5_STest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Arrange: create a concrete JsonValue instance (JsonString) wrapping a simple String
        JsonValue jsonValue = new JsonString("sample");

        // Act: set a non‑null reference id
        Long expectedId = 123L;
        jsonValue.setReferenceId(expectedId);

        // Assert: the private field 'referenceId' should now contain the expected value
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        Object actualId = refIdField.get(jsonValue);
        assertEquals("Reference id should be set to the provided value", expectedId, actualId);

        // Act: set the reference id to null (clearing it)
        jsonValue.setReferenceId(null);

        // Assert: the field should now be null
        Object clearedId = refIdField.get(jsonValue);
        assertNull("Reference id should be cleared (null) after setting null", clearedId);
    }
}
