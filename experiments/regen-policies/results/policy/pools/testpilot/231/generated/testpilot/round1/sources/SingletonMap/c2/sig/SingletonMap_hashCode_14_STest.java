package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link SingletonMap#hashCode()}.
 */
public class SingletonMap_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Create a SingletonMap with a known key/value pair.
        SingletonMap<String, Integer> map = new SingletonMap<>("alpha", 123);

        // The contract of Map.hashCode() is defined as the sum of the hash codes of its entries.
        // A standard singleton map from the JDK can be used as the reference implementation.
        int expectedHash = Collections.singletonMap("alpha", 123).hashCode();

        // Verify that the SingletonMap returns the same hash code.
        assertEquals("Hash code should match the reference singleton map", expectedHash, map.hashCode());

        // Verify that two SingletonMap instances with identical contents have identical hash codes.
        SingletonMap<String, Integer> mapCopy = new SingletonMap<>("alpha", 123);
        assertEquals("Two maps with the same entry must have the same hash code", map.hashCode(), mapCopy.hashCode());

        // Verify that a different entry yields a different hash code (high probability, not guaranteed by contract).
        SingletonMap<String, Integer> differentMap = new SingletonMap<>("beta", 456);
        assertNotEquals("Different entries should produce different hash codes", map.hashCode(), differentMap.hashCode());
    }
}
