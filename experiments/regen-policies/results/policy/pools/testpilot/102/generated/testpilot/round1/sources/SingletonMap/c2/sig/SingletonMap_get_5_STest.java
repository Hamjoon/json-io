package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_STest {

    @Test
    public void testGet() {
        // Normal key/value pair
        SingletonMap<String, String> map = new SingletonMap<>("k1", "v1");
        assertEquals("v1", map.get("k1"));          // matching key returns the value
        assertNull(map.get("nonexistent"));        // non‑matching key returns null

        // Null key handling
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
        assertEquals("nullValue", nullKeyMap.get(null)); // null key matches stored null key
        assertNull(nullKeyMap.get("anyKey"));            // any other key returns null
    }
}
