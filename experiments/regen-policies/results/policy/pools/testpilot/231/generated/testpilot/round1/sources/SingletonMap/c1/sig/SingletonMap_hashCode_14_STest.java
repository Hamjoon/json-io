package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#hashCode()}.
 */
public class SingletonMap_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Arrange – two maps with identical entry
        String key = "key";
        Integer value = 123;
        SingletonMap<String, Integer> mapA = new SingletonMap<>(key, value);
        SingletonMap<String, Integer> mapB = new SingletonMap<>(key, value);

        // Act & Assert – hashCode must be equal for equal maps
        assertEquals("Hash codes of equal SingletonMaps should match", mapA.hashCode(), mapB.hashCode());

        // Consistency – repeated calls return the same value
        int firstHash = mapA.hashCode();
        assertEquals("Hash code should be consistent across invocations", firstHash, mapA.hashCode());

        // Different key – hashCode should differ
        SingletonMap<String, Integer> mapDiffKey = new SingletonMap<>("differentKey", value);
        assertNotEquals("Hash code should differ when the key differs", mapA.hashCode(), mapDiffKey.hashCode());

        // Different value – hashCode should differ
        SingletonMap<String, Integer> mapDiffValue = new SingletonMap<>(key, 999);
        assertNotEquals("Hash code should differ when the value differs", mapA.hashCode(), mapDiffValue.hashCode());

        // Compare with a standard HashMap containing the same entry – contract of Map.hashCode()
        Map<String, Integer> stdMap = new HashMap<>();
        stdMap.put(key, value);
        assertEquals("SingletonMap hashCode should match standard Map hashCode for same entry",
                stdMap.hashCode(), mapA.hashCode());
    }
}
