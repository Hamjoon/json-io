package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SingletonMap#isEmpty()}.
 */
public class SingletonMap_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // 1. An empty SingletonMap should report true for isEmpty()
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        assertTrue("Empty SingletonMap should be empty", emptyMap.isEmpty());

        // 2. A SingletonMap with a single entry should report false for isEmpty()
        SingletonMap<String, Integer> mapWithEntry = new SingletonMap<>("key", 42);
        assertFalse("SingletonMap with one entry should not be empty", mapWithEntry.isEmpty());

        // 3. Verify that remove is not supported and that the map remains unchanged.
        try {
            mapWithEntry.remove("key");
            fail("Expected UnsupportedOperationException when calling remove on SingletonMap");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
        // The map should still contain its single entry.
        assertFalse("SingletonMap should still not be empty after failed remove()", mapWithEntry.isEmpty());

        // 4. Using Hamcrest for an additional style check
        assertThat("Empty map should satisfy isEmpty()", emptyMap.isEmpty(), Matchers.is(true));
    }
}
