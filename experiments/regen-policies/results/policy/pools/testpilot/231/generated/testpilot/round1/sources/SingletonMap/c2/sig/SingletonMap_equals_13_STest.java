package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class SingletonMap_equals_13_STest {

    @Test
    public void testEquals() {
        // Same key and value – different SingletonMap instances
        SingletonMap<String, Integer> map1 = new SingletonMap<>("key", 42);
        SingletonMap<String, Integer> map2 = new SingletonMap<>("key", 42);
        assertTrue("Two SingletonMaps with identical entry should be equal", map1.equals(map2));
        assertTrue("Symmetry: map2 should equal map1", map2.equals(map1));

        // Same instance
        assertTrue("A SingletonMap must be equal to itself", map1.equals(map1));

        // Different value
        SingletonMap<String, Integer> mapDiffValue = new SingletonMap<>("key", 99);
        assertFalse("SingletonMaps with same key but different value must not be equal", map1.equals(mapDiffValue));

        // Different key
        SingletonMap<String, Integer> mapDiffKey = new SingletonMap<>("otherKey", 42);
        assertFalse("SingletonMaps with different key must not be equal", map1.equals(mapDiffKey));

        // Comparison with a regular Map having the same single entry
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("key", 42);
        assertTrue("SingletonMap should be equal to a regular Map with the same entry", map1.equals(hashMap));
        assertTrue("Regular Map should be equal to a SingletonMap with the same entry", hashMap.equals(map1));

        // Comparison with null
        assertFalse("SingletonMap must not be equal to null", map1.equals(null));

        // Comparison with an unrelated type
        assertFalse("SingletonMap must not be equal to an object of a different class", map1.equals("some string"));
    }
}
