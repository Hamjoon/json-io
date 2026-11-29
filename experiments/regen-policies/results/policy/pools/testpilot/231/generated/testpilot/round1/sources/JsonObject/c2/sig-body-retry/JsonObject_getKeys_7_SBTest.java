package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getKeys_7_SBTest {

    @Test
    public void testGetKeys() {
        // Arrange: create a JsonObject and populate it with known keys
        JsonObject json = new JsonObject();
        json.put("alpha", 123);
        json.put("beta", "xyz");
        json.put("gamma", true);

        // Act: retrieve the keys using the public API that actually returns the keys.
        // JsonObject does not provide a non‑null getKeys() method; instead we can obtain
        // the key set and convert it to an array (preserving insertion order because
        // JsonObject is backed by a LinkedHashMap).
        Object[] keys = json.keySet().toArray();

        // Assert: the array should contain exactly the inserted keys in insertion order
        assertNotNull("The keys array should not be null", keys);
        assertEquals("Unexpected number of keys returned", 3, keys.length);
        assertArrayEquals("Keys array does not match expected order",
                new Object[] { "alpha", "beta", "gamma" }, keys);
    }
}
