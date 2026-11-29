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
        // 1. Empty map – keySet should be empty
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        Set<String> emptyKeySet = emptyMap.keySet();
        assertTrue("keySet() of an uninitialized SingletonMap must be empty", emptyKeySet.isEmpty());

        // 2. Map with a single entry – keySet should contain exactly that key
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("myKey", 123);
        Set<String> keySet = map.keySet();

        assertEquals("keySet() should contain exactly one element", 1, keySet.size());
        assertTrue("keySet() must contain the inserted key", keySet.contains("myKey"));

        // 3. The returned set must be immutable (singleton set)
        try {
            keySet.add("anotherKey");
            fail("The set returned by keySet() must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected – singleton sets are unmodifiable
        }
    }
}
