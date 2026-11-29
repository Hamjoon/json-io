package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setKeys_8_SBTest {

    @Test
    public void testSetKeys() {
        // Arrange – create a JsonObject and a non‑null key array
        JsonObject obj = new JsonObject();
        Object[] newKeys = new Object[] {"first", "second"};

        // Act – set the keys
        obj.setKeys(newKeys);

        // Assert – the internal 'keys' field now references the supplied array
        // and the cached 'hash' field has been cleared (set to null)
        try {
            java.lang.reflect.Field keysField = JsonObject.class.getDeclaredField("keys");
            keysField.setAccessible(true);
            Object[] storedKeys = (Object[]) keysField.get(obj);
            assertSame("The stored keys array should be the same instance passed to setKeys", newKeys, storedKeys);

            java.lang.reflect.Field hashField = JsonObject.class.getDeclaredField("hash");
            hashField.setAccessible(true);
            Object hashValue = hashField.get(obj);
            assertNull("The hash cache should be cleared (null) after setKeys", hashValue);
        } catch (Exception e) {
            fail("Reflection on JsonObject failed: " + e);
        }

        // Act & Assert – passing a null array must throw JsonIoException with the expected message
        try {
            obj.setKeys(null);
            fail("Expected JsonIoException when calling setKeys with null");
        } catch (JsonIoException e) {
            assertEquals("Argument 'keys' cannot be null", e.getMessage());
        }
    }
}
