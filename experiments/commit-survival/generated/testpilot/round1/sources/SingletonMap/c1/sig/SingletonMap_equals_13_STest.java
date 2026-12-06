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
        // Two SingletonMaps with identical key/value should be equal
        SingletonMap<String, Integer> map1 = new SingletonMap<>("a", 1);
        SingletonMap<String, Integer> map2 = new SingletonMap<>("a", 1);
        assertTrue("Identical SingletonMaps should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // Different value -> not equal
        SingletonMap<String, Integer> mapDiffValue = new SingletonMap<>("a", 2);
        assertFalse("SingletonMaps with different values should not be equal", map1.equals(mapDiffValue));

        // Different key -> not equal
        SingletonMap<String, Integer> mapDiffKey = new SingletonMap<>("b", 1);
        assertFalse("SingletonMaps with different keys should not be equal", map1.equals(mapDiffKey));

        // Equality with a regular Map containing the same entry
        Map<String, Integer> javaMap = new HashMap<>();
        javaMap.put("a", 1);
        assertTrue("SingletonMap should be equal to a regular Map with the same entry", map1.equals(javaMap));

        // Comparison with null should be false
        assertFalse("SingletonMap should not be equal to null", map1.equals(null));

        // Comparison with an unrelated type should be false
        assertFalse("SingletonMap should not be equal to an object of a different type", map1.equals("some string"));
    }
}
