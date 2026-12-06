package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_STest {

    @Test
    public void testClearUnsupportedOperation() {
        // Create a SingletonMap and verify it starts empty
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue("Map should start empty", map.isEmpty());

        // Add a single entry
        map.put("key", 42);
        assertEquals("Map should contain one entry after put", 1, map.size());
        assertEquals("Value should be retrievable before clear", Integer.valueOf(42), map.get("key"));
        assertTrue("containsKey should be true before clear", map.containsKey("key"));
        assertTrue("containsValue should be true before clear", map.containsValue(42));

        // Attempt to clear the map – should throw UnsupportedOperationException
        try {
            map.clear();
            fail("Expected UnsupportedOperationException when calling clear on SingletonMap");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify the map is unchanged after the failed clear attempt
        assertFalse("Map should not be empty after failed clear", map.isEmpty());
        assertEquals("Size should still be one after failed clear", 1, map.size());
        assertEquals("Value should still be retrievable after failed clear", Integer.valueOf(42), map.get("key"));
        assertTrue("containsKey should still be true after failed clear", map.containsKey("key"));
        assertTrue("containsValue should still be true after failed clear", map.containsValue(42));

        // A second clear attempt should also throw the same exception
        try {
            map.clear();
            fail("Expected UnsupportedOperationException on second clear attempt");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
