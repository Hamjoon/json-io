package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SBUTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First insertion – should succeed and return null
        Integer firstResult = map.put("key", 1);
        assertNull("First put should return null", firstResult);
        assertEquals(Integer.valueOf(1), map.get("key"));

        // Second insertion with the same key – should replace value and return old value
        Integer secondResult = map.put("key", 2);
        assertEquals("Second put should return the previous value", Integer.valueOf(1), secondResult);
        assertEquals(Integer.valueOf(2), map.get("key"));

        // Insertion with a different key – should throw UnsupportedOperationException
        try {
            map.put("differentKey", 3);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
