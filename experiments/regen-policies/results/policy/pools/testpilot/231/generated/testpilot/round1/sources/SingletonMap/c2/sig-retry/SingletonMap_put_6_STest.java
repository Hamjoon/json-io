package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_STest {

    @Test
    public void testPutSameKeyReplaces() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First put – map is empty, should return null and store the entry
        Integer previous = map.put("key", 10);
        assertNull("First put should return null when map is empty", previous);
        assertEquals("Value for key should be stored", Integer.valueOf(10), map.get("key"));
        assertEquals("Map size should be 1 after first put", 1, map.size());

        // Second put – same key, should replace the existing value
        Integer previous2 = map.put("key", 20);
        assertEquals("Second put with same key should return the previous value", Integer.valueOf(10), previous2);
        assertEquals("New value should be stored for the same key", Integer.valueOf(20), map.get("key"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());
    }

    @Test
    public void testPutDifferentKeyThrows() {
        // Create an empty SingletonMap and add one entry
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("firstKey", 10);
        assertEquals(1, map.size());

        // Attempt to add a different key – should throw UnsupportedOperationException
        UnsupportedOperationException thrown = assertThrows(
                UnsupportedOperationException.class,
                () -> map.put("secondKey", 20)
        );
        assertEquals("Cannot add more than one item to a SingletonMap", thrown.getMessage());

        // Verify original entry is unchanged
        assertEquals(Integer.valueOf(10), map.get("firstKey"));
        assertNull("Second key should not be present", map.get("secondKey"));
        assertEquals("Map size should still be 1", 1, map.size());
    }
}
