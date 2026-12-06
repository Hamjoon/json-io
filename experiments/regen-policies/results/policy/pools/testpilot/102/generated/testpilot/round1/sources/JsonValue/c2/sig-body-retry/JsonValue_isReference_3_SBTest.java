package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test that the {@link JsonValue#isReference()} method correctly reflects the
 * state of the internal {@code refId} field.  Because {@code JsonValue} is
 * abstract we use {@link JsonObject}, a concrete subclass, for the test
 * instance.
 */
public class JsonValue_isReference_3_SBTest {

    @Test
    public void testIsReference() throws Exception {
        // Create a concrete JsonValue (JsonObject) with no refId – should not be a reference
        JsonValue noRef = new JsonObject();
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
