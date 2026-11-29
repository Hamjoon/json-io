package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#put(Object, Object)}.
 */
public class SingletonMap_put_6_STest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, String> map = new SingletonMap<>();

        // The map should be empty initially
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // First insertion – no previous value should be returned
        String previous = map.put("key", "value1");
        assertNull("First put should return null", previous);
        assertEquals("value1", map.get("key"));
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        // Second insertion with the same key – should replace the value and return the old one
        previous = map.put("key", "value2");
        assertEquals("value1", previous);
        assertEquals("value2", map.get("key"));
        assertEquals(1, map.size());

        // Verify that the map still reports a single entry via entrySet
        assertEquals(1, map.entrySet().size());
        Map.Entry<String, String> entry = map.entrySet().iterator().next();
        assertEquals("key", entry.getKey());
        assertEquals("value2", entry.getValue());
    }
}
