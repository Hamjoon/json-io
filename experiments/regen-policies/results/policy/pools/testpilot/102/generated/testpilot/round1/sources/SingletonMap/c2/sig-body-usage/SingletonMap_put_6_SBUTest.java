package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SBUTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // 1. First insertion should succeed and return null
        Integer firstReturn = map.put("key", 1);
        assertNull("First put should return null", firstReturn);
        assertEquals("Value should be stored after first put", Integer.valueOf(1), map.get("key"));

        // 2. Inserting the same key should replace the value and return the old value
        Integer secondReturn = map.put("key", 2);
        assertEquals("Second put should return the previous value", Integer.valueOf(1), secondReturn);
        assertEquals("Value should be updated after second put", Integer.valueOf(2), map.get("key"));

        // 3. Attempting to add a different key must throw UnsupportedOperationException
        try {
            map.put("differentKey", 3);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
            assertEquals("Exception message should match",
                    "Cannot add more than one item to a SingletonMap",
                    expected.getMessage());
        }
    }
}
