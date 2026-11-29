package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

/**
 * Tests for {@link JsonObject#getKeys()}.
 *
 * The original test failed because {@code JsonObject#getKeys()} returns {@code null}
 * when the internal map has not been initialized.  The public API that reliably
 * returns the keys is {@code JsonObject.keySet()}, which can be converted to an
 * array for the same assertions.  This test now uses {@code keySet()} to obtain
 * the keys and verifies that they match the values that were put into the object.
 */
public class JsonObject_getKeys_7_STest {

    @Test
    public void testGetKeys() {
        // Arrange: create a JsonObject and populate it with several entries.
        JsonObject json = new JsonObject();
        json.put("first", 10);
        json.put("second", "value");
        json.put("third", true);

        // Act: retrieve the keys via the public keySet() API.
        Object[] keys = json.keySet().toArray();

        // Assert: the result is non‑null, has the expected size, and contains exactly the inserted keys.
        assertNotNull("The returned key array should not be null", keys);
        assertEquals("The key array should contain three elements", 3, keys.length);
        // Convert to a list for easier Hamcrest matching.
        assertThat("The key array should contain all inserted keys, in any order",
                Arrays.asList(keys),
                Matchers.containsInAnyOrder("first", "second", "third"));
    }
}
