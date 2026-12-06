package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_clear_9_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        // Arrange: create a SingletonMap with a single entry
        String key = "testKey";
        Integer value = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Pre‑condition checks
        assertEquals("Map should contain exactly one entry before clear()", 1, map.size());
        assertFalse("Map should not be empty before clear()", map.isEmpty());
        assertTrue("Map should contain the key before clear()", map.containsKey(key));
        assertEquals("Value retrieved before clear() should match", value, map.get(key));

        // Act: clear the map – this operation is unsupported and should throw
        map.clear();
    }
}
