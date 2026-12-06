package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_setItems_6_SBTest {

    @Test
    public void testSetItems() throws Exception {
        JsonObject jsonObject = new JsonObject();

        // 1. Verify that passing a null array throws the expected exception
        try {
            jsonObject.setItems(null);
            fail("Expected JsonIoException to be thrown for null argument");
        } catch (JsonIoException e) {
            assertEquals("Argument array cannot be null", e.getMessage());
        }

        // 2. Verify that a non‑null array is stored correctly and that the cached hash is cleared
        Object[] sampleArray = new Object[] {"alpha", 42, Boolean.TRUE};
        jsonObject.setItems(sampleArray);

        // Use reflection to inspect the private 'items' field
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] storedArray = (Object[]) itemsField.get(jsonObject);
        assertSame("The stored items array should be the same instance passed to setItems", sampleArray, storedArray);

        // Use reflection to inspect the private 'hash' field (should be cleared to null)
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        Object hashValue = hashField.get(jsonObject);
        assertNull("The hash field should be cleared (null) after setItems", hashValue);
    }
}
