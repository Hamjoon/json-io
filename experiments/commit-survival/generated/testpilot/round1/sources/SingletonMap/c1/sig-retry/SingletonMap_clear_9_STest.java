package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrowsUnsupportedOperationException() {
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

        // Attempt to clear the map – should throw UnsupportedOperationException
        map.clear();

        // The following lines will never be reached because the exception is expected,
        // but they are kept to illustrate the intended state if clear were supported.
        // assertTrue("Map should be empty after clear", map.isEmpty());
        // assertEquals("Size should be 0 after clear", 0, map.size());
    }
}
