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

        // 2nd put – replaces the existing entry, should return the old value (10)
        Integer previous2 = map.put("secondKey", 20);
        assertEquals("Second put should return the previous value (10)", Integer.valueOf(10), previous2);
        assertEquals("Map size must remain 1 after replacement", 1, map.size());
        assertThat(map, Matchers.hasEntry("secondKey", 20));
        assertTrue("Map should now contain the new key", map.containsKey("secondKey"));
        assertFalse("Old key should no longer be present", map.containsKey("firstKey"));
        assertEquals("Value associated with the new key must be 20", Integer.valueOf(20), map.get("secondKey"));
        assertNull("Getting the old key should return null", map.get("firstKey"));
    }
}
