package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#clear()}.
 * <p>
 * The current implementation of {@code SingletonMap} does not support clearing
 * and throws {@link UnsupportedOperationException}. This test verifies that the
 * exception is thrown and that the map remains unchanged after the attempted
 * clear operation.
 * </p>
 */
public class SingletonMap_clear_9_STest {

    @Test
    public void testClearThrowsUnsupportedOperationException() {
        // Arrange: create a SingletonMap with a single entry
        String key = "testKey";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Verify the map is initially populated
        assertEquals("Initial size should be 1", 1, map.size());
        assertFalse("Map should not be empty initially", map.isEmpty());
        assertTrue("Map should contain the key before clear", map.containsKey(key));
        assertEquals("Value should be retrievable before clear", value, map.get(key));

        // Act & Assert: clear should throw UnsupportedOperationException
        try {
            map.clear();
            fail("Expected UnsupportedOperationException when calling clear()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify the map is unchanged after the failed clear
        assertEquals("Size should remain 1 after failed clear", 1, map.size());
        assertFalse("Map should still not be empty after failed clear", map.isEmpty());
        assertTrue("Map should still contain the key after failed clear", map.containsKey(key));
        assertEquals("Value should still be retrievable after failed clear", value, map.get(key));

        // Act & Assert again: a second clear should also throw
        try {
            map.clear();
            fail("Expected UnsupportedOperationException on second clear()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Final verification that the map state is still intact
        assertEquals("Size should still be 1 after second failed clear", 1, map.size());
        assertTrue("Map should still contain the key after second failed clear", map.containsKey(key));
    }
}
