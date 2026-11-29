package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_put_6_SBTest {

    @Test
    public void testPut() {
        // Create a fresh SingletonMap instance
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // 1. First insertion – should return null
        Integer firstResult = map.put("key", 10);
        assertNull("First put should return null", firstResult);

        // 2. Second insertion with the same key – should return the previous value (10)
        Integer secondResult = map.put("key", 20);
        assertEquals("Second put with same key should return previous value", Integer.valueOf(10), secondResult);

        // 3. Insertion with a different key – should throw UnsupportedOperationException
        try {
            map.put("differentKey", 30);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
