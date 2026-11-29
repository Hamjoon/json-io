package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link JsonObject#keySet()}.
 */
public class JsonObject_keySet_25_STest {

    @Test
    public void testKeySet() {
        // Arrange – create a JsonObject and populate it with a few entries.
        JsonObject json = new JsonObject();
        json.put("alpha", 10);
        json.put("beta", "value");
        json.put(42, true);               // JsonObject allows non‑String keys.

        // Act – obtain the key set.
        Set<Object> keys = json.keySet();

        // Assert – the set contains exactly the keys we added.
        assertEquals("Unexpected number of keys", 3, keys.size());
        assertThat("Key set does not contain the expected elements",
                keys, Matchers.containsInAnyOrder("alpha", "beta", 42));

        // The key set should be a live view: removing a key via the set removes it from the JsonObject.
        boolean removed = keys.remove("alpha");
        assertTrue("Failed to remove key via keySet()", removed);
        assertFalse("JsonObject still contains removed key", json.containsKey("alpha"));
        assertEquals("JsonObject size not updated after removal via keySet()", 2, json.size());

        // Adding a new entry to the JsonObject should be reflected in the key set.
        json.put("gamma", 3.14);
        assertTrue("New key not reflected in keySet()", keys.contains("gamma"));
        assertEquals("Key set size not updated after addition", 3, keys.size());

        // Finally, verify that the key set is not a copy – clearing it clears the JsonObject.
        keys.clear();
        assertTrue("JsonObject should be empty after clearing keySet()", json.isEmpty());
        assertTrue("Key set should be empty after clear()", keys.isEmpty());
    }
}
