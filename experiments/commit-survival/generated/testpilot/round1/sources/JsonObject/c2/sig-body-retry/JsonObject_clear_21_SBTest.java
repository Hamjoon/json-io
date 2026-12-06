package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class JsonObject_clear_21_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a JsonObject and populate it
        JsonObject obj = new JsonObject();
        obj.put("alpha", 123);
        obj.put("beta", "test");

        // Verify that the object is populated
        assertEquals(2, obj.size());
        assertEquals(123, obj.get("alpha"));
        assertEquals("test", obj.get("beta"));

        // Use reflection to set the private 'hash' field to a non‑null value.
        // The field type is Integer (or int), so we must assign an Integer, not a String.
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(obj, Integer.valueOf(999));
        assertNotNull(hashField.get(obj));

        // Use reflection to obtain the private 'jsonStore' field (a Map).
        // If it is null we initialise it so that we can later verify it is cleared.
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonStore = (Map<String, Object>) jsonStoreField.get(obj);
        if (jsonStore == null) {
            jsonStore = new HashMap<>();
            jsonStoreField.set(obj, jsonStore);
        }
        // Populate the map with the same entries that were added to the JsonObject.
        jsonStore.put("alpha", 123);
        jsonStore.put("beta", "test");

        // Ensure jsonStore is not null before clear
        assertNotNull(jsonStore);
        assertEquals(2, jsonStore.size());

        // Act: clear the JsonObject
        obj.clear();

        // Assert: the JsonObject is empty
        assertTrue("JsonObject should be empty after clear()", obj.isEmpty());

        // Assert: the internal jsonStore map is empty
        assertTrue("jsonStore should be empty after clear()", jsonStore.isEmpty());

        // Assert: the hash field has been reset to null (or zero for primitive int)
        Object hashValue = hashField.get(obj);
        if (hashField.getType().isPrimitive()) {
            // primitive int defaults to 0
            assertEquals("hash field should be reset to 0 after clear()", 0, ((Number) hashValue).intValue());
        } else {
            assertNull("hash field should be null after clear()", hashValue);
        }
    }
}
