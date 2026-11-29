package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SBUTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First insertion should succeed and return null
        Integer firstResult = map.put("key", 1);
        assertNull("First put should return null", firstResult);

        // Second insertion with the same key should replace the value and return the old value
        Integer secondResult = map.put("key", 2);
        assertEquals("Second put should return the previous value", Integer.valueOf(1), secondResult);

        // Verify that the map now holds the new value for the key
        assertEquals("Map should contain the new value after replacement", Integer.valueOf(2), map.get("key"));

        // Insertion with a different key must throw UnsupportedOperationException
        try {
            map.put("differentKey", 3);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
