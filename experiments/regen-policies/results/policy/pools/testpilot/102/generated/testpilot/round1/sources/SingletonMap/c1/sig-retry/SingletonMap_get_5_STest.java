package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_STest {

    @Test
    public void testGet() {
        // Map with a non‑null key
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertEquals(Integer.valueOf(42), map.get("key"));   // exact match
        assertNull(map.get("other"));                       // different key
        assertNull(map.get(null));                          // null key on non‑null map

        // Map with a null key - SingletonMap does not support null keys, so get should return null
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, 99);
        assertNull(nullKeyMap.get(null));                   // null key not supported
        assertNull(nullKeyMap.get("key"));                  // any non‑null key returns null

        // Equality semantics (different String instances but equal content)
        String key1 = new String("same");
        String key2 = new String("same");
        SingletonMap<String, String> eqMap = new SingletonMap<>(key1, "value");
        assertEquals("value", eqMap.get(key2)); // should use equals, not identity
    }
}
