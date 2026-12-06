package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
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

        // 3. Verify that after removing the sole entry, the map becomes empty again.
        //    The SingletonMap class provides a remove method that returns the removed value.
        Integer removed = mapWithEntry.remove("key");
        assertEquals("Removed value should be the one that was stored", Integer.valueOf(42), removed);
        assertTrue("SingletonMap should be empty after removing its only entry", mapWithEntry.isEmpty());

        // 4. Using Hamcrest for an additional style check
        assertThat("Empty map should satisfy isEmpty()", emptyMap.isEmpty(), Matchers.is(true));
    }
}
