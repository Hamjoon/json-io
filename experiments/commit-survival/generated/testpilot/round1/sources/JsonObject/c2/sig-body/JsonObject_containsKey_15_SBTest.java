package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsKey_15_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a JsonObject and populate it with known keys
        JsonObject json = new JsonObject();
        json.put("first", 123);
        json.put("second", "value");
        json.put("third", true);

        // Act & Assert: verify that containsKey returns true for existing keys
        assertTrue("JsonObject should contain key 'first'", json.containsKey("first"));
        assertTrue("JsonObject should contain key 'second'", json.containsKey("second"));
        assertTrue("JsonObject should contain key 'third'", json.containsKey("third"));

        // Act & Assert: verify that containsKey returns false for a missing key
        assertFalse("JsonObject should not contain key 'missing'", json.containsKey("missing"));

        // Additional edge case: null key (behaviour depends on underlying map;
        // JsonObject should delegate to the map, so we test the delegated result)
        json.put(null, "nullKey");
        assertTrue("JsonObject should contain a null key after insertion", json.containsKey(null));
    }
}
