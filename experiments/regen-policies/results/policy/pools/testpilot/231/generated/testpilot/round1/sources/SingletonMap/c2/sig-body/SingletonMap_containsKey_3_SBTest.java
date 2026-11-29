package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // -------------------------------------------------
        // 1. Map with a single entry – key should be found
        // -------------------------------------------------
        String key   = "myKey";
        String value = "myValue";

        // SingletonMap has a constructor that accepts a key/value pair.
        // If the library version you are testing does not provide this
        // constructor, replace it with the appropriate way of populating
        // the map (e.g., using put()).
        SingletonMap<String, String> map = new SingletonMap<>(key, value);

        // The key we inserted must be reported as present.
        assertTrue("containsKey should return true for the stored key", map.containsKey(key));

        // A different key must not be reported as present.
        assertFalse("containsKey should return false for a non‑existent key", map.containsKey("otherKey"));

        // -------------------------------------------------
        // 2. Empty SingletonMap – no key should be reported
        // -------------------------------------------------
        // The no‑arg constructor creates a map whose internal key is
        // the sentinel UNINITIALIZED value.
        SingletonMap<String, String> emptyMap = new SingletonMap<>();

        // Any key (including null) must return false.
        assertFalse("containsKey should return false for any key on an empty map", emptyMap.containsKey(key));
        assertFalse("containsKey should return false for null on an empty map", emptyMap.containsKey(null));
    }
}
