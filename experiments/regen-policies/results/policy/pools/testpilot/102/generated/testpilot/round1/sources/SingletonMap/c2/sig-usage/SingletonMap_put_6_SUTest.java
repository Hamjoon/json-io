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

        // 3. Put a value with a different key – SingletonMap replaces the existing entry
        Integer replaced = map.put("two", 2);
        assertEquals("Putting a different key should return the previous value", Integer.valueOf(42), replaced);
        assertThat("Map size must still be 1 after key change", map.size(), Matchers.is(1));
        assertEquals("Old key should no longer be present", null, map.get("one"));
        assertEquals("New key should be present with correct value", Integer.valueOf(2), map.get("two"));
    }
}
