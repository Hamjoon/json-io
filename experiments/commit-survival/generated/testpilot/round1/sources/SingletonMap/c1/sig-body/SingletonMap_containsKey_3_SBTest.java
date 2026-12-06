package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Create an empty SingletonMap
        SingletonMap<String, String> map = new SingletonMap<>();

        // Empty map should not contain any key
        assertFalse("Empty map should not contain any key", map.containsKey("anyKey"));

        // Add a single entry
        map.put("firstKey", "firstValue");

        // The map should now contain the inserted key
        assertTrue("Map should contain the key that was added", map.containsKey("firstKey"));

        // It should not contain a different key
        assertFalse("Map should not contain a key that was not added", map.containsKey("secondKey"));

        // It should also return false for null (since the stored key is non‑null)
        assertFalse("Map should not contain null when stored key is non‑null", map.containsKey(null));
    }
}
