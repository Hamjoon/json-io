package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link JsonObject#setValue(Object)}.
 */
public class JsonObject_setValue_10_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange: create a JsonObject and give it a non‑null hash value
        JsonObject jsonObject = new JsonObject();

        // The 'hash' field in JsonObject is an Integer, not a String.
        // Use an Integer value to avoid IllegalArgumentException.
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(jsonObject, Integer.valueOf(12345));

        // Act: set a new value
        String newValue = "myTestValue";
        jsonObject.setValue(newValue);

        // Assert: the internal jsonStore contains the VALUE key with the new value
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonStore = (Map<String, Object>) storeField.get(jsonObject);
        assertEquals("The VALUE entry should be the object passed to setValue()", newValue, jsonStore.get(JsonObject.VALUE));

        // Assert: the hash field has been cleared (set to null)
        assertNull("The hash field must be cleared after setValue()", hashField.get(jsonObject));
    }
}
