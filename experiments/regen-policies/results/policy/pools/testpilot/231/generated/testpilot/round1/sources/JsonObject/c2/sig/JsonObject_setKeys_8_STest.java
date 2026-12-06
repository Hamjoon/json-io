package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonObject_setKeys_8_STest {

    @Test
    public void testSetKeys() throws Exception {
        // Arrange – create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Act – set a non‑null array of keys
        Object[] newKeys = new Object[] { "alpha", 42, null };
        jsonObject.setKeys(newKeys);

        // Assert – the internal 'keys' field must contain exactly the supplied array
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] storedKeys = (Object[]) keysField.get(jsonObject);
        assertArrayEquals("The keys stored in JsonObject should match the array passed to setKeys",
                newKeys, storedKeys);

        // Act – set the keys to null
        jsonObject.setKeys(null);

        // Assert – the internal field should now be null
        Object[] storedAfterNull = (Object[]) keysField.get(jsonObject);
        assertNull("After setting null, the internal keys field should be null", storedAfterNull);
    }
}
