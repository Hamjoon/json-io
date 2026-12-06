package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_SBTest {

    @Test
    public void testSize() {
        // Create an empty SingletonMap and verify its size is 0
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals("Empty SingletonMap should have size 0", 0, map.size());

        // Add a single entry and verify the size becomes 1
        map.put("key", 42);
        assertEquals("SingletonMap with one entry should have size 1", 1, map.size());
    }
}
