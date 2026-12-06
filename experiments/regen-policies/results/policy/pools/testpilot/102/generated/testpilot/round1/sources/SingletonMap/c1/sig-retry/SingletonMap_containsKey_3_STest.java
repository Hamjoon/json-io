package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_STest {

    @Test
    public void testContainsKeyBehaviour() {
        // Map with a non‑null key
        SingletonMap<String, Integer> map = new SingletonMap<>("testKey", 42);

        // The exact key should retrieve the stored value
        assertEquals(Integer.valueOf(42), map.get("testKey"));

        // A different key should not retrieve a value
        assertNull(map.get("otherKey"));

        // Null should not retrieve a value when the stored key is non‑null
        assertNull(map.get(null));

        // An equal but distinct instance should also retrieve the stored value (uses equals)
        String sameKey = new String("testKey");
        assertEquals(Integer.valueOf(42), map.get(sameKey));

        // Map with a null key
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, 99);

        // Null key should retrieve the stored value
        assertEquals(Integer.valueOf(99), nullKeyMap.get(null));

        // Any non‑null key should not retrieve a value
        assertNull(nullKeyMap.get("testKey"));
    }
}
