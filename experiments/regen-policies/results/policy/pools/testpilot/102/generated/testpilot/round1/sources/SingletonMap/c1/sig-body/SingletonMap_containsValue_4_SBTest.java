package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // Create a SingletonMap with a known key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 100);

        // The map should report that it contains the exact value
        assertTrue("Map should contain the value 100", map.containsValue(100));

        // It should not contain a different value
        assertFalse("Map should not contain the value 200", map.containsValue(200));

        // It should not contain a value of a different type even if the string looks similar
        assertFalse("Map should not contain a String value \"100\"", map.containsValue("100"));

        // Null should not be reported as contained (the stored value is not null)
        assertFalse("Map should not contain null", map.containsValue(null));
    }
}
