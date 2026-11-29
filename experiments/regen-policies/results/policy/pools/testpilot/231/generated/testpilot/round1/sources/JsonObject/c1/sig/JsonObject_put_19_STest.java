package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_put_19_STest {

    @Test
    public void testPut() {
        JsonObject json = new JsonObject();

        // First insertion – no previous value should be returned
        Object previous = json.put("firstKey", 123);
        assertNull("First put should return null because the key was not present", previous);
        assertEquals("Value should be stored and retrievable", 123, json.get("firstKey"));

        // Overwrite existing key – should return the old value
        previous = json.put("firstKey", 456);
        assertEquals("Put should return the previous value for an existing key", 123, previous);
        assertEquals("New value should replace the old one", 456, json.get("firstKey"));

        // Insert a null value – should be allowed and return null (no previous mapping)
        previous = json.put("nullValueKey", null);
        assertNull("Putting a null value for a new key should return null", previous);
        assertTrue("The map should contain the key even if the value is null", json.containsKey("nullValueKey"));
        assertNull("Retrieving the key should yield null", json.get("nullValueKey"));

        // Overwrite a key that previously held null – should return null as the previous value
        previous = json.put("nullValueKey", "nowHasValue");
        assertNull("Previous value was null, so put should return null", previous);
        assertEquals("The new non‑null value should be stored", "nowHasValue", json.get("nullValueKey"));
    }
}
