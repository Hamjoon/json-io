package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SBTest {

    @Test
    public void testGet() {
        // Create a SingletonMap with a known key/value pair
        SingletonMap<String, String> map = new SingletonMap<>("expectedKey", "expectedValue");

        // The map should return the associated value when queried with the exact key
        assertEquals("expectedValue", map.get("expectedKey"));

        // The map should return null for any other key
        assertNull(map.get("differentKey"));

        // The map should also return null when the key is null (unless the stored key is null)
        assertNull(map.get(null));
    }
}
