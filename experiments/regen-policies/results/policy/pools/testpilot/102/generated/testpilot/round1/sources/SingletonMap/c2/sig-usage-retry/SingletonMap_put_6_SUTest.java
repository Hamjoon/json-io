package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SingletonMap#put(Object, Object)} method.
 */
public class SingletonMap_put_6_SUTest {

    @Test
    public void testPut() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // 1. Put a first entry – should return null (no previous value)
        Integer previous = map.put("one", 1);
        assertNull("First put should return null", previous);
        assertThat("Map should contain exactly one entry", map.size(), Matchers.is(1));
        assertEquals("Key should be stored correctly", "one", map.keySet().iterator().next());
        assertEquals("Value should be stored correctly", Integer.valueOf(1), map.get("one"));

        // 2. Put another value for the same key – should return the old value and replace it
        Integer oldValue = map.put("one", 42);
        assertEquals("Second put with same key should return previous value", Integer.valueOf(1), oldValue);
        assertThat("Map size must stay 1 after replacement", map.size(), Matchers.is(1));
        assertEquals("Value should be updated to the new one", Integer.valueOf(42), map.get("one"));

        // 3. Attempt to put a value with a different key – should throw UnsupportedOperationException
        try {
            map.put("two", 2);
            fail("Putting a different key should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the map is unchanged after the failed put
        assertThat("Map size must still be 1 after failed put", map.size(), Matchers.is(1));
        assertEquals("Original key should still be present", Integer.valueOf(42), map.get("one"));
        assertNull("New key should not be present", map.get("two"));
    }
}
