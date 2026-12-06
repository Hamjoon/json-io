package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_STest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First put – map is empty, should return null and store the entry
        Integer previous = map.put("firstKey", 10);
        assertNull("First put should return null when map is empty", previous);
        assertEquals("Value for firstKey should be stored", Integer.valueOf(10), map.get("firstKey"));
        assertEquals("Map size should be 1 after first put", 1, map.size());

        // Second put – replaces the existing entry (singleton behavior)
        Integer previous2 = map.put("secondKey", 20);
        assertEquals("Second put should return the previous value", Integer.valueOf(10), previous2);
        assertNull("Old key should no longer be present", map.get("firstKey"));
        assertEquals("New key should map to the new value", Integer.valueOf(20), map.get("secondKey"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());
    }
}
