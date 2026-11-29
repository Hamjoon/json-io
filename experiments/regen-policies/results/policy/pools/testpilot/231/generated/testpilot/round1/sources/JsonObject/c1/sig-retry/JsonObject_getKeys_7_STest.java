package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonObject_getKeys_7_STest {

    @Test
    public void testGetKeys() {
        // Arrange: create a JsonObject and populate it with known keys
        JsonObject obj = new JsonObject();
        obj.put("alpha", 1);
        obj.put("beta", "two");
        obj.put("gamma", false);

        // Act: retrieve the keys array using the Map API (JsonObject extends Map)
        Object[] keys = obj.keySet().toArray();

        // Assert: basic sanity checks
        assertNotNull("The returned keys array should not be null", keys);
        assertEquals("The keys array should contain exactly three elements", 3, keys.length);

        // Assert: the array contains the expected keys (order is not guaranteed)
        assertThat("The keys array should contain all expected keys",
                keys, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));
    }
}
