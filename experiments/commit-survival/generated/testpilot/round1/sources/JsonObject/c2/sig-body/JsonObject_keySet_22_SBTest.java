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
        // Arrange: create a JsonObject and populate it with a few entries.
        JsonObject json = new JsonObject();
        json.put("alpha", 1);
        json.put("beta", "two");
        json.put(42, Boolean.TRUE);   // non‑String key is allowed because the API uses Object

        // Act: obtain the live key set.
        Set<Object> keys = json.keySet();

        // Assert: the set contains exactly the keys we added.
        assertEquals("Unexpected number of keys", 3, keys.size());
        assertTrue("Missing key 'alpha'", keys.contains("alpha"));
        assertTrue("Missing key 'beta'",  keys.contains("beta"));
        assertTrue("Missing key 42",    keys.contains(42));

        // Act: remove a key via the key set.
        boolean removed = keys.remove("alpha");
        assertTrue("Key 'alpha' should have been removed via keySet()", removed);

        // Assert: the removal is reflected in the JsonObject.
        assertFalse("JsonObject should no longer contain key 'alpha'", json.containsKey("alpha"));
        assertEquals("JsonObject size should have decreased", 2, json.size());

        // Act: add a new entry directly to the JsonObject.
        json.put("gamma", null);

        // Assert: the key set view reflects the new entry.
        assertTrue("Key set should contain newly added key 'gamma'", keys.contains("gamma"));
        assertEquals("Key set size should reflect addition", 3, keys.size());
    }
}
