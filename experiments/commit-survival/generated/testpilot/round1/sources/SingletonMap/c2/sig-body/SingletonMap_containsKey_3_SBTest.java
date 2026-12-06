package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // 1. An empty (un‑initialized) SingletonMap should never contain any key.
        SingletonMap<Object, Object> emptyMap = new SingletonMap<>();
        assertFalse("Empty map should not contain any key", emptyMap.containsKey("anyKey"));
        assertFalse("Empty map should not contain null key", emptyMap.containsKey(null));

        // 2. A map created with a specific key/value pair should recognise its key.
        SingletonMap<String, String> map = new SingletonMap<>("expectedKey", "someValue");
        assertTrue("Map should contain the key it was created with", map.containsKey("expectedKey"));

        // 3. It must return false for a different key, null, or a key of another type.
        assertFalse("Map should not contain a different key", map.containsKey("differentKey"));
        assertFalse("Map should not contain null when stored key is non‑null", map.containsKey(null));
        assertFalse("Map should not contain a key of a different type", map.containsKey(123));
    }
}
