package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SBTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First insertion – should return null and store the entry
        Integer firstResult = map.put("key", 10);
        assertNull("First put should return null", firstResult);

        // Second insertion with the same key – should return the previous value
        Integer secondResult = map.put("key", 20);
        assertEquals("Second put should return the previous value (10)", Integer.valueOf(10), secondResult);

        // Third insertion with the same key – should return the previous value (20)
        Integer thirdResult = map.put("key", 30);
        assertEquals("Third put should return the previous value (20)", Integer.valueOf(20), thirdResult);

        // Attempt to insert a different key – should throw UnsupportedOperationException
        try {
            map.put("differentKey", 40);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }
    }
}
