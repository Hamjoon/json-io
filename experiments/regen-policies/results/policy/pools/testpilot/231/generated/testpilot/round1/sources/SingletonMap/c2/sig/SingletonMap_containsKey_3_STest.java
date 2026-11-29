package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Map with a non‑null key
        SingletonMap map = new SingletonMap("alpha", 1);
        assertTrue("containsKey should return true for the stored key", map.containsKey("alpha"));
        assertFalse("containsKey should return false for a different key", map.containsKey("beta"));

        // Map with a null key (if the implementation permits null keys)
        SingletonMap nullKeyMap = new SingletonMap(null, 2);
        assertTrue("containsKey should return true when the stored key is null and null is queried",
                nullKeyMap.containsKey(null));
        assertFalse("containsKey should return false for any non‑null key when stored key is null",
                nullKeyMap.containsKey("gamma"));
    }
}
