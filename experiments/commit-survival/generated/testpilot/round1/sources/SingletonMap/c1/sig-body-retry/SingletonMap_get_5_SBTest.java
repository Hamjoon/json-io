package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SBTest {

    @Test
    public void testGet() {
        // Normal key/value
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertEquals(Integer.valueOf(42), map.get("key"));
        assertNull("Getting a non‑existent key must return null", map.get("other"));

        // Null key handling – SingletonMap does not support null keys,
        // so any lookup (including a null key) must return null.
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
        assertNull("SingletonMap does not store a null key; get(null) must return null",
                nullKeyMap.get(null));
        assertNull("Getting any other key when the stored key is null must return null",
                nullKeyMap.get("anything"));
    }
}
