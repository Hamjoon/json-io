package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_STest {

    @Test
    public void testClear() {
        // Arrange: create a SingletonMap with a single entry
        String key = "testKey";
        Integer value = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Pre‑condition checks
        assertEquals("Map should contain exactly one entry before clear()", 1, map.size());
        assertFalse("Map should not be empty before clear()", map.isEmpty());
        assertTrue("Map should contain the key before clear()", map.containsKey(key));
        assertEquals("Value retrieved before clear() should match", value, map.get(key));

        // Act: clear the map
        map.clear();

        // Post‑condition checks
        assertEquals("Map should contain no entries after clear()", 0, map.size());
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertFalse("Map should not contain the key after clear()", map.containsKey(key));
        assertNull("Getting the key after clear() should return null", map.get(key));
        assertTrue("Entry set should be empty after clear()", map.entrySet().isEmpty());
        assertTrue("Key set should be empty after clear()", map.keySet().isEmpty());
        assertTrue("Values collection should be empty after clear()", map.values().isEmpty());
    }
}
