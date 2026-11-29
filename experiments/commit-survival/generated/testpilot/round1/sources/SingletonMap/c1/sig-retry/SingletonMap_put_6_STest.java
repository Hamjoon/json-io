package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_STest {

    /**
     * Verify that a SingletonMap accepts the first entry, and that a subsequent
     * put with the same key replaces the value and returns the previous one.
     */
    @Test
    public void testPutSameKeyReplacement() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // 1. Put a new key/value pair – should return null (no previous value)
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null", previous);
        assertEquals("Map should contain the new value for key1", Integer.valueOf(10), map.get("key1"));
        assertTrue("Map should report containing key1", map.containsKey("key1"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Put another value for the same key – should return the old value
        previous = map.put("key1", 20);
        assertEquals("Replacing existing key should return previous value", Integer.valueOf(10), previous);
        assertEquals("Map should now contain the updated value for key1", Integer.valueOf(20), map.get("key1"));
        assertTrue("Map should still contain key1", map.containsKey("key1"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());
    }

    /**
     * Verify that attempting to add a different key to a non‑empty SingletonMap
     * throws an UnsupportedOperationException and leaves the original entry
     * untouched.
     */
    @Test
    public void testPutDifferentKeyThrows() {
        // Create a map that already contains one entry
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("key1", 20); // populate with a single entry

        // 3. Attempt to put a value for a different key – should throw
        try {
            map.put("key2", 30);
            fail("Putting a new key into a non‑empty SingletonMap should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected – verify the map is unchanged
            assertEquals("Map should still contain the original value for key1", Integer.valueOf(20), map.get("key1"));
            assertTrue("Map should still contain key1", map.containsKey("key1"));
            assertFalse("Map should not contain key2", map.containsKey("key2"));
            assertEquals("Map size should remain 1", 1, map.size());
        }
    }
}
