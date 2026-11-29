package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_size_1_SBTest {

    @Test
    public void testInitialSizeAndSinglePut() {
        // A newly created SingletonMap should be empty.
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals("Size of a fresh SingletonMap must be 0", 0, map.size());

        // Adding a single entry should make the size 1.
        map.put("first", 1);
        assertEquals("Size after adding one entry must be 1", 1, map.size());

        // Verify that the entry is stored correctly.
        assertTrue("Map should contain the key 'first'", map.containsKey("first"));
        assertEquals("Value for key 'first' must be 1", Integer.valueOf(1), map.get("first"));
    }

    @Test
    public void testSecondPutThrowsExceptionAndSizeUnchanged() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("first", 1);
        assertEquals("Pre‑condition: size must be 1 before second put", 1, map.size());

        try {
            // Adding another entry with a different key should throw.
            map.put("second", 2);
            fail("Expected UnsupportedOperationException when adding a second distinct key");
        } catch (UnsupportedOperationException e) {
            // Expected exception – verify that the map state is unchanged.
            assertEquals("Size must remain 1 after failed second put", 1, map.size());
            assertTrue("Original key must still be present", map.containsKey("first"));
            assertFalse("Second key must not be present", map.containsKey("second"));
        }
    }
}
