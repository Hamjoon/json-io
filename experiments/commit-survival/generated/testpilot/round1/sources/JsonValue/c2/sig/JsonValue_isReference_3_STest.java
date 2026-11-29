package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() {
        // A JsonValue that is marked as a reference should return true
        JsonValue referenceValue = new JsonValue("ref", true);
        assertTrue("Expected isReference() to be true for a reference JsonValue", referenceValue.isReference());

        // A JsonValue that is not a reference should return false
        JsonValue normalValue = new JsonValue("normal", false);
        assertFalse("Expected isReference() to be false for a non‑reference JsonValue", normalValue.isReference());
    }
}
