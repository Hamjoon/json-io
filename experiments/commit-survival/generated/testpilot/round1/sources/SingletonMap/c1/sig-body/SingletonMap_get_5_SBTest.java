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

        // Null key handling
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
        assertEquals("nullValue", nullKeyMap.get(null));
        assertNull("Getting any other key when the stored key is null must return null",
                nullKeyMap.get("anything"));
    }
}
