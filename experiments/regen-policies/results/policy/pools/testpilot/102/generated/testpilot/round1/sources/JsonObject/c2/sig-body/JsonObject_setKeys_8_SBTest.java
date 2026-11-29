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
        // Pre‑populate the private 'hash' field with a dummy value to ensure it gets cleared
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(obj, "dummyHash");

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

        // ---- Non‑array argument via reflection: should throw JsonIoException ----
        // Use reflection to bypass compile‑time type checking and pass a non‑array object.
        java.lang.reflect.Method setKeysMethod = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
        setKeysMethod.setAccessible(true);
        try {
            // Pass a plain String wrapped as an Object (not an array)
            setKeysMethod.invoke(obj, new Object[] { "notAnArray" });
            fail("Expected JsonIoException when invoking setKeys with a non‑array argument via reflection");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // The underlying method throws JsonIoException, which is wrapped in InvocationTargetException
            Throwable cause = ite.getCause();
            assertTrue("Expected cause to be JsonIoException", cause instanceof JsonIoException);
            assertTrue("Exception message should mention 'must be an array'",
                    cause.getMessage().contains("Argument 'keys' must be an array"));
        }
    }
}
