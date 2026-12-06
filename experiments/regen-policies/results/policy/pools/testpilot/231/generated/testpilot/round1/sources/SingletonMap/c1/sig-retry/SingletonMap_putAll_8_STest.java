package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the behaviour of {@link SingletonMap#putAll(Map)}.
 * <p>
 * The current implementation of {@code SingletonMap} is immutable – any attempt to
 * modify it (including {@code putAll}) results in an {@link UnsupportedOperationException}.
 * This test verifies that the exception is thrown for various inputs and that the
 * original singleton entry remains unchanged.
 */
public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAllThrowsUnsupportedOperationException() {
        // Create a SingletonMap with a single entry via the constructor
        SingletonMap<String, Integer> singleton = new SingletonMap<>("key", 42);

        // 1. Attempt to putAll a map with a single entry – should throw
        Map<String, Integer> oneEntry = Collections.singletonMap("other", 99);
        try {
            singleton.putAll(oneEntry);
            fail("Expected UnsupportedOperationException when calling putAll on a SingletonMap");
        } catch (UnsupportedOperationException expected) {
            // expected – nothing to do
        }

        // 2. Attempt to putAll an empty map – should also throw
        Map<String, Integer> empty = Collections.emptyMap();
        try {
            singleton.putAll(empty);
            fail("Expected UnsupportedOperationException when calling putAll with an empty map on a SingletonMap");
        } catch (UnsupportedOperationException expected) {
            // expected – nothing to do
        }

        // 3. Attempt to putAll a map with multiple entries – should still throw
        Map<String, Integer> multi = Map.of("a", 1, "b", 2);
        try {
            singleton.putAll(multi);
            fail("Expected UnsupportedOperationException when calling putAll with a multi‑entry map on a SingletonMap");
        } catch (UnsupportedOperationException expected) {
            // expected – nothing to do
        }

        // Verify that the original entry is still present and unchanged
        assertEquals("SingletonMap should still contain exactly one entry", 1, singleton.size());
        assertTrue("SingletonMap should still contain the original key", singleton.containsKey("key"));
        assertEquals("Value associated with the original key should remain unchanged",
                Integer.valueOf(42), singleton.get("key"));
    }
}
