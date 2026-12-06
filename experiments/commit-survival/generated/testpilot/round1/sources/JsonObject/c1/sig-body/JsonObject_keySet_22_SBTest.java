package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link JsonObject#keySet()}.
 */
public class JsonObject_keySet_22_SBTest {

    @Test
    public void testKeySet() {
        // Arrange: create a JsonObject and populate it with known entries.
        JsonObject json = new JsonObject();
        json.put("first", 1);
        json.put("second", "two");
        json.put(3, true); // also test a non‑String key

        // Act: retrieve the key set.
        Set<Object> keys = json.keySet();

        // Assert: the set contains exactly the keys we added.
        assertEquals("Key set should contain three elements", 3, keys.size());
        assertTrue("Key set should contain key \"first\"", keys.contains("first"));
        assertTrue("Key set should contain key \"second\"", keys.contains("second"));
        assertTrue("Key set should contain key 3", keys.contains(3));

        // Assert: the returned set is a live view of the JsonObject's keys.
        // Removing a key from the set must remove the entry from the JsonObject.
        keys.remove("first");
        assertFalse("JsonObject should no longer contain key \"first\" after removal from keySet", json.containsKey("first"));
        assertEquals("JsonObject should now have two entries", 2, json.size());

        // Adding a new key via the JsonObject must be reflected in the key set.
        json.put("fourth", 4.0);
        assertTrue("Key set should reflect newly added key \"fourth\"", keys.contains("fourth"));
        assertEquals("Key set size should be three after addition", 3, keys.size());
    }
}
