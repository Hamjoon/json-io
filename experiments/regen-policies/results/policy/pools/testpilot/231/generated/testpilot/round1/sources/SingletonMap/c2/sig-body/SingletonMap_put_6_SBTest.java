package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SBTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First insertion should succeed and return null (no previous value)
        Integer firstResult = map.put("key", 10);
        assertNull("First put should return null", firstResult);

        // Second insertion with the same key should replace the value and return the old value
        Integer secondResult = map.put("key", 20);
        assertEquals("Second put should return the previous value", Integer.valueOf(10), secondResult);

        // Verify that the value was indeed replaced by performing another put with the same key
        Integer thirdResult = map.put("key", 30);
        assertEquals("Third put should return the previous value", Integer.valueOf(20), thirdResult);

        // Attempting to add a different key must throw UnsupportedOperationException
        try {
            map.put("differentKey", 40);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
