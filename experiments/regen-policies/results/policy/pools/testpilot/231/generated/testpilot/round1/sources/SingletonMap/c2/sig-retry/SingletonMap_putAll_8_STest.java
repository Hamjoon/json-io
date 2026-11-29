package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#putAll(Map)}.
 *
 * The current implementation of {@code SingletonMap} does not allow any
 * modifications via {@code putAll}; it throws {@link UnsupportedOperationException}
 * for every attempt. This test verifies that behaviour and also checks that the
 * map remains unchanged after the failed operation.
 */
public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAllWithSingleEntryThrows() {
        // Arrange
        SingletonMap<String, Integer> singleton = new SingletonMap<>();
        Map<String, Integer> oneEntry = new HashMap<>();
        oneEntry.put("key", 42);

        // Act & Assert
        try {
            singleton.putAll(oneEntry);
            fail("Expected UnsupportedOperationException when calling putAll on SingletonMap");
        } catch (UnsupportedOperationException expected) {
            // expected path – optionally verify the message
            assertTrue("Exception message should mention that items cannot be added",
                    expected.getMessage().toLowerCase().contains("cannot add"));
        }

        // Verify that the map is still empty
        assertEquals("SingletonMap should remain empty after failed putAll", 0, singleton.size());
        assertFalse("SingletonMap should not contain any key after failed putAll", singleton.containsKey("key"));
    }

    @Test
    public void testPutAllWithMultipleEntriesThrows() {
        // Arrange
        SingletonMap<String, Integer> singleton = new SingletonMap<>();
        Map<String, Integer> twoEntries = new HashMap<>();
        twoEntries.put("a", 1);
        twoEntries.put("b", 2);

        // Act & Assert
        try {
            singleton.putAll(twoEntries);
            fail("Expected UnsupportedOperationException when calling putAll on SingletonMap with multiple entries");
        } catch (UnsupportedOperationException expected) {
            // expected path – optionally verify the message
            assertTrue("Exception message should mention that items cannot be added",
                    expected.getMessage().toLowerCase().contains("cannot add"));
        }

        // Verify that the map is still empty
        assertEquals("SingletonMap should remain empty after failed putAll", 0, singleton.size());
    }
}
