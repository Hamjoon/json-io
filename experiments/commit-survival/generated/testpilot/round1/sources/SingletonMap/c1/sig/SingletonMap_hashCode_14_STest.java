package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#hashCode()}.
 */
public class SingletonMap_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Arrange: create a SingletonMap with a known key/value pair
        String key = "testKey";
        String value = "testValue";
        SingletonMap<String, String> singletonMap = new SingletonMap<>(key, value);

        // Act: compute the hash code from the SingletonMap and from a standard singleton map
        int singletonMapHash = singletonMap.hashCode();
        Map<String, String> javaSingleton = Collections.singletonMap(key, value);
        int javaSingletonHash = javaSingleton.hashCode();

        // Assert: the hash codes must be equal (Map contract)
        assertEquals("SingletonMap hashCode should match java.util.Collections.singletonMap hashCode",
                     javaSingletonHash, singletonMapHash);

        // Additional sanity checks:
        // 1. Repeated calls return the same value (hashCode is stable)
        assertEquals("hashCode should be stable across multiple invocations",
                     singletonMapHash, singletonMap.hashCode());

        // 2. A different key/value pair yields a different hash code (very likely)
        SingletonMap<String, String> differentMap = new SingletonMap<>("otherKey", "otherValue");
        assertNotEquals("Different SingletonMap should have a different hashCode",
                        singletonMapHash, differentMap.hashCode());
    }
}
