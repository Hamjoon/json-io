package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_put_17_STest {

    @Test
    public void testPut() {
        JsonObject json = new JsonObject();

        // 1. put a new key – should return null and store the value
        Object previous = json.put("alpha", 10);
        assertNull("First insertion should return null", previous);
        assertEquals("Value should be stored under the key", 10, json.get("alpha"));

        // 2. replace an existing key – should return the old value and update the map
        previous = json.put("alpha", 20);
        assertEquals("Replacing should return the previous value", 10, previous);
        assertEquals("Value should be updated to the new one", 20, json.get("alpha"));

        // 3. non‑String key – JsonObject stores the key as‑is (no conversion to String)
        previous = json.put(42, "the answer");
        assertNull("First insertion of a non‑String key should return null", previous);
        assertEquals("Key should be stored as the original non‑String key",
                     "the answer", json.get(42));
        assertNull("String representation of the key should not be present",
                   json.get("42"));

        // 4. null key – JsonObject (via LinkedHashMap) permits a null key; ensure behavior is consistent
        previous = json.put(null, "nullKey");
        assertNull("First insertion of a null key should return null", previous);
        assertEquals("Value should be stored under a null key", "nullKey", json.get(null));

        // 5. replace null key – should return the previous value
        previous = json.put(null, "newNullKey");
        assertEquals("Replacing null key should return previous value", "nullKey", previous);
        assertEquals("Null key should now map to the new value", "newNullKey", json.get(null));
    }
}
