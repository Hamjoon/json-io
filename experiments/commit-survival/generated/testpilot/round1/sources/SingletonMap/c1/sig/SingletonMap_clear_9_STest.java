package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_STest {

    @Test
    public void testClear() {
        // Create a SingletonMap and put a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue("Map should be empty initially", map.isEmpty());
        assertEquals("Initial size should be 0", 0, map.size());

        // Add an entry
        map.put("key", 42);
        assertFalse("Map should not be empty after put", map.isEmpty());
        assertEquals("Size should be 1 after put", 1, map.size());
        assertTrue("Map should contain the key after put", map.containsKey("key"));
        assertEquals("Value should be retrievable", Integer.valueOf(42), map.get("key"));

        // Clear the map
        map.clear();

        // Verify that the map is empty again
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size should be 0 after clear", 0, map.size());
        assertFalse("Map should not contain the key after clear", map.containsKey("key"));
        assertNull("get() should return null for cleared key", map.get("key"));

        // Verify that the map can be reused after clear
        map.put("newKey", 99);
        assertFalse("Map should not be empty after re‑adding", map.isEmpty());
        assertEquals("Size should be 1 after re‑adding", 1, map.size());
        assertTrue("Map should contain the new key", map.containsKey("newKey"));
        assertEquals("New value should be retrievable", Integer.valueOf(99), map.get("newKey"));
    }
}
