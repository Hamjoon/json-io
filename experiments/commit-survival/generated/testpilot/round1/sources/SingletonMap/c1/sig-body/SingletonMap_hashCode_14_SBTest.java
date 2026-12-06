package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // Scenario 1: both key and value are non‑null
        SingletonMap<String, String> map1 = new SingletonMap<>("key", "value");
        int expected1 = "key".hashCode() ^ "value".hashCode();
        assertEquals("Hash code should be XOR of key and value hash codes", expected1, map1.hashCode());

        // Scenario 2: key is non‑null, value is null
        SingletonMap<String, String> map2 = new SingletonMap<>("key", null);
        int expected2 = "key".hashCode(); // value contributes 0
        assertEquals("Hash code should be key hash code when value is null", expected2, map2.hashCode());

        // Scenario 3: map is in uninitialized state (default constructor)
        SingletonMap<Object, Object> map3 = new SingletonMap<>();
        assertEquals("Hash code should be 0 when key is UNINITIALIZED", 0, map3.hashCode());
    }
}
