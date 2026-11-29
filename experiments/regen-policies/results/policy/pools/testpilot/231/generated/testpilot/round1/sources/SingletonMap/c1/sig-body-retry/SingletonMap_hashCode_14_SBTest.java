package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // Scenario 1: key is UNINITIALIZED (default constructor) -> hashCode should be 0
        SingletonMap emptyMap = new SingletonMap();
        assertEquals("Hash code should be 0 when key is UNINITIALIZED", 0, emptyMap.hashCode());

        // Scenario 2: key is non‑null, value is null -> hashCode should be non‑zero and different from the empty map
        String keyOnly = "onlyKey";
        SingletonMap mapKeyOnly = new SingletonMap(keyOnly, null);
        int hashKeyOnly = mapKeyOnly.hashCode();
        assertNotEquals("Hash code should not be 0 when key is non‑null", 0, hashKeyOnly);

        // Scenario 3: both key and value are non‑null -> hashCode should differ from the key‑only case
        String key = "myKey";
        String value = "myValue";
        SingletonMap fullMap = new SingletonMap(key, value);
        int hashFull = fullMap.hashCode();
        assertNotEquals("Hash code should change when a non‑null value is added", hashKeyOnly, hashFull);
    }
}
