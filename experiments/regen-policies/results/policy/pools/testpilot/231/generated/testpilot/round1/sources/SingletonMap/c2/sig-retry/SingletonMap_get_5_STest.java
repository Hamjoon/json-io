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

        // Map that stores a null key – SingletonMap does not support null keys,
        // so a lookup for null (or any other key) must return null.
        String nullKey = null;
        String nullKeyValue = "nullValue";
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(nullKey, nullKeyValue);

        // Null key lookup returns null (implementation does not treat null as a valid key)
        assertNull("Lookup for null key should return null when map stores a null key", nullKeyMap.get(null));

        // Any non‑null key also returns null
        assertNull("Non‑existent key should return null even when map stores null key", nullKeyMap.get("anything"));
    }
}
