package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

/**
 * Tests for {@link JsonObject#getKeys()}.
 */
public class JsonObject_getKeys_7_STest {

    @Test
    public void testGetKeys() {
        // Arrange: create a JsonObject and populate it with several entries.
        JsonObject json = new JsonObject();
        json.put("first", 10);
        json.put("second", "value");
        json.put("third", true);

        // Act: retrieve the keys.
        Object[] keys = json.getKeys();

        // Assert: the result is non‑null, has the expected size, and contains exactly the inserted keys.
        assertNotNull("The returned key array should not be null", keys);
        assertEquals("The key array should contain three elements", 3, keys.length);
        // Convert to a list for easier Hamcrest matching.
        assertThat("The key array should contain all inserted keys, in any order",
                Arrays.asList(keys),
                Matchers.containsInAnyOrder("first", "second", "third"));
    }
}
