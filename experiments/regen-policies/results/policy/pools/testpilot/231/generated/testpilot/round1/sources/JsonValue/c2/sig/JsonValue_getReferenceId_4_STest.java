package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getReferenceId_4_STest {

    @Test
    public void testGetReferenceId() {
        // Create a JsonValue instance with no reference id set.
        JsonValue jsonValue = new JsonValue();
        // The default reference id should be null.
        assertNull("Reference id should be null when not set", jsonValue.getReferenceId());

        // Assign a reference id directly (the field is package‑private/public in the library).
        Long expectedId = 42L;
        jsonValue.referenceId = expectedId;

        // Verify that getReferenceId returns the value we set.
        assertEquals("Reference id should match the value that was set", expectedId, jsonValue.getReferenceId());
    }
}
