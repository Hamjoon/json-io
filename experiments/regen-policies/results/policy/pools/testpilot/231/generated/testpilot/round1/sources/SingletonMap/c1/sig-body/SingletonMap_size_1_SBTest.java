package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_SBTest {

    @Test
    public void testSize() {
        // A newly created SingletonMap should be empty.
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals("Size of a fresh SingletonMap must be 0", 0, map.size());

        // Adding a single entry should make the size 1.
        map.put("first", 1);
        assertEquals("Size after adding one entry must be 1", 1, map.size());

        // Adding another entry replaces the existing one; size stays 1.
        map.put("second", 2);
        assertEquals("Size after replacing the entry must still be 1", 1, map.size());
    }
}
