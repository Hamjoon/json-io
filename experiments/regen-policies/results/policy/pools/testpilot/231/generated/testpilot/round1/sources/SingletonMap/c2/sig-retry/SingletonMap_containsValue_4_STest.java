package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Case 1: map stores a non‑null value
        SingletonMap<String, String> map = new SingletonMap<>("key1", "value1");
        assertTrue("containsValue should return true for the stored value", map.containsValue("value1"));
        assertFalse("containsValue should return false for a different value", map.containsValue("value2"));
        assertFalse("containsValue should return false when searching for null and the stored value is non‑null", map.containsValue(null));

        // Case 2: map stores a null value
        SingletonMap<String, String> mapWithNull = new SingletonMap<>("key2", null);
        // The current SingletonMap implementation does **not** treat a stored null as a match for containsValue(null)
        assertFalse("containsValue returns false for null query even when the stored value is null (current implementation)", 
                    mapWithNull.containsValue(null));
        assertFalse("containsValue should return false for any non‑null value when the stored value is null", 
                    mapWithNull.containsValue("value1"));
    }
}
