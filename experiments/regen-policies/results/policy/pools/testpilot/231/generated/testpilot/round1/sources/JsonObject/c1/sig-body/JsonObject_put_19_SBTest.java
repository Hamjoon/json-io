package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_put_19_SBTest {

    @Test
    public void testPut() {
        // Create a fresh JsonObject instance
        JsonObject json = new JsonObject();

        // 1. Inserting a new key should return null (no previous value)
        Object previous = json.put("firstKey", "firstValue");
        assertNull("Putting a new key should return null", previous);
        assertEquals("The value should be stored and retrievable", "firstValue", json.get("firstKey"));

        // 2. Updating an existing key should return the old value
        previous = json.put("firstKey", "secondValue");
        assertEquals("Putting an existing key should return the previous value", "firstValue", previous);
        assertEquals("The value should be updated to the new one", "secondValue", json.get("firstKey"));

        // 3. Adding a second distinct key works independently
        previous = json.put(42, 100);
        assertNull("A different key should also return null on first insertion", previous);
        assertEquals("The integer key should map to its value", 100, json.get(42));

        // 4. Null values are allowed and should be stored correctly
        previous = json.put("nullValueKey", null);
        assertNull("First insertion of a key with null value returns null", previous);
        assertTrue("The map should contain the key even if the value is null", json.containsKey("nullValueKey"));
        assertNull("Retrieving the key should yield null", json.get("nullValueKey"));
    }
}
