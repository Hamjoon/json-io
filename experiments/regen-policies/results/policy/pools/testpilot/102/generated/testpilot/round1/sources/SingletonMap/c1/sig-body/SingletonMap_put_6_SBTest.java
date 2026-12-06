package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonMap_put_6_SBTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // 1. First insertion – should return null and store the value
        Integer firstOld = map.put("key", 10);
        assertNull("First put should return null", firstOld);
        assertEquals("Value should be stored after first put", Integer.valueOf(10), map.get("key"));

        // 2. Second insertion with the same key – should return the previous value and replace it
        Integer secondOld = map.put("key", 20);
        assertEquals("Second put should return the previous value", Integer.valueOf(10), secondOld);
        assertEquals("Value should be updated after second put", Integer.valueOf(20), map.get("key"));

        // 3. Insertion with a different key – should throw UnsupportedOperationException
        try {
            map.put("differentKey", 30);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
            assertThat(expected.getMessage(),
                    containsString("Cannot add more than one item to a SingletonMap"));
        }
    }
}
