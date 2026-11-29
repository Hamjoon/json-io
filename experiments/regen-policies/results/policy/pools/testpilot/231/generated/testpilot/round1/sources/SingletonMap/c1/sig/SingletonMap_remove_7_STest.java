package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");

        // Verify initial state
        assertEquals("Map should contain one entry initially", 1, map.size());
        assertFalse("Map should not be empty initially", map.isEmpty());

        // Attempt to remove a non‑matching key; should return null and leave map unchanged
        Object nonMatchingResult = map.remove("other");
        assertNull("Removing a non‑matching key must return null", nonMatchingResult);
        assertEquals("Map size must remain unchanged after non‑matching remove", 1, map.size());
        assertFalse("Map should still not be empty after non‑matching remove", map.isEmpty());

        // Remove the existing key; should return the associated value and empty the map
        Object matchingResult = map.remove("key");
        assertEquals("Removing the existing key must return its value", "value", matchingResult);
        assertEquals("Map size must be zero after successful remove", 0, map.size());
        assertTrue("Map should be empty after successful remove", map.isEmpty());

        // Subsequent remove calls should continue to return null
        assertNull("Further remove calls on an empty map must return null", map.remove("key"));
    }
}
