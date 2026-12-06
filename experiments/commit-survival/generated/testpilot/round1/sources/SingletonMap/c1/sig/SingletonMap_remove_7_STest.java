package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SingletonMap#remove(Object)}.
 */
public class SingletonMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a SingletonMap with a known key/value pair.
        SingletonMap<String, Integer> map = new SingletonMap<>("alpha", 123);

        // Verify initial state.
        assertEquals("Initial size must be 1", 1, map.size());
        assertTrue("Map must contain the key before removal", map.containsKey("alpha"));
        assertEquals("Value associated with key must be correct", Integer.valueOf(123), map.get("alpha"));

        // Remove the existing key and verify the returned value.
        Integer removed = map.remove("alpha");
        assertEquals("remove() should return the previous value", Integer.valueOf(123), removed);

        // After removal the map should be empty.
        assertEquals("Map should be empty after removal", 0, map.size());
        assertTrue("Map should report empty after removal", map.isEmpty());
        assertNull("get() should return null for the removed key", map.get("alpha"));
        assertFalse("containsKey() should be false after removal", map.containsKey("alpha"));

        // Re‑populate the map to test removal of a non‑existent key.
        map = new SingletonMap<>("beta", 456);
        Integer notRemoved = map.remove("nonexistent");
        assertNull("remove() should return null when key is not present", notRemoved);
        // The map must remain unchanged.
        assertEquals("Size must stay 1 when removing a non‑existent key", 1, map.size());
        assertTrue("Map must still contain the original key", map.containsKey("beta"));
        assertEquals("Original value must remain unchanged", Integer.valueOf(456), map.get("beta"));
    }
}
