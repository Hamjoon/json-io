package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#equals(Object)}.
 */
public class SingletonMap_equals_13_STest {

    @Test
    public void testEquals() {
        // equal SingletonMap instances (same key and value)
        SingletonMap<String, Integer> mapA1 = new SingletonMap<>("key", 42);
        SingletonMap<String, Integer> mapA2 = new SingletonMap<>("key", 42);
        // different key/value
        SingletonMap<String, Integer> mapB = new SingletonMap<>("other", 99);
        // a regular map with the same entry as mapA1
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("key", 42);
        // a regular map with a different entry
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("key", 99);

        // Reflexive
        assertTrue("SingletonMap should be equal to itself", mapA1.equals(mapA1));

        // Symmetric equality with another SingletonMap having the same entry
        assertTrue("Two SingletonMaps with identical key/value should be equal", mapA1.equals(mapA2));
        assertTrue("Symmetry: second map should also consider first equal", mapA2.equals(mapA1));

        // Equality with a standard Map that contains the same single entry
        assertTrue("SingletonMap should be equal to a regular Map with the same entry", mapA1.equals(hashMap));
        assertTrue("Regular Map should be equal to SingletonMap with the same entry", hashMap.equals(mapA1));

        // Inequality with a SingletonMap that has a different entry
        assertFalse("SingletonMap with different key/value should not be equal", mapA1.equals(mapB));

        // Inequality with a regular Map that has a different entry
        assertFalse("SingletonMap should not be equal to a Map with a different entry", mapA1.equals(differentMap));

        // Inequality with null
        assertFalse("SingletonMap should not be equal to null", mapA1.equals(null));

        // Inequality with an object of unrelated type
        assertFalse("SingletonMap should not be equal to an object of a different class", mapA1.equals("some string"));
    }
}
