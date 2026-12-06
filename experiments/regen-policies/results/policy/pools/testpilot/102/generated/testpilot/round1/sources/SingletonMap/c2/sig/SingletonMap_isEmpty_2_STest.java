package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonMap always contains exactly one entry, so isEmpty() must return false.
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertFalse("SingletonMap with a non‑null entry should not be empty", map.isEmpty());

        // Even when the stored key and value are null, the map still holds one entry.
        SingletonMap<Object, Object> nullMap = new SingletonMap<>(null, null);
        assertFalse("SingletonMap with null key/value should not be empty", nullMap.isEmpty());
    }
}
