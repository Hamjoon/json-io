package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_isReference_3_SBTest {

    @Test
    public void testIsReference() throws Exception {
        // Create a JsonValue with no refId – should not be a reference
        JsonValue noRef = new JsonValue();
        assertFalse("JsonValue with null refId must not be a reference", noRef.isReference());

        // Use reflection to inject a non‑null refId
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(noRef, "someId");

        // Now isReference() must return true
        assertTrue("JsonValue with non‑null refId must be a reference", noRef.isReference());

        // Reset refId to null and verify again
        refIdField.set(noRef, null);
        assertFalse("JsonValue with refId reset to null must not be a reference", noRef.isReference());
    }
}
