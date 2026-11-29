package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_hashCode_14_SBTest {

    @Test
    public void testHashCodeConsistency() {
        // Scenario 1: both key and value are non‑null
        SingletonMap<String, String> map1 = new SingletonMap<>("key", "value");
        SingletonMap<String, String> map1Copy = new SingletonMap<>("key", "value");
        assertEquals("Hash code should be consistent for identical maps (both key and value non‑null)",
                map1Copy.hashCode(), map1.hashCode());

        // Scenario 2: key is non‑null, value is null
        SingletonMap<String, String> map2 = new SingletonMap<>("key", null);
        SingletonMap<String, String> map2Copy = new SingletonMap<>("key", null);
        assertEquals("Hash code should be consistent for identical maps (null value)",
                map2Copy.hashCode(), map2.hashCode());

        // Scenario 3: map is in uninitialized state (default constructor)
        SingletonMap<Object, Object> map3 = new SingletonMap<>();
        assertEquals("Hash code should be 0 when the map is uninitialized", 0, map3.hashCode());
    }
}
