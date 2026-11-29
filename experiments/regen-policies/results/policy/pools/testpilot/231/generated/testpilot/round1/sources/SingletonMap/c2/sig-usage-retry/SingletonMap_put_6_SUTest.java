package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SUTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First insertion – map is empty, so put should return null
        Integer previous1 = map.put("key1", 10);
        assertNull("First put should return null when map is empty", previous1);
        assertEquals("Map should contain exactly one entry after first put", 1, map.size());
        assertEquals("Value for key1 should be 10", Integer.valueOf(10), map.get("key1"));

        // Second insertion with a different key – SingletonMap does NOT allow a second key,
        // it should throw UnsupportedOperationException and leave the map unchanged.
        try {
            map.put("key2", 20);
            fail("Putting a second, different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the map is still unchanged after the failed put
        assertEquals("Map should still contain exactly one entry after failed second put", 1, map.size());
        assertEquals("Original key (key1) should still be present", Integer.valueOf(10), map.get("key1"));
        assertNull("New key (key2) should not be present", map.get("key2"));

        // Third insertion with the same key as the current entry – should replace the value
        Integer previous3 = map.put("key1", 30);
        assertEquals("Third put should return the previous value (10)", Integer.valueOf(10), previous3);
        assertEquals("Map should still contain exactly one entry after updating same key", 1, map.size());
        assertEquals("Key1 should now map to the new value 30", Integer.valueOf(30), map.get("key1"));
    }
}
