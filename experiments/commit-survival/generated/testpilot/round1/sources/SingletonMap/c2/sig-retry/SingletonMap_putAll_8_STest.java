package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#putAll(Map)}.
 * <p>
 * The current implementation of {@code SingletonMap} does not support {@code putAll},
 * and throws {@link UnsupportedOperationException}. This test verifies that behaviour
 * and also ensures that the map remains unchanged after the attempted operation.
 * </p>
 */
public class SingletonMap_putAll_8_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllThrowsUnsupportedOperationException() {
        // Create a SingletonMap and put an initial entry.
        SingletonMap<String, Integer> singleton = new SingletonMap<>();
        singleton.put("initial", 0);
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(0), singleton.get("initial"));

        // Prepare a source map with a deterministic iteration order.
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("first", 1);
        source.put("second", 2);
        source.put("third", 3);

        // The call must throw UnsupportedOperationException.
        singleton.putAll(source);
    }

    @Test
    public void testMapUnchangedAfterFailedPutAll() {
        // Create a SingletonMap and put an initial entry.
        SingletonMap<String, Integer> singleton = new SingletonMap<>();
        singleton.put("initial", 0);
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(0), singleton.get("initial"));

        // Prepare a source map.
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("first", 1);
        source.put("second", 2);
        source.put("third", 3);

        // Attempt putAll and capture the exception.
        try {
            singleton.putAll(source);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify that the original entry is still present and unchanged.
        assertEquals(1, singleton.size());
        assertTrue(singleton.containsKey("initial"));
        assertEquals(Integer.valueOf(0), singleton.get("initial"));
        assertFalse(singleton.containsKey("first"));
        assertFalse(singleton.containsKey("second"));
        assertFalse(singleton.containsKey("third"));
    }
}
