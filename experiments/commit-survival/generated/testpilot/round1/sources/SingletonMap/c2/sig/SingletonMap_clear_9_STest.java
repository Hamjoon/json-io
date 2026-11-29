package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_STest {

    @Test
    public void testClear() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);

        // Verify the map is initially populated
        assertEquals("Initial size should be 1", 1, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals("Value for existing key should be returned", Integer.valueOf(42), map.get("key"));
        assertTrue("Map should contain the key before clear", map.containsKey("key"));
        assertTrue("Map should contain the value before clear", map.containsValue(42));
        assertFalse("Map should not contain a different key", map.containsKey("other"));
        assertFalse("Map should not contain a different value", map.containsValue(99));

        // Perform the clear operation
        map.clear();

        // Verify the map is now empty
        assertEquals("Size after clear should be 0", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertNull("Getting the previous key should return null after clear", map.get("key"));
        assertFalse("Map should no longer contain the previous key", map.containsKey("key"));
        assertFalse("Map should no longer contain the previous value", map.containsValue(42));
        assertTrue("Entry set should be empty after clear", map.entrySet().isEmpty());
        assertTrue("Key set should be empty after clear", map.keySet().isEmpty());
        assertTrue("Values collection should be empty after clear", map.values().isEmpty());
    }
}
