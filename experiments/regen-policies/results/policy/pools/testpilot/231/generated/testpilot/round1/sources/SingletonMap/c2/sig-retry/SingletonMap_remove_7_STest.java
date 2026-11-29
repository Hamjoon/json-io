package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_STest {

    @Test
    public void testRemoveUnsupported() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 123);

        // Attempt to remove a key that does NOT exist – should throw UnsupportedOperationException
        try {
            map.remove("bar");
            fail("Expected UnsupportedOperationException when removing a non‑existing key");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify that the map is unchanged
        assertEquals("Map size should remain unchanged after failed removal", 1, map.size());
        assertEquals("The original entry must still be present", Integer.valueOf(123), map.get("foo"));

        // Attempt to remove the existing key – should also throw UnsupportedOperationException
        try {
            map.remove("foo");
            fail("Expected UnsupportedOperationException when removing the existing key");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify that the map is still unchanged after the second attempt
        assertEquals("Map size should still be 1 after attempted removal of existing key", 1, map.size());
        assertEquals("The original entry must still be present after attempted removal", Integer.valueOf(123), map.get("foo"));
    }
}
