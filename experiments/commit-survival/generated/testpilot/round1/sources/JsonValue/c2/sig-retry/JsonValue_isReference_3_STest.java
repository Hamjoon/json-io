package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() {
        // JsonReference is the concrete JsonValue implementation that represents a reference.
        JsonValue referenceValue = new JsonReference("ref");
        assertTrue("Expected isReference() to be true for a reference JsonValue",
                referenceValue.isReference());

        // JsonString (or any other non‑reference concrete JsonValue) should not be a reference.
        JsonValue normalValue = new JsonString("normal");
        assertFalse("Expected isReference() to be false for a non‑reference JsonValue",
                normalValue.isReference());
    }
}
