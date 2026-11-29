package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#clear()}.
 */
public class SingletonMap_clear_9_STest {

    @Test
    public void testClear() {
        // Arrange: create a SingletonMap with a single entry
        String key = "testKey";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Verify the map is initially populated
        assertEquals("Initial size should be 1", 1, map.size());
        assertFalse("Map should not be empty initially", map.isEmpty());
        assertTrue("Map should contain the key before clear", map.containsKey(key));
        assertEquals("Value should be retrievable before clear", value, map.get(key));

        // Act: clear the map
        map.clear();

        // Assert: map is now empty and behaves like an empty map
        assertEquals("Size after clear should be 0", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertFalse("Map should not contain the key after clear", map.containsKey(key));
        assertNull("Getting the key after clear should return null", map.get(key));
        assertTrue("Entry set should be empty after clear", map.entrySet().isEmpty());
        assertTrue("Key set should be empty after clear", map.keySet().isEmpty());
        assertTrue("Values collection should be empty after clear", map.values().isEmpty());

        // Act again: clear an already empty map (should be a no‑op and not throw)
        map.clear();

        // Assert: still empty and no side effects
        assertEquals("Size should remain 0 after second clear", 0, map.size());
        assertTrue("Map should still be empty after second clear", map.isEmpty());
    }
}
