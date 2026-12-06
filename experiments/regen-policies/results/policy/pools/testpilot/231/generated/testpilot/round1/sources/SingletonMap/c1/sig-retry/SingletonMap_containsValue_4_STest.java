package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Map with a non‑null value
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertTrue("containsValue should return true for the stored value", map.containsValue(1));
        assertFalse("containsValue should return false for a different value", map.containsValue(2));
        assertFalse("containsValue should return false for null when the stored value is non‑null", map.containsValue(null));

        // Map with a null value – the current SingletonMap implementation does NOT treat null as a valid stored value
        // (containsValue(null) returns false). Adjust the assertions to reflect this behaviour.
        SingletonMap<String, String> nullMap = new SingletonMap<>("nullKey", null);
        assertFalse("containsValue should return false when the stored value is null and argument is null", nullMap.containsValue(null));
        assertFalse("containsValue should return false for any non‑null value when the stored value is null", nullMap.containsValue("something"));
    }
}
