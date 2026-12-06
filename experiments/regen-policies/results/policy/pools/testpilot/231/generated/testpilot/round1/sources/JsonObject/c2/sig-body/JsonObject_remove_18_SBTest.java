package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_remove_18_SBTest {

    @Test
    public void testRemove() throws Exception {
        // Arrange: create a JsonObject and populate it with two entries
        JsonObject json = new JsonObject();
        json.put("key1", "value1");
        json.put("key2", 42);

        // Pre‑condition checks
        assertEquals("value1", json.get("key1"));
        assertEquals(42, json.get("key2"));

        // Act: remove one of the keys
        Object removed = json.remove("key1");

        // Assert: the returned value is correct and the key is no longer present
        assertEquals("value1", removed);
        assertNull(json.get("key1"));
        // The other entry must remain untouched
        assertEquals(42, json.get("key2"));

        // Verify that the internal hash cache has been cleared (set to null) after removal
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        Object hashValue = hashField.get(json);
        assertNull("Internal hash field should be null after remove()", hashValue);
    }
}
