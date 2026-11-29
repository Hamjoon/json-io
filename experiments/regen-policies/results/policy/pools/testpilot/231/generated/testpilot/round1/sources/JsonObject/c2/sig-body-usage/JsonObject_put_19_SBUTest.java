package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_put_19_SBUTest {

    @Test
    public void testPut() {
        // Create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // First insertion – no previous value should exist
        Object previous = jsonObject.put("key1", "value1");
        assertNull("First put should return null because the key was not present", previous);
        assertEquals("value1", jsonObject.get("key1"));

        // Second insertion with the same key – should return the old value
        previous = jsonObject.put("key1", "value2");
        assertEquals("Second put should return the previous value associated with the key", "value1", previous);
        assertEquals("value2", jsonObject.get("key1"));

        // Insert a different key – also should return null
        previous = jsonObject.put(42, 100);
        assertNull("Putting a new key should return null", previous);
        assertEquals(100, jsonObject.get(42));

        // Verify that the internal map contains exactly the two entries we added
        assertEquals(2, jsonObject.size());
        assertTrue(jsonObject.containsKey("key1"));
        assertTrue(jsonObject.containsKey(42));
    }
}
