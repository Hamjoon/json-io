package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SBUTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // 1. First insertion should succeed and return null
        Integer firstResult = map.put("key1", 10);
        assertNull("First put should return null", firstResult);
        // Verify internal state via a second put with same key
        Integer secondResult = map.put("key1", 20);
        assertEquals("Second put with same key should return previous value", Integer.valueOf(10), secondResult);
        // Verify that the value was updated
        Integer thirdResult = map.put("key1", 30);
        assertEquals("Third put with same key should return previous value", Integer.valueOf(20), thirdResult);

        // 2. Attempt to add a different key should throw UnsupportedOperationException
        try {
            map.put("differentKey", 40);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected exception
            assertEquals("Cannot add more than one item to a SingletonMap", e.getMessage());
        }
    }
}
