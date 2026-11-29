package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link SingletonMap}.
 * The method is expected to always throw {@link UnsupportedOperationException}
 * because a {@code SingletonMap} cannot accept additional entries.
 */
public class SingletonMap_putAll_8_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: create a SingletonMap with a single entry.
        SingletonMap<String, String> singleton = new SingletonMap<>("key1", "value1");

        // Prepare a map to attempt to add.
        Map<String, String> extra = Collections.singletonMap("key2", "value2");

        // Act & Assert: putAll must throw UnsupportedOperationException.
        try {
            singleton.putAll(extra);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Expected path – verify the message is as defined in the implementation.
            assertEquals("Cannot add items to SingletonMap", e.getMessage());
        }

        // Verify that the original entry is still present and unchanged.
        assertEquals(1, singleton.size());
        assertTrue(singleton.containsKey("key1"));
        assertEquals("value1", singleton.get("key1"));
        // The extra key must not have been added.
        assertFalse(singleton.containsKey("key2"));
    }
}
