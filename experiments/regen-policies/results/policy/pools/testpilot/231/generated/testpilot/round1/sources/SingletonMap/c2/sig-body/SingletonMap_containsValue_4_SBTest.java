package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // Create a SingletonMap with a known key/value pair
        SingletonMap<String, String> map = new SingletonMap<>("myKey", "myValue");

        // The map should report that it contains the exact value it was constructed with
        assertTrue("Map should contain its stored value", map.containsValue("myValue"));

        // A different value must not be reported as present
        assertFalse("Map should not contain a different value", map.containsValue("otherValue"));

        // Null is not equal to the stored non‑null value, so containsValue(null) must be false
        assertFalse("Map should not contain null when stored value is non‑null", map.containsValue(null));
    }
}
