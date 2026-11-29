package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonObject_put_17_SUTest {

    @Test
    public void testPut() {
        // Create a fresh JsonObject (it behaves like a Map)
        JsonObject json = new JsonObject();

        // 1. Adding a new key should return null and increase the size
        Object previous = json.put("firstName", "John");
        assertNull("Putting a new key should return null", previous);
        assertEquals("Size should be 1 after first put", 1, json.size());
        assertEquals("Value should be stored correctly", "John", json.get("firstName"));

        // 2. Adding another new key
        previous = json.put("age", 30);
        assertNull("Putting another new key should return null", previous);
        assertEquals("Size should be 2 after second put", 2, json.size());
        assertEquals("Value should be stored correctly", 30, json.get("age"));

        // 3. Updating an existing key should return the old value
        previous = json.put("firstName", "Jane");
        assertEquals("Updating an existing key should return the old value", "John", previous);
        assertEquals("Size must stay the same after update", 2, json.size());
        assertEquals("New value should replace the old one", "Jane", json.get("firstName"));

        // 4. Putting a null value should be allowed and replace the existing entry
        previous = json.put("age", null);
        assertEquals("Previous value should be returned when setting null", 30, previous);
        assertTrue("Map should contain the key even if the value is null", json.containsKey("age"));
        assertNull("The value for the key should now be null", json.get("age"));

        // 5. Putting a null key – JsonObject (as a Map) allows null keys.
        //    Verify that the entry is stored and the size is updated.
        previous = json.put(null, "value");
        assertNull("Putting a new null key should return null", previous);
        assertTrue("Map should contain the null key", json.containsKey(null));
        assertEquals("The value for the null key should be stored correctly", "value", json.get(null));
        assertEquals("Size should increase after adding a null key", 3, json.size());
    }
}
