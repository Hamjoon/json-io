package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;

/**
 * Tests for {@link SingletonMap#remove(Object)}.
 *
 * The {@code SingletonMap} is immutable – removal operations are not supported and must
 * throw {@link UnsupportedOperationException}. The tests verify that the exception is
 * thrown for both existing and non‑existent keys and that the map remains unchanged.
 */
public class SingletonMap_remove_7_STest {

    @Test
    public void testRemoveExistingKeyThrows() {
        // Create a SingletonMap with a known key/value pair.
        SingletonMap<String, Integer> map = new SingletonMap<>("alpha", 123);

        // Verify initial state.
        assertEquals("Initial size must be 1", 1, map.size());
        assertTrue("Map must contain the key before removal", map.containsKey("alpha"));
        assertEquals("Value associated with key must be correct", Integer.valueOf(123), map.get("alpha"));

        // Attempt to remove the existing key – should throw UnsupportedOperationException.
        UnsupportedOperationException thrown = assertThrows(
                UnsupportedOperationException.class,
                () -> map.remove("alpha")
        );
        assertEquals("Cannot remove item from SingletonMap", thrown.getMessage());

        // The map must remain unchanged.
        assertEquals("Map size must stay 1 after failed removal", 1, map.size());
        assertTrue("Map must still contain the key after failed removal", map.containsKey("alpha"));
        assertEquals("Value must remain unchanged after failed removal", Integer.valueOf(123), map.get("alpha"));
    }

    @Test
    public void testRemoveNonexistentKeyThrows() {
        // Re‑populate the map with a different entry.
        SingletonMap<String, Integer> map = new SingletonMap<>("beta", 456);

        // Verify initial state.
        assertEquals("Initial size must be 1", 1, map.size());
        assertTrue("Map must contain the key before removal", map.containsKey("beta"));
        assertEquals("Value associated with key must be correct", Integer.valueOf(456), map.get("beta"));

        // Attempt to remove a key that does not exist – should also throw UnsupportedOperationException.
        UnsupportedOperationException thrown = assertThrows(
                UnsupportedOperationException.class,
                () -> map.remove("nonexistent")
        );
        assertEquals("Cannot remove item from SingletonMap", thrown.getMessage());

        // The map must remain unchanged.
        assertEquals("Size must stay 1 when removing a non‑existent key", 1, map.size());
        assertTrue("Map must still contain the original key", map.containsKey("beta"));
        assertEquals("Original value must remain unchanged", Integer.valueOf(456), map.get("beta"));
    }
}
