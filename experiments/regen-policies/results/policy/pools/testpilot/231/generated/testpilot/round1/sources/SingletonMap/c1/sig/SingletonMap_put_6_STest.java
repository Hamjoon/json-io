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

        // Insert a different key – should replace the existing entry and return the old value
        previous = map.put("secondKey", 20);
        assertEquals("Putting a different key should return the previous value", Integer.valueOf(10), previous);
        assertNull("Old key should no longer be present", map.get("firstKey"));
        assertEquals("Map should now contain the new key/value", Integer.valueOf(20), map.get("secondKey"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());

        // Insert the same key again – should update the value and return the previous one
        previous = map.put("secondKey", 30);
        assertEquals("Putting the same key should return the previous value for that key", Integer.valueOf(20), previous);
        assertEquals("Map should contain the updated value for the same key", Integer.valueOf(30), map.get("secondKey"));
        assertEquals("Map size should still be 1 after updating same key", 1, map.size());
    }
}
