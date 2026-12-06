package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Create a SingletonMap with a non‑null key/value pair.
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);

        // The map should contain exactly one entry, therefore isEmpty() must return false.
        assertFalse("SingletonMap should not be empty when it holds a key/value pair", map.isEmpty());

        // Additional sanity check: size should be 1.
        assertEquals("SingletonMap size should be 1", 1, map.size());
    }
}
