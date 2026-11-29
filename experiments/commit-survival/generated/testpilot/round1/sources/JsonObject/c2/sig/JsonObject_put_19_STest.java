package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_put_19_STest {

    @Test
    public void testPut() {
        JsonObject jo = new JsonObject();

        // initially empty
        assertTrue("JsonObject should be empty initially", jo.isEmpty());

        // put a new key/value pair – should return null (no previous value)
        Object previous = jo.put("firstKey", 123);
        assertNull("Putting a new key should return null", previous);
        assertEquals("Value for 'firstKey' should be 123", 123, jo.get("firstKey"));

        // put another new key/value pair
        previous = jo.put("secondKey", "abc");
        assertNull("Putting another new key should return null", previous);
        assertEquals("Value for 'secondKey' should be \"abc\"", "abc", jo.get("secondKey"));

        // replace the value for an existing key – should return the old value
        previous = jo.put("firstKey", 456);
        assertEquals("Replacing existing key should return old value", 123, previous);
        assertEquals("New value for 'firstKey' should be 456", 456, jo.get("firstKey"));

        // size should remain the same after a replacement
        assertEquals("Size should be 2 after replacement", 2, jo.size());

        // handling of a null key – JsonObject may allow it or throw NPE; both behaviours are acceptable
        try {
            jo.put(null, "nullValue");
            assertEquals("If null key is allowed, value should be stored", "nullValue", jo.get(null));
        } catch (NullPointerException e) {
            // Expected for implementations that disallow null keys
        }
    }
}
