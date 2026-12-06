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
        // Create an empty SingletonMap
        SingletonMap<String, Integer> singleton = new SingletonMap<>();

        // Verify it starts empty
        assertTrue("SingletonMap should be empty initially", singleton.isEmpty());
        assertEquals("Initial size should be 0", 0, singleton.size());

        // Prepare a source map with two entries; LinkedHashMap preserves insertion order
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("first", 1);
        source.put("second", 2);

        // Apply putAll – the SingletonMap can only hold one entry, so the last entry should win
        singleton.putAll(source);

        // After putAll the map must still contain exactly one entry
        assertEquals("SingletonMap must contain exactly one entry after putAll", 1, singleton.size());
        assertFalse("SingletonMap must not be empty after putAll", singleton.isEmpty());

        // The retained entry must be the *last* entry from the source map
        assertTrue("SingletonMap should contain the key of the last entry", singleton.containsKey("second"));
        assertEquals("Value for the retained key must match the last entry's value", Integer.valueOf(2), singleton.get("second"));
        assertFalse("SingletonMap must not contain the first key", singleton.containsKey("first"));

        // Now test putAll with an empty map – the existing entry must stay unchanged
        Map<String, Integer> empty = new LinkedHashMap<>();
        singleton.putAll(empty);
        assertEquals("Size must remain 1 after putting an empty map", 1, singleton.size());
        assertTrue("Key 'second' must still be present after empty putAll", singleton.containsKey("second"));
        assertEquals("Value must remain unchanged after empty putAll", Integer.valueOf(2), singleton.get("second"));
    }
}
