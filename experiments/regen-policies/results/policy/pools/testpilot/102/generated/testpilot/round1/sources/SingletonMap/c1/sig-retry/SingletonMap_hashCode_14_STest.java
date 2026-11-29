package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link SingletonMap#hashCode()}.
 */
public class SingletonMap_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Two maps with identical key/value should have identical hash codes
        SingletonMap<String, Integer> mapA = new SingletonMap<>("alpha", 100);
        SingletonMap<String, Integer> mapB = new SingletonMap<>("alpha", 100);
        assertEquals("Hash codes must be equal for equal maps", mapA.hashCode(), mapB.hashCode());

        // Consistency: repeated calls return the same value
        int firstHash = mapA.hashCode();
        assertEquals("Hash code must be consistent across invocations", firstHash, mapA.hashCode());

        // Maps that differ in key should have different hash codes (high probability)
        SingletonMap<String, Integer> mapDiffKey = new SingletonMap<>("beta", 100);
        assertNotEquals("Hash codes should differ when keys differ", mapA.hashCode(), mapDiffKey.hashCode());

        // Maps that differ in value should have different hash codes (high probability)
        SingletonMap<String, Integer> mapDiffValue = new SingletonMap<>("alpha", 200);
        assertNotEquals("Hash codes should differ when values differ", mapA.hashCode(), mapDiffValue.hashCode());

        // Verify the actual hash‑code calculation used by SingletonMap
        int expectedHash = "alpha".hashCode() ^ Integer.valueOf(100).hashCode();
        assertThat("Hash code matches SingletonMap implementation (key.hashCode() ^ value.hashCode())",
                mapA.hashCode(),
                equalTo(expectedHash));
    }
}
