package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_STest {

    @Test
    public void testSize() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        
        // Verify that size() reports exactly one entry
        assertEquals(1, map.size());
        
        // Additional sanity check: the map should not be empty
        assertFalse(map.isEmpty());
    }
}
