package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class JsonObject_clear_21_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a JsonObject and populate it
        JsonObject obj = new JsonObject();
        obj.put("key1", 123);
        obj.put("key2", "value");
        assertEquals("pre‑condition: object should contain two entries", 2, obj.size());

        // Act: clear the JsonObject
        obj.clear();

        // Assert: the map view is empty
        assertEquals("after clear the size should be zero", 0, obj.size());
        assertNull("after clear get should return null for previous keys", obj.get("key1"));
        assertNull("after clear get should return null for previous keys", obj.get("key2"));

        // Assert: internal jsonStore is cleared
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        Object jsonStore = jsonStoreField.get(obj);
        // jsonStore is expected to implement a size() method (e.g., a Map)
        Method sizeMethod = jsonStore.getClass().getMethod("size");
        int jsonStoreSize = (int) sizeMethod.invoke(jsonStore);
        assertEquals("jsonStore should be empty after clear", 0, jsonStoreSize);

        // Assert: internal hash field is set to null
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        Object hash = hashField.get(obj);
        assertNull("hash should be null after clear", hash);
    }
}
