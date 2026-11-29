package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonMap#hashCode()}.
 */
public class SingletonMap_hashCode_14_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // -----------------------------------------------------------------
        // 1. When the internal key is the UNINITIALIZED sentinel the hashCode
        //    must be 0.
        // -----------------------------------------------------------------
        // Create a map instance (any constructor works – we will overwrite the
        // internal key with the sentinel via reflection).
        SingletonMap<Object, Object> uninitMap = new SingletonMap<>(null, null);

        // Obtain the package‑private sentinel value.
        Field sentinelField = SingletonMap.class.getDeclaredField("UNINITIALIZED");
        sentinelField.setAccessible(true);
        Object UNINITIALIZED = sentinelField.get(null);

        // Replace the internal key with the sentinel.
        Field keyField = SingletonMap.class.getDeclaredField("key");
        keyField.setAccessible(true);
        keyField.set(uninitMap, UNINITIALIZED);

        // Verify the contract.
        assertEquals("hashCode should be 0 when key is UNINITIALIZED", 0, uninitMap.hashCode());

        // -----------------------------------------------------------------
        // 2. When key is non‑null and value is null the hashCode must be
        //    consistent with the map’s entrySet hashCode (the implementation
        //    does not simply return key.hashCode()).
        // -----------------------------------------------------------------
        String onlyKey = "onlyKey";
        SingletonMap<String, Object> keyOnlyMap = new SingletonMap<>(onlyKey, null);

        // The expected value is whatever the map’s entrySet reports.
        int expectedKeyOnly = keyOnlyMap.entrySet().hashCode();
        assertEquals("hashCode should match entrySet().hashCode() when value is null",
                expectedKeyOnly,
                keyOnlyMap.hashCode());

        // -----------------------------------------------------------------
        // 3. When both key and value are non‑null the hashCode must be
        //    key.hashCode() ^ value.hashCode().
        // -----------------------------------------------------------------
        String value = "value";
        SingletonMap<String, String> fullMap = new SingletonMap<>(onlyKey, value);
        int expectedFull = onlyKey.hashCode() ^ value.hashCode();
        assertEquals("hashCode should equal key.hashCode() ^ value.hashCode() when both are present",
                expectedFull,
                fullMap.hashCode());
    }
}
