package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#putAll(Map)}.
 */
public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAll() {
        // Create a SingletonMap and put an initial entry.
        SingletonMap<String, Integer> singleton = new SingletonMap<>();
        singleton.put("initial", 0);
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(0), singleton.get("initial"));

        // Prepare a source map with a deterministic iteration order.
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("first", 1);
        source.put("second", 2);
        source.put("third", 3); // this will be the last entry processed

        // Apply putAll – the SingletonMap should end up containing only the last entry.
        singleton.putAll(source);

        // Verify that the map now contains exactly one entry: the last one from the source map.
        assertEquals(1, singleton.size());
        assertTrue(singleton.containsKey("third"));
        assertEquals(Integer.valueOf(3), singleton.get("third"));

        // Ensure that previous keys are no longer present.
        assertFalse(singleton.containsKey("initial"));
        assertFalse(singleton.containsKey("first"));
        assertFalse(singleton.containsKey("second"));
    }
}
