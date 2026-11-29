package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_STest {

    @Test
    public void testClearUnsupported() {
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

        // Attempt to clear the map – SingletonMap does not support clear()
        try {
            map.clear();
            fail("Expected UnsupportedOperationException when calling clear() on SingletonMap");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – do nothing
        }

        // Verify the map is still unchanged after the failed clear attempt
        assertEquals("Size should remain 1 after failed clear", 1, map.size());
        assertFalse("Map should still not be empty after failed clear", map.isEmpty());
        assertEquals("Getting the key should still return the original value", Integer.valueOf(42), map.get("key"));
        assertTrue("Map should still contain the key after failed clear", map.containsKey("key"));
        assertTrue("Map should still contain the value after failed clear", map.containsValue(42));
        assertFalse("Map should not contain a different key after failed clear", map.containsKey("other"));
        assertFalse("Map should not contain a different value after failed clear", map.containsValue(99));
        assertFalse("Entry set should not be empty after failed clear", map.entrySet().isEmpty());
        assertFalse("Key set should not be empty after failed clear", map.keySet().isEmpty());
        assertFalse("Values collection should not be empty after failed clear", map.values().isEmpty());
    }
}
