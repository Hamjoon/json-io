package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class JsonObject_put_17_SUTest {

    @Test
    public void testPut() {
        // Create a fresh JsonObject (it behaves like a Map)
        JsonObject json = new JsonObject();

        // 1. Put a new entry – should return null (no previous value)
        Object previous = json.put("key1", 100);
        assertNull("First put should return null", previous);
        assertEquals("Value should be stored", 100, json.get("key1"));

        // 2. Replace the existing entry – should return the old value
        previous = json.put("key1", 200);
        assertEquals("Second put should return previous value", 100, previous);
        assertEquals("Value should be updated", 200, json.get("key1"));

        // 3. JsonObject accepts non‑String keys without converting them to String.
        //    Therefore we must retrieve using the same key type.
        previous = json.put(42, "answer");
        assertNull("Putting a new non‑String key should return null", previous);
        assertEquals("Non‑String key should be stored as the original key",
                     "answer", json.get(42));

        // 4. Overwrite the non‑String key – verify previous value is returned
        previous = json.put(42, "new answer");
        assertEquals("Previous value for non‑String key should be returned", "answer", previous);
        assertEquals("Value for non‑String key should be updated",
                     "new answer", json.get(42));

        // 5. Verify that the internal size reflects all distinct keys
        //    Keys are: "key1", 42, "nullValue"
        assertEquals("JsonObject should contain exactly three distinct keys", 3, json.size());

        // 6. Ensure that null values are allowed and correctly stored
        previous = json.put("nullValue", null);
        assertNull("Putting a new key with null value should return null", previous);
        assertTrue("The map should contain the key with a null value", json.containsKey("nullValue"));
        assertNull("The stored value should be null", json.get("nullValue"));
    }
}
