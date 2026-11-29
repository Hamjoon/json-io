package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_STest {

    @Test
    public void testClear() {
        // Create a SingletonMap and add a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue("Map should start empty", map.isEmpty());

        map.put("key", 42);
        assertEquals("Map should contain one entry after put", 1, map.size());
        assertEquals("Value should be retrievable before clear", Integer.valueOf(42), map.get("key"));
        assertTrue("containsKey should be true before clear", map.containsKey("key"));
        assertTrue("containsValue should be true before clear", map.containsValue(42));

        // Clear the map and verify it is empty
        map.clear();
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size should be zero after clear", 0, map.size());
        assertNull("get should return null after clear", map.get("key"));
        assertFalse("containsKey should be false after clear", map.containsKey("key"));
        assertFalse("containsValue should be false after clear", map.containsValue(42));

        // Calling clear on an already empty map should not throw and remain empty
        map.clear();
        assertTrue("Map should remain empty after second clear", map.isEmpty());
        assertEquals("Size should still be zero after second clear", 0, map.size());
    }
}
