package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link JsonObject#keySet()}.
 */
public class JsonObject_keySet_25_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a JsonObject and populate it with a few entries.
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", "two");
        jsonObject.put(3, Boolean.TRUE); // using a non‑String key to verify Set<Object>

        // Act: obtain the key set.
        Set<Object> keySet = jsonObject.keySet();

        // Assert: the key set contains exactly the keys we added.
        assertEquals("Key set should contain three elements", 3, keySet.size());
        assertTrue("Key set should contain \"alpha\"", keySet.contains("alpha"));
        assertTrue("Key set should contain \"beta\"", keySet.contains("beta"));
        assertTrue("Key set should contain integer key 3", keySet.contains(3));

        // Act & Assert: removing a key via the view should affect the JsonObject.
        boolean removed = keySet.remove("alpha");
        assertTrue("Removing \"alpha\" via keySet should succeed", removed);
        assertFalse("JsonObject should no longer contain key \"alpha\"", jsonObject.containsKey("alpha"));
        assertEquals("Key set size should shrink after removal", 2, keySet.size());

        // Act & Assert: adding a new entry to the JsonObject should be reflected in the key set.
        jsonObject.put("gamma", null);
        assertTrue("Key set should reflect newly added key \"gamma\"", keySet.contains("gamma"));
        assertEquals("Key set size should increase after adding a new entry", 3, keySet.size());
    }
}
