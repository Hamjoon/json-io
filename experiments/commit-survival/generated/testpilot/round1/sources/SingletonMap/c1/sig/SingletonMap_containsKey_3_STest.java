package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // 1. Map with a non‑null key
        SingletonMap<String, Integer> map = new SingletonMap<>("key1", 100);
        assertTrue("containsKey should return true for the stored key", map.containsKey("key1"));
        assertFalse("containsKey should return false for a different key", map.containsKey("key2"));

        // 2. Map with a null key
        SingletonMap<Object, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
        assertTrue("containsKey should return true when the stored key is null", nullKeyMap.containsKey(null));
        assertFalse("containsKey should return false for any non‑null key when the stored key is null", nullKeyMap.containsKey("any"));

        // 3. Equality semantics (should use equals, not identity)
        String anotherKeyObject = new String("key1");
        assertTrue("containsKey should rely on equals, not object identity", map.containsKey(anotherKeyObject));
    }
}
