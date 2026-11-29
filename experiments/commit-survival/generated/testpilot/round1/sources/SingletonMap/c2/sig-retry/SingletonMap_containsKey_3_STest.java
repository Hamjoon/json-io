package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Normal (non‑null) key
        String key = "testKey";
        String value = "testValue";
        SingletonMap<String, String> map = new SingletonMap<>(key, value);

        // The map should contain its own key
        assertTrue("Map should contain the key it was created with", map.containsKey(key));

        // It should not contain a different key
        assertFalse("Map should not contain a different key", map.containsKey("otherKey"));

        // It should not contain null when the stored key is non‑null
        assertFalse("Map should not contain null when stored key is non‑null", map.containsKey(null));

        // Null key scenario – SingletonMap does not treat a null key as present
        SingletonMap<Object, String> nullKeyMap = new SingletonMap<>(null, "nullValue");

        // The map should NOT report that it contains null as a key
        assertFalse("Map should not contain null as a key when constructed with null", nullKeyMap.containsKey(null));

        // It should also not contain any non‑null key
        assertFalse("Map should not contain a non‑null key when stored key is null", nullKeyMap.containsKey("anyKey"));
    }
}
