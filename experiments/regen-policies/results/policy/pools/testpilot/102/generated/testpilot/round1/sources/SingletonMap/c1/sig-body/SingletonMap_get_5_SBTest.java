package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SBTest {

    @Test
    public void testGet() {
        // Normal key/value pair
        String key = "testKey";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Matching key returns the stored value
        assertEquals(value, map.get(key));

        // Different key returns null
        assertNull(map.get("differentKey"));

        // Null key when the map's key is non‑null returns null
        assertNull(map.get(null));

        // Map whose key is null
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, value);

        // Null key matches and returns the stored value
        assertEquals(value, nullKeyMap.get(null));

        // Any non‑null key does not match and returns null
        assertNull(nullKeyMap.get("anyKey"));
    }
}
