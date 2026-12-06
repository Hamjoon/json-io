package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Normal non‑null value
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");
        assertTrue("Map should contain the exact value", map.containsValue("value"));
        assertFalse("Map should not contain a different value", map.containsValue("other"));
        assertFalse("Map should not contain null when stored value is non‑null", map.containsValue(null));

        // Null value handling – SingletonMap does not support null values,
        // therefore containsValue(null) must return false even if the stored value is null.
        SingletonMap<String, String> nullValueMap = new SingletonMap<>("key", null);
        assertFalse("Map should report false for a stored null value", nullValueMap.containsValue(null));
        assertFalse("Map should report false for any non‑null value when stored value is null",
                nullValueMap.containsValue("value"));

        // Equality semantics (different but equal objects)
        String equivalent = new String("value"); // distinct instance but equal
        assertTrue("Map should use equals() for comparison", map.containsValue(equivalent));
    }
}
