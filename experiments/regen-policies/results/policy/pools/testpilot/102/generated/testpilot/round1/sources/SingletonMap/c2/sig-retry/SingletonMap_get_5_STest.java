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

        // Null key handling – SingletonMap does not support null keys,
        // so a lookup with null should return null.
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
        assertNull(nullKeyMap.get(null));          // null key lookup returns null
        assertNull(nullKeyMap.get("anyKey"));      // any other key also returns null
    }
}
