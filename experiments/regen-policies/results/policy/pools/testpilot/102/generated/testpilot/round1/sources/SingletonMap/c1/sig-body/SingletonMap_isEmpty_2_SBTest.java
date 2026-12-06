package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // The map should be empty right after construction
        assertTrue("Map should be empty when first created", map.isEmpty());

        // Add a single entry
        map.put("key", 42);

        // After adding an entry, the map must no longer be empty
        assertFalse("Map should not be empty after a put()", map.isEmpty());

        // Remove the entry using clear()
        map.clear();

        // After clearing, the map should be empty again
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
