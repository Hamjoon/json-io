package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_STest {

    @Test
    public void testContainsKeyWithNonNullKey() {
        // Map with a non‑null key
        SingletonMap map = new SingletonMap("alpha", 1);
        assertTrue("containsKey should return true for the stored key", map.containsKey("alpha"));
        assertFalse("containsKey should return false for a different key", map.containsKey("beta"));
    }

    @Test
    public void testContainsKeyWhenQueryingNull() {
        // SingletonMap does not support null keys; querying null should always return false
        SingletonMap map = new SingletonMap("someKey", 42);
        assertFalse("containsKey should return false when querying null, even if the map holds a non‑null key",
                map.containsKey(null));
    }
}
