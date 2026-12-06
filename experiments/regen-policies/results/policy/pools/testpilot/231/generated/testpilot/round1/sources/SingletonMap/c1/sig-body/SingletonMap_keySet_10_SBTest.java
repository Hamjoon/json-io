package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link SingletonMap#keySet()}.
 */
public class SingletonMap_keySet_10_SBTest {

    @Test
    public void testKeySet() {
        // 1. When the map is freshly created (no key assigned) it should return an empty set.
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        Set<String> emptyKeySet = emptyMap.keySet();
        assertTrue("keySet should be empty for an uninitialized SingletonMap", emptyKeySet.isEmpty());

        // 2. After inserting a single entry the keySet should contain exactly that key.
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("testKey", 42);
        Set<String> keySet = map.keySet();

        assertEquals("keySet should contain exactly one element after a put()", 1, keySet.size());
        assertTrue("keySet should contain the inserted key", keySet.contains("testKey"));
    }
}
