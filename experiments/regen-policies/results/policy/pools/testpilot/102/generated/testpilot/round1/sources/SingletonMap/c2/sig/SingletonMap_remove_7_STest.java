package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 123);

        // Removing the existing key should return the associated value
        Integer removedValue = map.remove("foo");
        assertEquals(Integer.valueOf(123), removedValue);

        // After removal the map must be empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // Removing the same key again must return null (nothing to remove)
        assertNull(map.remove("foo"));

        // Create another map to verify that removing a non‑existent key does not affect the map
        SingletonMap<String, Integer> map2 = new SingletonMap<>("bar", 456);
        assertNull(map2.remove("baz"));               // key "baz" is not present
        assertTrue(map2.containsKey("bar"));          // original entry is still present
        assertEquals(Integer.valueOf(456), map2.get("bar"));
    }
}
