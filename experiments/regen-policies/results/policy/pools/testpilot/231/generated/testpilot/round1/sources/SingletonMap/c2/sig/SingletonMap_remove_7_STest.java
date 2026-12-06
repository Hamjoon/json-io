package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a SingletonMap with a single entry
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 123);

        // Attempt to remove a key that does NOT exist
        Integer nonExistingRemoval = map.remove("bar");
        assertNull("Removing a non‑existing key should return null", nonExistingRemoval);
        assertEquals("Map size should remain unchanged after failed removal", 1, map.size());
        assertEquals("The original entry must still be present", Integer.valueOf(123), map.get("foo"));

        // Remove the existing key
        Integer removedValue = map.remove("foo");
        assertEquals("Removing the existing key should return its value", Integer.valueOf(123), removedValue);
        assertTrue("Map should be empty after removing its sole entry", map.isEmpty());
        assertEquals("Size should be zero after removal", 0, map.size());
        assertNull("Getting the removed key should now return null", map.get("foo"));

        // Subsequent removal of the same (now absent) key should again return null
        assertNull("Removing an already removed key should return null", map.remove("foo"));
    }
}
