package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // 1. When the map is uninitialized (key == UNINITIALIZED) the hashCode must be 0.
        SingletonMap<Object, Object> uninitialized = new SingletonMap<>();
        assertEquals("Uninitialized map should have hashCode 0", 0, uninitialized.hashCode());

        // 2. When the key is non‑null and the value is null the hashCode must be key.hashCode().
        String keyOnly = "onlyKey";
        SingletonMap<String, Object> keyOnlyMap = new SingletonMap<>(keyOnly, null);
        assertEquals("Map with only key should hash to key.hashCode()", keyOnly.hashCode(), keyOnlyMap.hashCode());

        // 3. When both key and value are non‑null the hashCode must be key.hashCode() ^ value.hashCode().
        String key = "myKey";
        String value = "myValue";
        SingletonMap<String, String> fullMap = new SingletonMap<>(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals("Map with key and value should hash to key.hashCode() ^ value.hashCode()", expected, fullMap.hashCode());
    }
}
