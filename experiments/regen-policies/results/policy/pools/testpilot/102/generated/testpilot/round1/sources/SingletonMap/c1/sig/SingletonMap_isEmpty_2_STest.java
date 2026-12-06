package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Test an empty SingletonMap created with the no‑arg constructor
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        assertTrue("A newly created SingletonMap should be empty", emptyMap.isEmpty());

        // Test a SingletonMap that has a single entry added via the constructor
        SingletonMap<String, Integer> mapWithEntry = new SingletonMap<>("key", 42);
        assertFalse("A SingletonMap with a key/value pair should not be empty", mapWithEntry.isEmpty());

        // Additionally verify that adding an entry to an empty map changes its emptiness state
        SingletonMap<String, Integer> mutableMap = new SingletonMap<>();
        mutableMap.put("anotherKey", 99);
        assertFalse("After putting a key/value pair, the map should no longer be empty", mutableMap.isEmpty());
    }
}
