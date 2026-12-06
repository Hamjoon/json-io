package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh SingletonMap – it should be empty.
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertTrue("Map should be empty initially", map.isEmpty());

        // Add a single entry – the map must now report non‑empty.
        map.put("key", 42);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());
    }
}
