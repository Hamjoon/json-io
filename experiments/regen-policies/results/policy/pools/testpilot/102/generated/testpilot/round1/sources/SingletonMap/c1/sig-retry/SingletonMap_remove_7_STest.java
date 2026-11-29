package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_STest {

    @Test
    public void testRemoveThrowsUnsupportedOperationException() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 123);

        // Attempting to remove any key must throw UnsupportedOperationException.
        try {
            map.remove("foo");
            fail("Expected UnsupportedOperationException when removing existing key");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // The map should still contain the original entry.
        assertEquals(Integer.valueOf(123), map.get("foo"));
        assertFalse(map.isEmpty());

        // Removing a different, never‑present key must also throw the same exception.
        try {
            map.remove("bar");
            fail("Expected UnsupportedOperationException when removing non‑existent key");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // The map should remain unchanged.
        assertEquals(Integer.valueOf(123), map.get("foo"));
        assertFalse(map.isEmpty());
    }
}
