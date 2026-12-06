package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SUTest {

    @Test
    public void testGet() {
        // Normal key/value
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertEquals(Integer.valueOf(42), map.get("key"));
        assertNull("Getting a non‑existent key should return null", map.get("other"));

        // Null key handling – SingletonMap does not support null keys, so any lookup returns null
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, 99);
        assertNull("Getting a null key should return null when the map does not support null keys", nullKeyMap.get(null));
        assertNull("Getting any other key when stored key is null should also return null", nullKeyMap.get("anything"));
    }
}
