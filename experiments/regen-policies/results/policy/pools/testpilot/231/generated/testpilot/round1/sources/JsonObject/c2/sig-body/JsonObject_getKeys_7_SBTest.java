package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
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

        // Act: retrieve the keys array
        Object[] keys = json.getKeys();

        // Assert: the array should contain exactly the inserted keys in insertion order
        assertNotNull("getKeys() should not return null", keys);
        assertEquals("Unexpected number of keys returned", 3, keys.length);
        assertArrayEquals("Keys array does not match expected order",
                new Object[] { "alpha", "beta", "gamma" }, keys);
    }
}
