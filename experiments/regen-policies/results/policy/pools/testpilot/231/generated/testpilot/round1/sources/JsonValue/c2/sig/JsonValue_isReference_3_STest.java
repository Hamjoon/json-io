package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() {
        // Create a JsonValue that represents a reference.
        JsonValue referenceValue = new JsonValue();
        // In json‑io the type "$ref" signals a reference.
        referenceValue.type = "$ref";
        // The isReference() method should return true for this case.
        assertTrue("JsonValue with type \"$ref\" should be reported as a reference", referenceValue.isReference());

        // Create a JsonValue that does NOT represent a reference.
        JsonValue normalValue = new JsonValue();
        normalValue.type = "java.util.ArrayList"; // any non‑reference type
        // The isReference() method should return false for a normal value.
        assertFalse("JsonValue with a non‑reference type should not be reported as a reference", normalValue.isReference());
    }
}
