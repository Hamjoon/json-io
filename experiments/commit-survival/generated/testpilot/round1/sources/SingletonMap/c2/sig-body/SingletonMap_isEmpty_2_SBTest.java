package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SingletonMap using the no‑arg constructor.
        SingletonMap map = new SingletonMap();

        // The map should report being empty initially.
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // Add a single entry.
        map.put("myKey", "myValue");

        // After adding an entry the map must no longer be empty.
        assertFalse("Map should not be empty after a put()", map.isEmpty());

        // Remove the entry we just added.
        Object removed = map.remove("myKey");
        assertEquals("Removed value should match the one that was put", "myValue", removed);

        // After removal the map should be empty again.
        assertTrue("Map should be empty after removing its sole entry", map.isEmpty());
    }
}
