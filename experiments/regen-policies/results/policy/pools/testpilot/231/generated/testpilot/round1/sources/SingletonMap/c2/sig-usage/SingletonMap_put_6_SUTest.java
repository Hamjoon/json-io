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

        // Second insertion with a different key – SingletonMap should replace the existing entry
        Integer previous2 = map.put("key2", 20);
        assertEquals("Second put should return the previous value (10)", Integer.valueOf(10), previous2);
        assertEquals("Map should still contain exactly one entry after replacement", 1, map.size());
        assertNull("Old key (key1) should no longer be present", map.get("key1"));
        assertEquals("New key (key2) should map to 20", Integer.valueOf(20), map.get("key2"));

        // Third insertion with the same key as the current entry – should replace the value
        Integer previous3 = map.put("key2", 30);
        assertEquals("Third put should return the previous value (20)", Integer.valueOf(20), previous3);
        assertEquals("Map should still contain exactly one entry after updating same key", 1, map.size());
        assertEquals("Key2 should now map to the new value 30", Integer.valueOf(30), map.get("key2"));
    }
}
