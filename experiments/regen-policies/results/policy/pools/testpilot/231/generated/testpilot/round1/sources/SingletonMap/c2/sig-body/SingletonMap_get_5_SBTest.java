package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SBTest {

    @Test
    public void testGet() {
        // Arrange: a map that contains exactly one entry
        SingletonMap<String, String> map = new SingletonMap<>("myKey", "myValue");

        // Act & Assert: the value is returned for the exact key
        assertEquals("myValue", map.get("myKey"));

        // Act & Assert: a different key yields null
        assertNull(map.get("otherKey"));

        // Act & Assert: a null key yields null (since the stored key is non‑null)
        assertNull(map.get(null));
    }
}
