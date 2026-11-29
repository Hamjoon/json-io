package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_STest {

    @Test
    public void testGet() {
        // Normal key/value
        String key = "foo";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // The stored key returns the associated value
        assertEquals("Value should be returned for the stored key", value, map.get(key));

        // Any other key returns null
        assertNull("Non‑existent key should return null", map.get("bar"));
        assertNull("Null key should return null when map does not contain null", map.get(null));

        // Map that stores a null key
        String nullKey = null;
        String nullKeyValue = "nullValue";
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(nullKey, nullKeyValue);

        // Null key returns its value
        assertEquals("Value should be returned for a stored null key", nullKeyValue, nullKeyMap.get(null));

        // Any non‑null key returns null
        assertNull("Non‑existent key should return null even when map stores null key", nullKeyMap.get("anything"));
    }
}
