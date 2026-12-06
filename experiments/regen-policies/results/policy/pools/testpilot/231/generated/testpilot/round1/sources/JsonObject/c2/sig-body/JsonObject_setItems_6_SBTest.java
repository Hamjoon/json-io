package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class JsonObject_setItems_6_SBTest {

    @Test
    public void testSetItems() {
        JsonObject jsonObject = new JsonObject();

        // 1. Verify that a null argument causes the expected exception.
        try {
            jsonObject.setItems(null);
            fail("Expected JsonIoException when passing null array");
        } catch (JsonIoException e) {
            assertEquals("Argument array cannot be null", e.getMessage());
        }

        // 2. Verify that a non‑null array is stored correctly and that the cached hash is cleared.
        Object[] testArray = new Object[] {"alpha", 42, true};
        jsonObject.setItems(testArray);

        try {
            // Access the private 'items' field.
            Field itemsField = JsonObject.class.getDeclaredField("items");
            itemsField.setAccessible(true);
            Object[] storedArray = (Object[]) itemsField.get(jsonObject);
            assertSame("The stored items array should be the same instance passed to setItems", testArray, storedArray);

            // Access the private 'hash' field.
            Field hashField = JsonObject.class.getDeclaredField("hash");
            hashField.setAccessible(true);
            Object hashValue = hashField.get(jsonObject);
            assertNull("The hash field should be cleared (null) after setItems", hashValue);
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            fail("Reflection failed while verifying internal state: " + ex);
        }
    }
}
