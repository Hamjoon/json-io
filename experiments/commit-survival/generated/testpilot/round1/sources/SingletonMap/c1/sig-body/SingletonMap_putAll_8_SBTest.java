package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link SingletonMap}.
 * The method is expected to throw {@link UnsupportedOperationException}
 * because a {@code SingletonMap} is immutable.
 */
public class SingletonMap_putAll_8_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: a SingletonMap with a single entry
        SingletonMap<String, Integer> singleton = new SingletonMap<>("key", 42);

        // A map to attempt to add – could be empty or contain entries
        Map<String, Integer> toAdd = new HashMap<>();
        toAdd.put("anotherKey", 99);
        toAdd.put("key", 100); // even a duplicate key should not be allowed

        // Act & Assert: putAll must throw UnsupportedOperationException
        try {
            singleton.putAll(toAdd);
            fail("Expected UnsupportedOperationException to be thrown by putAll");
        } catch (UnsupportedOperationException expected) {
            // expected path – nothing to do
        }

        // Verify that the original singleton map is unchanged
        assertEquals("SingletonMap should still contain its original key", Integer.valueOf(42), singleton.get("key"));
        assertEquals("SingletonMap should contain exactly one entry", 1, singleton.size());
        assertFalse("SingletonMap should not contain the added key", singleton.containsKey("anotherKey"));
    }
}
