package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_setKeys_8_SBTest {

    @Test
    public void testSetKeys() throws Exception {
        // Create a JsonObject instance
        JsonObject obj = new JsonObject();

        // ---- Normal usage: set a non‑null array and verify internal state ----
        // Pre‑populate the private 'hash' field with a dummy Integer value to ensure it gets cleared
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(obj, Integer.valueOf(123));   // dummy value matching the field type

        // Prepare a keys array
        Object[] keys = new Object[] { "alpha", 42, true };
        // Invoke setKeys
        obj.setKeys(keys);

        // Verify that the private 'keys' field now references the same array
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        assertSame("The 'keys' field should reference the array passed to setKeys()", keys, keysField.get(obj));

        // Verify that the 'hash' field has been cleared (set to null)
        assertNull("The 'hash' field must be cleared (null) after setKeys()", hashField.get(obj));

        // ---- Null argument: should throw JsonIoException with correct message ----
        try {
            obj.setKeys(null);
            fail("Expected JsonIoException when calling setKeys(null)");
        } catch (JsonIoException e) {
            assertEquals("Argument 'keys' cannot be null", e.getMessage());
        }
    }
}
