package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.CALLS_REAL_METHODS;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_STest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Create a mock of the abstract JsonValue that calls real methods.
        JsonValue jsonValue = Mockito.mock(JsonValue.class, CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // Verify that a non‑null reference id is stored correctly.
        // -----------------------------------------------------------------
        Long expectedId = 123L;
        jsonValue.setReferenceId(expectedId);

        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        assertEquals("Reference id should be set to the supplied value",
                     expectedId, refIdField.get(jsonValue));

        // -----------------------------------------------------------------
        // Verify that passing null clears the stored reference id.
        // -----------------------------------------------------------------
        jsonValue.setReferenceId(null);
        assertNull("Reference id should be cleared when null is supplied",
                   refIdField.get(jsonValue));
    }
}
