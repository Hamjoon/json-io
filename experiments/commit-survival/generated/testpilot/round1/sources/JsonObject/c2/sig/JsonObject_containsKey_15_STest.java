package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsKey_15_STest {

    @Test
    public void testContainsKey() {
        JsonObject obj = new JsonObject();

        // Populate the JsonObject with a variety of keys
        obj.put("key1", "value1");   // String key
        obj.put(42, "answer");       // Integer key
        obj.put(null, "nullValue");  // Null key

        // Keys that should be reported as present
        assertTrue("JsonObject should contain the key \"key1\"", obj.containsKey("key1"));
        assertTrue("JsonObject should contain the numeric key 42", obj.containsKey(42));
        assertTrue("JsonObject should contain a null key", obj.containsKey(null));

        // Keys that should be reported as absent
        assertFalse("JsonObject should not contain the missing key \"missing\"", obj.containsKey("missing"));
        assertFalse("JsonObject should not contain the numeric key 43", obj.containsKey(43));
        // Different type but same textual representation – should be absent
        assertFalse("String \"42\" should not be considered the same as integer 42", obj.containsKey("42"));
    }
}
