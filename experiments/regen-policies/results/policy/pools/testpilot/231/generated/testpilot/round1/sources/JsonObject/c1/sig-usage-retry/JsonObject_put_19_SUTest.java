package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_put_19_SUTest {

    @Test
    public void testPut() {
        // Create a fresh JsonObject instance
        JsonObject json = new JsonObject();

        // 1. Put a new key/value pair – should return null (no previous value)
        Object previous = json.put("firstKey", 100);
        assertNull("Putting a new key should return null", previous);
        assertEquals("Value should be stored and retrievable", 100, json.get("firstKey"));

        // 2. Replace the existing key – should return the old value
        previous = json.put("firstKey", 200);
        assertEquals("Replacing an existing key should return the old value", 100, previous);
        assertEquals("New value should replace the old one", 200, json.get("firstKey"));

        // 3. Add a second key/value pair
        json.put("secondKey", "testString");
        assertEquals("Second key should be stored correctly", "testString", json.get("secondKey"));

        // 4. Verify the overall size of the JsonObject
        assertEquals("JsonObject should contain exactly two entries", 2, json.size());

        // 5. Verify behavior when using a null key.
        // JsonObject (like a HashMap) accepts null keys, so we check that the value is stored correctly.
        json.put(null, "nullKeyValue");
        assertEquals("Value for null key should be stored and retrievable", "nullKeyValue", json.get(null));
        assertEquals("JsonObject size should now be three after adding null key", 3, json.size());
    }
}
