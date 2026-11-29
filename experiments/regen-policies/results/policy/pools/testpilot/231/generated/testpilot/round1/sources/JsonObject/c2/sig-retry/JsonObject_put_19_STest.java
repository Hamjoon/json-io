package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_put_19_STest {

    @Test
    public void testPut() {
        JsonObject json = new JsonObject();

        // Initially empty
        assertTrue(json.isEmpty());

        // Put a new key/value pair – should return null and store the entry
        Object previous = json.put("name", "Alice");
        assertNull(previous);
        assertEquals("Alice", json.get("name"));
        assertEquals(1, json.size());

        // Put another new key/value pair
        previous = json.put("age", 30);
        assertNull(previous);
        assertEquals(30, json.get("age"));
        assertEquals(2, json.size());

        // Replace an existing key – should return the old value
        previous = json.put("name", "Bob");
        assertEquals("Alice", previous);
        assertEquals("Bob", json.get("name"));
        assertEquals(2, json.size());

        // Put a null value – old value should be returned, new value should be null
        previous = json.put("age", null);
        assertEquals(30, previous);
        assertTrue(json.containsKey("age"));
        assertNull(json.get("age"));
        assertEquals(2, json.size());

        // Putting a null key – JsonObject permits null keys, behaves like a Map
        previous = json.put(null, "nullKey");
        assertNull(previous); // no previous mapping for null key
        assertTrue(json.containsKey(null));
        assertEquals("nullKey", json.get(null));
        assertEquals(3, json.size());

        // Replacing the null key value
        previous = json.put(null, "newNullKey");
        assertEquals("nullKey", previous);
        assertEquals("newNullKey", json.get(null));
        assertEquals(3, json.size());
    }
}
