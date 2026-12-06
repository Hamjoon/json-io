package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_STest {

    @Test
    public void testClearThrowsExceptionWhenMapHasEntry() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue("Map should start empty", map.isEmpty());

        map.put("key", 42);
        assertEquals("Map should contain one entry after put", 1, map.size());
        assertEquals("Value should be retrievable before clear", Integer.valueOf(42), map.get("key"));

        // Attempt to clear and verify that the operation is not supported
        try {
            map.clear();
            fail("Expected UnsupportedOperationException when calling clear on SingletonMap");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the map is unchanged after the failed clear attempt
        assertFalse("Map should still contain the entry after failed clear", map.isEmpty());
        assertEquals("Size should remain 1 after failed clear", 1, map.size());
        assertEquals("Value should still be retrievable after failed clear", Integer.valueOf(42), map.get("key"));
    }

    @Test
    public void testClearThrowsExceptionWhenMapIsEmpty() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue("Map should start empty", map.isEmpty());

        // Attempt to clear and verify that the operation is not supported
        try {
            map.clear();
            fail("Expected UnsupportedOperationException when calling clear on an empty SingletonMap");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the map remains empty
        assertTrue("Map should still be empty after failed clear", map.isEmpty());
        assertEquals("Size should remain 0 after failed clear", 0, map.size());
    }
}
