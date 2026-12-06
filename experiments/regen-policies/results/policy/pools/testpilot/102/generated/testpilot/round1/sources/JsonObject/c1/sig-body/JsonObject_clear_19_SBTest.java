package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class JsonObject_clear_19_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange – create a JsonObject and populate it
        JsonObject json = new JsonObject();
        json.put("one", 1);
        json.put("two", "two");
        json.put("three", true);

        // Verify the object is populated
        assertEquals(3, json.size());

        // Use reflection to obtain the internal fields that clear() manipulates
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);

        // Pre‑condition checks – the internal structures should be non‑null and populated
        Map<?,?> jsonStoreBefore = (Map<?,?>) jsonStoreField.get(json);
        assertNotNull("jsonStore should be non‑null before clear()", jsonStoreBefore);
        assertFalse("jsonStore should contain entries before clear()", jsonStoreBefore.isEmpty());
        assertNotNull("items should be non‑null before clear()", itemsField.get(json));
        assertNotNull("keys should be non‑null before clear()", keysField.get(json));
        assertNotNull("hash should be non‑null before clear()", hashField.get(json));

        // Act – invoke clear()
        json.clear();

        // Assert – the JsonObject reports being empty
        assertEquals("JsonObject size should be 0 after clear()", 0, json.size());

        // Assert – internal jsonStore is cleared but still non‑null
        Map<?,?> jsonStoreAfter = (Map<?,?>) jsonStoreField.get(json);
        assertNotNull("jsonStore should remain non‑null after clear()", jsonStoreAfter);
        assertTrue("jsonStore should be empty after clear()", jsonStoreAfter.isEmpty());

        // Assert – items, keys, and hash have been nulled out
        assertNull("items should be null after clear()", itemsField.get(json));
        assertNull("keys should be null after clear()", keysField.get(json));
        assertNull("hash should be null after clear()", hashField.get(json));
    }
}
