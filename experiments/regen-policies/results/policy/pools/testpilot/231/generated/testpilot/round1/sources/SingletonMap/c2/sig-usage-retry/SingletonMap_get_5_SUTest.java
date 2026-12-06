package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SUTest {

    @Test
    public void testGet() {
        // Normal key/value
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 100);
        assertEquals("Value should be returned for matching key", Integer.valueOf(100), map.get("key"));
        assertNull("Non‑matching key should return null", map.get("other"));

        // Equality, not identity
        String sameKey = new String("key");
        assertEquals("Equal but distinct key instance should return the value", Integer.valueOf(100), map.get(sameKey));

        // Null key handling – SingletonMap does not support null keys for lookup,
        // so a null lookup should return null even if the stored key is null.
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, 42);
        assertNull("Lookup with null key should return null when stored key is null", nullKeyMap.get(null));
        assertNull("Lookup with non‑null key should return null when stored key is null", nullKeyMap.get("anything"));
    }
}
