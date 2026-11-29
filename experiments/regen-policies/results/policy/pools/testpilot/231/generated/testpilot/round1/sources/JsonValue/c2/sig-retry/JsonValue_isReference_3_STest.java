package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() {
        // Create a JsonValue that represents a reference.
        // In json‑io a JsonReference instance signals a reference.
        JsonValue referenceValue = new JsonReference();
        assertTrue("JsonReference should be reported as a reference",
                referenceValue.isReference());

        // Create a JsonValue that does NOT represent a reference.
        // Any concrete JsonValue subclass other than JsonReference is non‑reference.
        JsonValue normalValue = new JsonObject();
        assertFalse("JsonObject should not be reported as a reference",
                normalValue.isReference());
    }
}
