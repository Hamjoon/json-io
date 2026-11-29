package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Normal (non‑null) key/value
        SingletonMap map = new SingletonMap("key1", 123);
        assertTrue("containsKey should return true for the stored key", map.containsKey("key1"));
        assertFalse("containsKey should return false for a different key", map.containsKey("key2"));
        assertFalse("containsKey should return false for null when map key is non‑null", map.containsKey(null));

        // Null key/value scenario
        SingletonMap nullKeyMap = new SingletonMap(null, "value");
        assertTrue("containsKey should return true when the stored key is null and null is queried", nullKeyMap.containsKey(null));
        assertFalse("containsKey should return false for any non‑null key when stored key is null", nullKeyMap.containsKey("any"));
    }
}
