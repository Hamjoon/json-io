package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 123);

        // Removing the existing key should return the associated value.
        Integer removed = map.remove("foo");
        assertEquals(Integer.valueOf(123), removed);

        // After removal the map must be empty.
        assertTrue(map.isEmpty() || map.size() == 0);

        // Removing the same key again (now absent) must return null.
        assertNull(map.remove("foo"));

        // Removing a different, never‑present key must also return null.
        assertNull(map.remove("bar"));

        // The map should still be empty.
        assertTrue(map.isEmpty() || map.size() == 0);
    }
}
