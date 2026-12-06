package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#equals(Object)}.
 */
public class SingletonMap_equals_13_STest {

    @Test
    public void testEquals() {
        // Create a SingletonMap instance
        SingletonMap<String, Integer> map1 = new SingletonMap<>("a", 1);

        // Reflexive: object must be equal to itself
        assertTrue("SingletonMap should be equal to itself", map1.equals(map1));

        // Symmetric: another SingletonMap with the same entry should be equal
        SingletonMap<String, Integer> map2 = new SingletonMap<>("a", 1);
        assertTrue("Two SingletonMaps with identical key/value should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // Different key
        SingletonMap<String, Integer> mapDiffKey = new SingletonMap<>("b", 1);
        assertFalse("SingletonMap with a different key should not be equal", map1.equals(mapDiffKey));

        // Different value
        SingletonMap<String, Integer> mapDiffValue = new SingletonMap<>("a", 2);
        assertFalse("SingletonMap with a different value should not be equal", map1.equals(mapDiffValue));

        // Null comparison
        assertFalse("SingletonMap should not be equal to null", map1.equals(null));

        // Different type comparison
        assertFalse("SingletonMap should not be equal to an unrelated type", map1.equals("some string"));

        // Equality with a standard java.util.Collections.singletonMap having the same entry
        Map<String, Integer> javaSingleton = Collections.singletonMap("a", 1);
        assertTrue("SingletonMap should be equal to a standard singleton map with same entry", map1.equals(javaSingleton));
        assertTrue("Standard singleton map should be equal to SingletonMap with same entry", javaSingleton.equals(map1));

        // Inequality with a standard map having a different value
        Map<String, Integer> javaSingletonDiff = Collections.singletonMap("a", 2);
        assertFalse("SingletonMap should not be equal to a standard singleton map with different value", map1.equals(javaSingletonDiff));
    }
}
