package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#setKeys(Object[])}.
 */
public class JsonObject_setKeys_8_SBTest {

    @Test
    public void testSetKeys() throws Exception {
        JsonObject obj = new JsonObject();

        // -----------------------------------------------------------------
        // 1. Passing null must throw JsonIoException with the expected message
        // -----------------------------------------------------------------
        try {
            obj.setKeys(null);
            fail("Expected JsonIoException when keys argument is null");
        } catch (JsonIoException e) {
            assertEquals("Argument 'keys' cannot be null", e.getMessage());
        }

        // -----------------------------------------------------------------
        // 2. Normal usage – keys are stored and hash is cleared (set to null)
        // -----------------------------------------------------------------
        Object[] testArray = new Object[] { "alpha", 42, true };
        obj.setKeys(testArray);

        // Verify that the internal 'keys' field now references the same array
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] storedKeys = (Object[]) keysField.get(obj);
        assertSame("The stored keys array should be the same instance passed to setKeys",
                testArray, storedKeys);

        // Verify that the internal 'hash' field has been cleared (null)
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        Object hashValue = hashField.get(obj);
        assertNull("The hash field should be cleared (null) after setKeys", hashValue);
    }
}
