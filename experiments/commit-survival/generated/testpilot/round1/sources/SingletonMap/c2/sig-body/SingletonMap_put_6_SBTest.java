package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SBTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First insertion – should return null
        Integer firstResult = map.put("key", 10);
        assertNull("The first put should return null", firstResult);

        // Second insertion with the same key – should return the previous value
        Integer secondResult = map.put("key", 20);
        assertEquals("The second put with the same key should return the old value",
                Integer.valueOf(10), secondResult);

        // Insertion with a different key – should throw UnsupportedOperationException
        try {
            map.put("differentKey", 30);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
