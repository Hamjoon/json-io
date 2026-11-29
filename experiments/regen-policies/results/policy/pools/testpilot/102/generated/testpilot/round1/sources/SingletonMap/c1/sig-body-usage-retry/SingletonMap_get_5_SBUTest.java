package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SBUTest {

    @Test
    public void testGet() {
        // Normal key/value pair
        String key = "myKey";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // The value is returned when the exact key is supplied
        assertEquals("Value should be returned for the stored key", value, map.get(key));

        // A different key yields null
        assertNull("Different key should return null", map.get("otherKey"));

        // Null key handling – construct a map whose key is null
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, value);

        // The map does not support null keys; get(null) should return null
        assertNull("Value should be null for a null key (null keys are not supported)", nullKeyMap.get(null));

        // Any non‑null key on a null‑key map also returns null
        assertNull("Non‑null key on a null‑key map should return null", nullKeyMap.get("anyKey"));
    }
}
