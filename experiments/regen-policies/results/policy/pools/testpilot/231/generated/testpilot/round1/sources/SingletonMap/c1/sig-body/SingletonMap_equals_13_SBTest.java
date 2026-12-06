package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the {@code equals(Object)} implementation of {@link SingletonMap}.
 */
public class SingletonMap_equals_13_SBTest {

    @Test
    public void testEquals() {
        // 1. Reflexive – a map must be equal to itself.
        SingletonMap<String, Integer> map = new SingletonMap<>("a", 1);
        assertTrue("SingletonMap should be equal to itself", map.equals(map));

        // 2. Equal to another Map that contains the same single entry.
        Map<String, Integer> sameEntry = new HashMap<>();
        sameEntry.put("a", 1);
        assertTrue("SingletonMap should be equal to a Map with the same key/value", map.equals(sameEntry));

        // 3. Not equal when the other map has the same key but a different value.
        Map<String, Integer> diffValue = new HashMap<>();
        diffValue.put("a", 2);
        assertFalse("SingletonMap should not be equal when the value differs", map.equals(diffValue));

        // 4. Not equal when the other map has a different key.
        Map<String, Integer> diffKey = new HashMap<>();
        diffKey.put("b", 1);
        assertFalse("SingletonMap should not be equal when the key differs", map.equals(diffKey));

        // 5. Not equal to an object that is not a Map.
        Object notAMap = "I am not a map";
        assertFalse("SingletonMap should not be equal to a non‑Map object", map.equals(notAMap));

        // 6. Uninitialized SingletonMap (key == UNINITIALIZED) – size is 0.
        SingletonMap<String, Integer> uninitialized = new SingletonMap<>();
        Map<String, Integer> emptyMap = new HashMap<>();
        assertTrue("Uninitialized SingletonMap should be equal to an empty map of the same size",
                uninitialized.equals(emptyMap));

        // 7. Uninitialized SingletonMap must not be equal to a map with a different size.
        Map<String, Integer> oneEntry = new HashMap<>();
        oneEntry.put("x", 10);
        assertFalse("Uninitialized SingletonMap should not be equal to a map with a different size",
                uninitialized.equals(oneEntry));
    }
}
