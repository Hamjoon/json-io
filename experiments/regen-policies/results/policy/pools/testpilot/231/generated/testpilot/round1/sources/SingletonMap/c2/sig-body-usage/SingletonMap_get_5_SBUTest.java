package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SBUTest {

    @Test
    public void testGet() {
        // Create a SingletonMap with a known key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("myKey", 99);

        // The map should return the associated value when the exact key is supplied
        assertEquals(Integer.valueOf(99), map.get("myKey"));

        // Supplying a different key (same type) must return null
        assertNull(map.get("otherKey"));

        // Supplying a key of a different type must also return null
        assertNull(map.get(123));

        // The map must also return null when the key is null (unless the stored key is null)
        assertNull(map.get(null));
    }
}
