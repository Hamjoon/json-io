package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // Case 1: both key and value are non‑null
        String key = "myKey";
        String value = "myValue";
        SingletonMap map1 = new SingletonMap(key, value);
        int expected1 = key.hashCode() ^ value.hashCode();
        assertEquals("Hash code with non‑null key and value should be XOR of their hash codes",
                     expected1, map1.hashCode());

        // Case 2: value is null (key is non‑null)
        SingletonMap map2 = new SingletonMap(key, null);
        int expected2 = key.hashCode(); // XOR with 0 yields the key's hash code
        assertEquals("Hash code with null value should equal the key's hash code",
                     expected2, map2.hashCode());

        // Case 3: key is the UNINITIALIZED sentinel (value may be non‑null)
        SingletonMap map3 = new SingletonMap(SingletonMap.UNINITIALIZED, value);
        assertEquals("Hash code with UNINITIALIZED key should be 0", 0, map3.hashCode());
    }
}
