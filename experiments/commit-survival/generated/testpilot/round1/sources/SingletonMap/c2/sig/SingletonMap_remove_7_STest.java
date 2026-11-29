package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_STest {

    @Test
    public void testRemove() {
        // --- Scenario 1: remove the existing key ------------------------------
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 123);

        // remove should return the associated value
        Integer removed = map.remove("foo");
        assertEquals(Integer.valueOf(123), removed);

        // after removal the map must be empty
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());

        // subsequent remove on the same key must return null
        assertNull(map.remove("foo"));

        // --- Scenario 2: attempt to remove a non‑present key ------------------
        SingletonMap<String, String> map2 = new SingletonMap<>("bar", "value");

        // removing a different key must return null and leave the map unchanged
        assertNull(map2.remove("baz"));
        assertEquals("value", map2.get("bar"));
        assertEquals(1, map2.size());
        assertFalse(map2.isEmpty());
    }
}
