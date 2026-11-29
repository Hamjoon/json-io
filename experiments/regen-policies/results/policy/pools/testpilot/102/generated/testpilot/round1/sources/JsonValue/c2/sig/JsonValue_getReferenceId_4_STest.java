package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getReferenceId_4_STest {

    @Test
    public void testGetReferenceId() {
        // Create a JsonValue instance using the default constructor.
        JsonValue jsonValue = new JsonValue();

        // Initially the reference id should be null.
        assertNull("Reference id should be null when not set", jsonValue.getReferenceId());

        // Set a reference id directly (the field is package‑private/public in the library).
        Long expectedId = 9876543210L;
        jsonValue.referenceId = expectedId;

        // Verify that getReferenceId returns the value that was set.
        assertEquals("Reference id should match the value that was set", expectedId, jsonValue.getReferenceId());

        // Change the reference id to another value and verify again.
        Long anotherId = 42L;
        jsonValue.referenceId = anotherId;
        assertEquals("Reference id should reflect the updated value", anotherId, jsonValue.getReferenceId());
    }
}
