package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveExistingKeyThrows() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 123);

        // Attempting to remove the existing key must throw UnsupportedOperationException
        map.remove("foo");
    }

    @Test
    public void testMapUnchangedAfterFailedRemove() {
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 123);

        try {
            map.remove("foo");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // The map should still contain its original entry
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());
        assertTrue(map.containsKey("foo"));
        assertEquals(Integer.valueOf(123), map.get("foo"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveNonExistentKeyThrows() {
        // Create another map with a single entry
        SingletonMap<String, Integer> map2 = new SingletonMap<>("bar", 456);

        // Removing a key that does not exist must also throw UnsupportedOperationException
        map2.remove("baz");
    }

    @Test
    public void testMapUnchangedAfterFailedRemoveOfNonExistentKey() {
        SingletonMap<String, Integer> map2 = new SingletonMap<>("bar", 456);

        try {
            map2.remove("baz");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Original entry must still be present
        assertTrue(map2.containsKey("bar"));
        assertEquals(Integer.valueOf(456), map2.get("bar"));
        assertEquals(1, map2.size());
    }
}
