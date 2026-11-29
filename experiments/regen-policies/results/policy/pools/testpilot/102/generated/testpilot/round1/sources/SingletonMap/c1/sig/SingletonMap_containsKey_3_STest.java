package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Map with a non‑null key
        SingletonMap<String, Integer> map = new SingletonMap<>("testKey", 42);

        // The exact key should be found
        assertTrue(map.containsKey("testKey"));

        // A different key should not be found
        assertFalse(map.containsKey("otherKey"));

        // Null should not be found when the stored key is non‑null
        assertFalse(map.containsKey(null));

        // An equal but distinct instance should be found (uses equals)
        String sameKey = new String("testKey");
        assertTrue(map.containsKey(sameKey));

        // Map with a null key
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, 99);

        // Null key should be found
        assertTrue(nullKeyMap.containsKey(null));

        // Any non‑null key should not be found
        assertFalse(nullKeyMap.containsKey("testKey"));
    }
}
