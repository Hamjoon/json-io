package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.Assert.*;

public class JsonObject_put_19_SBUTest {

    @Test
    public void testPut() throws Exception {
        // Create a JsonObject instance (default constructor is available in the library)
        JsonObject jsonObject = new JsonObject();

        // Pre‑populate the object so we have something to replace
        jsonObject.put("key1", "oldValue");
        jsonObject.put("key2", 42);

        // Manually set the private cached hash field to a non‑null value.
        // The field name in the source is "hash".
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(jsonObject, Integer.valueOf(999));

        // ---- Exercise the method under test ----
        // Replace an existing entry – should return the previous value.
        Object previous = jsonObject.put("key1", "newValue");

        // Insert a brand‑new entry – should return null.
        Object previousForNewKey = jsonObject.put("newKey", "newEntry");

        // ---- Verify behavior ----
        // 1. The returned value for the replaced key is the old value.
        assertEquals("oldValue", previous);

        // 2. The returned value for a brand‑new key is null.
        assertNull(previousForNewKey);

        // 3. The map now contains the new value for the replaced key.
        assertEquals("newValue", jsonObject.get("key1"));

        // 4. The new key/value pair is present.
        assertEquals("newEntry", jsonObject.get("newKey"));

        // 5. The cached hash must have been cleared (set to null) by the put method.
        Object hashAfterPut = hashField.get(jsonObject);
        assertNull("hash field should be cleared after put()", hashAfterPut);
    }
}
