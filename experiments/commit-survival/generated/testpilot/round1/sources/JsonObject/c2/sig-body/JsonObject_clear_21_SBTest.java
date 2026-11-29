package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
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

        // Use reflection to set the private 'hash' field to a non‑null value
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(obj, "dummyHashValue");
        assertNotNull(hashField.get(obj));

        // Use reflection to obtain the private 'jsonStore' field (a Map)
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonStore = (Map<String, Object>) jsonStoreField.get(obj);
        // Ensure jsonStore is not null before clear
        assertNotNull(jsonStore);
        // It may be empty initially; we don't rely on its contents, only that clear empties it

        // Act: clear the JsonObject
        obj.clear();

        // Assert: the JsonObject is empty
        assertTrue("JsonObject should be empty after clear()", obj.isEmpty());

        // Assert: the internal jsonStore map is empty
        assertTrue("jsonStore should be empty after clear()", jsonStore.isEmpty());

        // Assert: the hash field has been reset to null
        assertNull("hash field should be null after clear()", hashField.get(obj));
    }
}
