package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonObject_setKeys_8_STest {

    @Test
    public void testSetKeysWithNonNullArray() throws Exception {
        // Arrange – create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Act – set a non‑null array of keys
        Object[] newKeys = new Object[] { "alpha", 42, null };
        jsonObject.setKeys(newKeys);

        // Assert – the internal 'keys' field must contain exactly the supplied array
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] storedKeys = (Object[]) keysField.get(jsonObject);
        assertArrayEquals(
                "The keys stored in JsonObject should match the array passed to setKeys",
                newKeys,
                storedKeys);
    }

    @Test
    public void testSetKeysWithNullThrowsException() {
        // Arrange – create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Act & Assert – setting null should throw JsonIoException
        try {
            jsonObject.setKeys(null);
            fail("Expected JsonIoException to be thrown when keys argument is null");
        } catch (JsonIoException e) {
            // Expected path – verify the message (optional)
            assertTrue(e.getMessage().contains("Argument 'keys' cannot be null"));
        }
    }
}
