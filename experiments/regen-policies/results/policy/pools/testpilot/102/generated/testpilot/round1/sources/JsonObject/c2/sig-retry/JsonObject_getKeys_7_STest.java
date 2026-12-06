package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonObject_getKeys_7_STest {

    @Test
    public void testGetKeys() {
        // Arrange: create a JsonObject and populate it with a known order of keys
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", "two");
        jsonObject.put("gamma", true);

        // Act: retrieve the keys using the public API that actually returns the keys.
        // JsonObject does not implement a getKeys() method that returns an array,
        // but it does expose its key set via keySet().
        Object[] keys = jsonObject.keySet().toArray();

        // Assert: the returned array is not null, has the correct size, and preserves insertion order
        assertNotNull("Keys array should not be null", keys);
        assertEquals("Keys array should contain three elements", 3, keys.length);
        assertArrayEquals("Keys should be returned in insertion order",
                new Object[] { "alpha", "beta", "gamma" }, keys);

        // Additionally verify that each element is a String
        for (Object key : keys) {
            assertTrue("Each key should be a String", key instanceof String);
        }
    }
}
