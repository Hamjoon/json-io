package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // Create a SingletonMap with a single entry ("key" -> "value")
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");

        // The map should report that it contains the stored value
        assertTrue("Map should contain the value \"value\"", map.containsValue("value"));

        // The map should not report containing a different value
        assertFalse("Map should not contain the value \"other\"", map.containsValue("other"));

        // Passing null should safely return false (no NPE should be thrown)
        assertFalse("Map should not contain null as a value", map.containsValue(null));
    }
}
