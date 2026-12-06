package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setKeys_8_SBTest {

    @Test
    public void testSetKeys() {
        // Arrange
        JsonObject jsonObject = new JsonObject();
        Object[] keys = new Object[] { "first", "second" };

        // Act – set a non‑null key array
        jsonObject.setKeys(keys);

        // Assert – internal state reflects the change
        try {
            java.lang.reflect.Field keysField = JsonObject.class.getDeclaredField("keys");
            keysField.setAccessible(true);
            assertSame("The keys field should reference the supplied array", keys, keysField.get(jsonObject));

            java.lang.reflect.Field hashField = JsonObject.class.getDeclaredField("hash");
            hashField.setAccessible(true);
            assertNull("The hash field should be cleared (null) after setKeys", hashField.get(jsonObject));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying internal state: " + e);
        }

        // Act & Assert – passing null must throw JsonIoException with the correct message
        try {
            jsonObject.setKeys(null);
            fail("Expected JsonIoException when keys argument is null");
        } catch (JsonIoException e) {
            assertEquals("Argument 'keys' cannot be null", e.getMessage());
        }
    }
}
