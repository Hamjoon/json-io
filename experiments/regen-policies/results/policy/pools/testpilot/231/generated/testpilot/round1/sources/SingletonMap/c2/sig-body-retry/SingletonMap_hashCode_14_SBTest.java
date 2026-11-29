package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_hashCode_14_SBTest {

    @Test
    public void testUninitializedHashCode() {
        // When the map is uninitialized (key == UNINITIALIZED) the hashCode must be 0.
        SingletonMap<Object, Object> uninitialized = new SingletonMap<>();
        assertEquals("Uninitialized map should have hashCode 0", 0, uninitialized.hashCode());
    }

    @Test
    public void testKeyOnlyHashCodeConsistency() {
        // Two maps that contain the same key and a null value must have identical hashCodes.
        String key = "onlyKey";

        SingletonMap<String, Object> mapA = new SingletonMap<>(key, null);
        SingletonMap<String, Object> mapB = new SingletonMap<>(key, null);

        assertEquals("Maps with identical key and null value should have the same hashCode",
                mapA.hashCode(), mapB.hashCode());

        // A map with a different key must produce a different hashCode (not required by the contract,
        // but it is the behaviour of the current implementation and helps catch regressions).
        SingletonMap<String, Object> mapDifferentKey = new SingletonMap<>("differentKey", null);
        assertNotEquals("Maps with different keys should not have the same hashCode",
                mapA.hashCode(), mapDifferentKey.hashCode());
    }

    @Test
    public void testFullMapHashCodeConsistency() {
        // Two maps that contain the same key and the same non‑null value must have identical hashCodes.
        String key = "myKey";
        String value = "myValue";

        SingletonMap<String, String> mapA = new SingletonMap<>(key, value);
        SingletonMap<String, String> mapB = new SingletonMap<>(key, value);

        assertEquals("Maps with identical key and value should have the same hashCode",
                mapA.hashCode(), mapB.hashCode());

        // Changing the value must change the hashCode.
        SingletonMap<String, String> mapDifferentValue = new SingletonMap<>(key, "otherValue");
        assertNotEquals("Maps with different values should not have the same hashCode",
                mapA.hashCode(), mapDifferentValue.hashCode());
    }
}
