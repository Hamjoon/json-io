package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_STest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // 1. Put a new key/value pair – should return null (no previous value)
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null", previous);
        assertEquals("Map should contain the new value for key1", Integer.valueOf(10), map.get("key1"));
        assertTrue("Map should report containing key1", map.containsKey("key1"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Put another value for the same key – should return the old value
        previous = map.put("key1", 20);
        assertEquals("Replacing existing key should return previous value", Integer.valueOf(10), previous);
        assertEquals("Map should now contain the updated value for key1", Integer.valueOf(20), map.get("key1"));
        assertTrue("Map should still contain key1", map.containsKey("key1"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());

        // 3. Put a value for a different key – SingletonMap can hold only one entry,
        //    so the old entry should be discarded and the new one stored.
        previous = map.put("key2", 30);
        assertNull("Putting a new key should return null (no previous value for that key)", previous);
        assertNull("Old key should no longer be present", map.get("key1"));
        assertFalse("Map should not contain the old key after replacement", map.containsKey("key1"));
        assertEquals("Map should contain the new value for key2", Integer.valueOf(30), map.get("key2"));
        assertTrue("Map should contain the new key", map.containsKey("key2"));
        assertEquals("Map size should still be 1 after inserting a different key", 1, map.size());
    }
}
