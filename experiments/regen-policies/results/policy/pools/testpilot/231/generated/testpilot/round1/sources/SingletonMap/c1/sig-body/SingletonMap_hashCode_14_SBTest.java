package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // Scenario 1: key is UNINITIALIZED (default constructor) -> hashCode should be 0
        SingletonMap emptyMap = new SingletonMap();
        assertEquals("Hash code should be 0 when key is UNINITIALIZED", 0, emptyMap.hashCode());

        // Scenario 2: key is non‑null, value is null -> hashCode should be key.hashCode()
        String keyOnly = "onlyKey";
        SingletonMap mapKeyOnly = new SingletonMap(keyOnly, null);
        assertEquals("Hash code should equal key.hashCode() when value is null",
                keyOnly.hashCode(), mapKeyOnly.hashCode());

        // Scenario 3: both key and value are non‑null -> hashCode should be key.hashCode() ^ value.hashCode()
        String key = "myKey";
        String value = "myValue";
        SingletonMap fullMap = new SingletonMap(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals("Hash code should be key.hashCode() ^ value.hashCode() when both are non‑null",
                expected, fullMap.hashCode());
    }
}
