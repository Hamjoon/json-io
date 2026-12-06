package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SUTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // Initially empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // First put – should return null (no previous value)
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null", previous);
        assertEquals(Integer.valueOf(10), map.get("key1"));
        assertEquals(1, map.size());

        // Put with a different key – should replace the existing entry
        previous = map.put("key2", 20);
        assertEquals(Integer.valueOf(10), previous);
        assertNull("Old key should no longer be present", map.get("key1"));
        assertEquals(Integer.valueOf(20), map.get("key2"));
        assertEquals(1, map.size());

        // Put with the same key – should update the value and return the old one
        previous = map.put("key2", 30);
        assertEquals(Integer.valueOf(20), previous);
        assertEquals(Integer.valueOf(30), map.get("key2"));
        assertEquals(1, map.size());
    }
}
