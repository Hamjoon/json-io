package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_STest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // 1. Put the first entry – should return null and store the value
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null", previous);
        assertEquals("Value for key1 should be 10", Integer.valueOf(10), map.get("key1"));
        assertEquals("Map size should be 1 after first put", 1, map.size());

        // 2. Put with the same key – should return the old value and replace it
        previous = map.put("key1", 20);
        assertEquals("Second put with same key should return previous value 10", Integer.valueOf(10), previous);
        assertEquals("Value for key1 should be updated to 20", Integer.valueOf(20), map.get("key1"));
        assertEquals("Map size should remain 1 after replacing same key", 1, map.size());

        // 3. Attempt to put a different key – SingletonMap does not allow more than one distinct key
        try {
            map.put("key2", 30);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the original entry is still intact
        assertEquals("Original key should still be present after failed insert", Integer.valueOf(20), map.get("key1"));
        assertNull("New key should not be present after failed insert", map.get("key2"));
        assertEquals("Map size should still be 1 after failed insert", 1, map.size());
    }
}
