package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class SingletonMap_put_6_STest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First insertion – map is empty, so put should return null
        Integer previous = map.put("firstKey", 10);
        assertNull("First put should return null when map is empty", previous);
        assertEquals("Map should contain the newly added value", Integer.valueOf(10), map.get("firstKey"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // Attempt to insert a different key – should throw UnsupportedOperationException
        try {
            map.put("secondKey", 20);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify the original entry is still present and unchanged
        assertEquals("Original key should still be present", Integer.valueOf(10), map.get("firstKey"));
        assertNull("Second key should not be present", map.get("secondKey"));
        assertEquals("Map size should still be 1 after failed insertion", 1, map.size());

        // Insert the same key again – should update the value and return the previous one
        previous = map.put("firstKey", 30);
        assertEquals("Putting the same key should return the previous value for that key", Integer.valueOf(10), previous);
        assertEquals("Map should contain the updated value for the same key", Integer.valueOf(30), map.get("firstKey"));
        assertEquals("Map size should still be 1 after updating same key", 1, map.size());
    }
}
