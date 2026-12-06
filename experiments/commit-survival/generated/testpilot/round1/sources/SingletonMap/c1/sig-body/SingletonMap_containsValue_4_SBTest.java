package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // Normal case – map contains a single entry with value 42
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertTrue("containsValue should return true for the stored value", map.containsValue(42));
        assertFalse("containsValue should return false for a different value", map.containsValue(43));
        assertFalse("containsValue should return false for a value of a different type", map.containsValue("42"));

        // Edge case – map created with the default constructor (value is UNINITIALIZED)
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        assertFalse("containsValue should return false when the map is uninitialized", emptyMap.containsValue(42));
        assertFalse("containsValue should return false for any value when the map is uninitialized", emptyMap.containsValue(null));

        // Edge case – map holds a null value (if allowed by the implementation)
        // The implementation of containsValue uses value.equals(value), which would throw NPE if value is null.
        // Therefore we verify that a NullPointerException is thrown in this scenario.
        SingletonMap<String, Object> nullValueMap = new SingletonMap<>("k", null);
        try {
            nullValueMap.containsValue(null);
            fail("Expected NullPointerException when the stored value is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
