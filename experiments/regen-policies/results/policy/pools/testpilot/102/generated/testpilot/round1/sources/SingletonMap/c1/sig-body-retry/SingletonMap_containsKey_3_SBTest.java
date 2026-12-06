package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Normal key/value pair
        SingletonMap<String, String> map = new SingletonMap<>("myKey", "myValue");
        assertTrue("containsKey should return true for the stored key", map.containsKey("myKey"));
        assertFalse("containsKey should return false for a different key", map.containsKey("otherKey"));

        // Null key handling – SingletonMap does not support null keys, so containsKey(null) should be false
        SingletonMap<Object, Object> nullKeyMap = new SingletonMap<>(null, "value");
        assertFalse("containsKey should return false when the stored key is null and null is queried",
                nullKeyMap.containsKey(null));
        assertFalse("containsKey should return false for any non‑null key when the stored key is null",
                nullKeyMap.containsKey("anyKey"));
    }
}
