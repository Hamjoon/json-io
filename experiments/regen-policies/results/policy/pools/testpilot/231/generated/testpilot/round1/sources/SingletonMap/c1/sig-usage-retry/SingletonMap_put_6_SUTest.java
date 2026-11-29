package com.cedarsoftware.io.util;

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

        // Attempt to put a different key – should throw UnsupportedOperationException
        try {
            map.put("key2", 20);
            fail("Expected UnsupportedOperationException when adding a second distinct key");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the original entry is still present and unchanged
        assertEquals(Integer.valueOf(10), map.get("key1"));
        assertNull("Second key should not be present", map.get("key2"));
        assertEquals(1, map.size());

        // Put with the same key – should update the value and return the old one
        previous = map.put("key1", 30);
        assertEquals(Integer.valueOf(10), previous);
        assertEquals(Integer.valueOf(30), map.get("key1"));
        assertEquals(1, map.size());
    }
}
