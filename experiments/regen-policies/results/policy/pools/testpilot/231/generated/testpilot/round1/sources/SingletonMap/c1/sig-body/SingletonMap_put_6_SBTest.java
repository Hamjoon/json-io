package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonMap_put_6_SBTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // First insertion – should return null
        Integer firstResult = map.put("key", 10);
        assertNull("First put should return null", firstResult);

        // Second insertion with the same key – should return the previous value
        Integer secondResult = map.put("key", 20);
        assertEquals("Second put should return the previous value", Integer.valueOf(10), secondResult);

        // Insertion with a different key – should throw UnsupportedOperationException
        try {
            map.put("differentKey", 30);
            fail("Expected UnsupportedOperationException when adding a different key to SingletonMap");
        } catch (UnsupportedOperationException e) {
            // Verify the exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("Cannot add more than one item"));
        }
    }
}
