package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SBUTest {

    @Test
    public void testGet() {
        // Create a SingletonMap with a known key/value pair
        String key = "testKey";
        Integer value = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Positive case: the key matches, value should be returned
        assertEquals("Value should be returned for the existing key", value, map.get(key));

        // Negative case: a different key should yield null
        assertNull("Null should be returned for a non‑existent key", map.get("otherKey"));

        // Negative case: null key (when map does not contain null) should also yield null
        assertNull("Null should be returned when querying with null key", map.get(null));

        // Verify that containsKey aligns with get behavior
        assertTrue("containsKey should be true for the stored key", map.containsKey(key));
        assertFalse("containsKey should be false for a missing key", map.containsKey("missing"));
        assertFalse("containsKey should be false for null when not stored", map.containsKey(null));
    }
}
