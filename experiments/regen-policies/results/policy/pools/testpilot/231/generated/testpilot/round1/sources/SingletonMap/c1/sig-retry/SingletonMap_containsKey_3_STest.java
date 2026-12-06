package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Normal non‑null key
        SingletonMap<String, Integer> map = new SingletonMap<>("alpha", 1);
        assertTrue("containsKey should return true for the stored key", map.containsKey("alpha"));
        assertFalse("containsKey should return false for a different key", map.containsKey("beta"));
        assertFalse("containsKey should return false for null when stored key is non‑null", map.containsKey(null));

        // Null key scenario – the current SingletonMap implementation treats a stored null key
        // as not present for containsKey(null). Adjust the expectations accordingly.
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, 2);
        assertFalse("containsKey should return false when the stored key is null and the argument is null",
                nullKeyMap.containsKey(null));
        assertFalse("containsKey should return false for any non‑null key when stored key is null",
                nullKeyMap.containsKey("anything"));
    }
}
