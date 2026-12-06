package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#isReference()} method.
 */
public class JsonValue_isReference_3_SBTest {

    @Test
    public void testIsReference() throws Exception {
        // Create a JsonValue with no reference id – should not be a reference.
        JsonValue jsonValue = new JsonValue();
        assertFalse("JsonValue without refId should not be a reference", jsonValue.isReference());

        // Use reflection to inject a non‑null refId into the JsonValue instance.
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, "myRefId");

        // Now the JsonValue should report that it is a reference.
        assertTrue("JsonValue with non‑null refId should be a reference", jsonValue.isReference());
    }
}
