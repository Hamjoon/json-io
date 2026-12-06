package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");

        // Verify initial state
        assertEquals("Map should contain one entry initially", 1, map.size());
        assertFalse("Map should not be empty initially", map.isEmpty());

        // Attempt to remove a non‑matching key; SingletonMap does not support removal,
        // so an UnsupportedOperationException is expected and the map must remain unchanged.
        try {
            map.remove("other");
            fail("Expected UnsupportedOperationException when removing a non‑matching key");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        assertEquals("Map size must remain unchanged after non‑matching remove", 1, map.size());
        assertFalse("Map should still not be empty after non‑matching remove", map.isEmpty());

        // Attempt to remove the existing key; also should throw UnsupportedOperationException
        try {
            map.remove("key");
            fail("Expected UnsupportedOperationException when removing the existing key");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        assertEquals("Map size must remain unchanged after attempting to remove the existing key", 1, map.size());
        assertFalse("Map should still not be empty after attempting to remove the existing key", map.isEmpty());

        // Subsequent remove calls should continue to throw UnsupportedOperationException
        try {
            map.remove("key");
            fail("Expected UnsupportedOperationException on subsequent remove calls");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
