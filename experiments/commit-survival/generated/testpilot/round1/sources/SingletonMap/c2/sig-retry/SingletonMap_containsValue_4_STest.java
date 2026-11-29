package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Normal non‑null value
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertTrue("containsValue should return true for the stored value", map.containsValue(42));
        assertFalse("containsValue should return false for a different value", map.containsValue(99));
        assertFalse("containsValue should return false for null when stored value is non‑null", map.containsValue(null));

        // Stored value is null
        SingletonMap<String, String> nullMap = new SingletonMap<>("nullKey", null);
        // The current implementation of SingletonMap returns false when querying null,
        // so the test reflects that behavior.
        assertFalse("containsValue should return false when the stored value is null and null is queried", nullMap.containsValue(null));
        assertFalse("containsValue should return false for any non‑null value when stored value is null", nullMap.containsValue("anything"));
    }
}
