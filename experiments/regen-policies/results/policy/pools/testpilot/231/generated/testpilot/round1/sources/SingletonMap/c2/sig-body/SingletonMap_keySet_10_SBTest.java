package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonMap_keySet_10_SBTest {

    @Test
    public void testKeySet() {
        // 1. Empty SingletonMap should return an empty set
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        Set<String> emptySet = emptyMap.keySet();
        assertTrue("keySet() should be empty for an uninitialized map", emptySet.isEmpty());

        // 2. After putting a single entry, keySet() should return a singleton set containing that key
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("myKey", 123);
        Set<String> keySet = map.keySet();

        // Verify size and content
        assertEquals("keySet() should contain exactly one element", 1, keySet.size());
        assertThat("keySet() should contain the inserted key", keySet, Matchers.contains("myKey"));

        // Verify that the returned set is unmodifiable (as per Collections.singleton)
        try {
            keySet.add("anotherKey");
            fail("keySet() should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
