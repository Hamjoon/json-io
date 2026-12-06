package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#putAll(Map)}.
 *
 * The current implementation of {@link SingletonMap} does not support mutation
 * operations such as {@code putAll}.  Therefore the expected behaviour is that
 * an {@link UnsupportedOperationException} is thrown and the original content
 * of the map remains unchanged.
 */
public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAllThrowsUnsupportedOperationException() {
        // Create a SingletonMap that already contains one entry.
        // The constructor (K key, V value) creates a map with a single mapping.
        SingletonMap<String, Integer> singleton = new SingletonMap<>("first", 1);

        // Verify the initial state.
        assertFalse("SingletonMap should not be empty initially", singleton.isEmpty());
        assertEquals("Initial size must be 1", 1, singleton.size());
        assertTrue("SingletonMap must contain the initial key", singleton.containsKey("first"));
        assertEquals(Integer.valueOf(1), singleton.get("first"));

        // Prepare a source map with a different entry.
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("second", 2);

        // Attempt to call putAll – the operation must fail with
        // UnsupportedOperationException.
        try {
            singleton.putAll(source);
            fail("Expected UnsupportedOperationException when calling putAll on SingletonMap");
        } catch (UnsupportedOperationException expected) {
            // expected – nothing to do
        }

        // After the failed putAll the original entry must still be present.
        assertEquals("Size must remain 1 after failed putAll", 1, singleton.size());
        assertTrue("Original key must still be present", singleton.containsKey("first"));
        assertEquals(Integer.valueOf(1), singleton.get("first"));
        assertFalse("New key must not have been added", singleton.containsKey("second"));
    }

    @Test
    public void testPutAllWithEmptyMapThrowsUnsupportedOperationException() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, Integer> singleton = new SingletonMap<>("only", 42);

        // Empty source map.
        Map<String, Integer> empty = new LinkedHashMap<>();

        // putAll must still throw, even if the supplied map is empty.
        try {
            singleton.putAll(empty);
            fail("Expected UnsupportedOperationException when calling putAll with an empty map");
        } catch (UnsupportedOperationException expected) {
            // expected – nothing to do
        }

        // Verify the map is unchanged.
        assertEquals("Size must remain 1 after failed empty putAll", 1, singleton.size());
        assertTrue("Original key must still be present", singleton.containsKey("only"));
        assertEquals(Integer.valueOf(42), singleton.get("only"));
    }
}
