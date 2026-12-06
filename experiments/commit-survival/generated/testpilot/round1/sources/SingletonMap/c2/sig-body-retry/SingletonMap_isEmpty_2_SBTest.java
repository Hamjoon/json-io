package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmptyAndPut() {
        // Create an empty SingletonMap using the no‑arg constructor.
        SingletonMap map = new SingletonMap();

        // The map should report being empty initially.
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // Add a single entry.
        map.put("myKey", "myValue");

        // After adding an entry the map must no longer be empty.
        assertFalse("Map should not be empty after a put()", map.isEmpty());

        // Verify that the entry is present.
        assertEquals("myValue", map.get("myKey"));
    }

    @Test
    public void testRemoveIsUnsupported() {
        // Create a map with a single entry via put().
        SingletonMap map = new SingletonMap();
        map.put("myKey", "myValue");

        // Attempting to remove an entry should throw UnsupportedOperationException.
        try {
            map.remove("myKey");
            fail("Expected UnsupportedOperationException when calling remove on SingletonMap");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }

        // The map should still contain the entry after the failed removal attempt.
        assertFalse("Map should still not be empty after failed remove()", map.isEmpty());
        assertEquals("myValue", map.get("myKey"));
    }
}
