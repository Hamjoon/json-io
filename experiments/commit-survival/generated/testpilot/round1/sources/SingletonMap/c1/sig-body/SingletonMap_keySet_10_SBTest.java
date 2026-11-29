package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link SingletonMap#keySet()}.
 */
public class SingletonMap_keySet_10_SBTest {

    @Test
    public void testKeySet() {
        // 1. Empty SingletonMap – should return an empty set
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        Set<String> emptyKeySet = emptyMap.keySet();
        assertTrue("keySet() should be empty for an uninitialized map", emptyKeySet.isEmpty());

        // 2. Initialized SingletonMap – should return a singleton set containing the key
        String expectedKey = "testKey";
        Integer expectedValue = 42;
        SingletonMap<String, Integer> singletonMap = new SingletonMap<>(expectedKey, expectedValue);
        Set<String> keySet = singletonMap.keySet();

        // Verify the set contains exactly the expected key
        assertThat("keySet() should contain exactly the stored key",
                keySet, Matchers.contains(expectedKey));

        // Verify the set size is 1
        assertEquals("keySet() size should be 1 for a populated map", 1, keySet.size());

        // Verify the set is immutable (attempting to add should throw UnsupportedOperationException)
        try {
            keySet.add("anotherKey");
            fail("keySet() should be immutable and not allow add operation");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
