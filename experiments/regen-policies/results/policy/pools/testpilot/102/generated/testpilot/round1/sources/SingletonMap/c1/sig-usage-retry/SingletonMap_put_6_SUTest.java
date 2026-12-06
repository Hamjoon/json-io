package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the mutable behaviour of {@link SingletonMap#put(Object, Object)}.
 * The map is expected to hold at most a single entry. Each call to {@code put}
 * replaces the existing entry (if any) and returns the previous value.
 *
 * Note: The current implementation of {@link SingletonMap} does not allow
 * adding a second entry with a different key; it throws an
 * {@link UnsupportedOperationException}. This test reflects that behaviour.
 */
public class SingletonMap_put_6_SUTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // 1st put – map is empty, should return null and contain the new entry
        Integer previous = map.put("firstKey", 10);
        assertNull("First put should return null because there was no previous value", previous);
        assertEquals("Map size should be 1 after first put", 1, map.size());
        assertThat(map, Matchers.hasEntry("firstKey", 10));
        assertTrue("Map should contain the inserted key", map.containsKey("firstKey"));
        assertFalse("Map should not contain a different key", map.containsKey("secondKey"));

        // 2nd put – attempting to add a different key should throw UnsupportedOperationException
        try {
            map.put("secondKey", 20);
            fail("Expected UnsupportedOperationException when adding a second key to SingletonMap");
        } catch (UnsupportedOperationException ignored) {
            // Expected exception
        }

        // Verify that the map remains unchanged after the failed put
        assertEquals("Map size must still be 1 after failed second put", 1, map.size());
        assertTrue("Map should still contain the original key", map.containsKey("firstKey"));
        assertFalse("Map should not contain the new key", map.containsKey("secondKey"));
        assertEquals("Value associated with the original key must still be 10",
                Integer.valueOf(10), map.get("firstKey"));
        assertNull("Getting the new key should return null", map.get("secondKey"));
    }
}
