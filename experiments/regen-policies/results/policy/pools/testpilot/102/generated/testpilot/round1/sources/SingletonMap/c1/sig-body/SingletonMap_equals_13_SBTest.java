package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SingletonMap_equals_13_SBTest {

    @Test
    public void testEquals() {
        // 1. Reflexive equality
        SingletonMap<String, Integer> self = new SingletonMap<>("key", 42);
        assertTrue("SingletonMap should be equal to itself", self.equals(self));

        // 2. Equality with another Map containing the same single entry
        Map<String, Integer> sameEntry = new HashMap<>();
        sameEntry.put("key", 42);
        assertTrue("SingletonMap should be equal to a Map with the same entry", self.equals(sameEntry));

        // 3. Inequality when the other Map has a different size
        Map<String, Integer> largerMap = new HashMap<>(sameEntry);
        largerMap.put("extra", 99);
        assertFalse("SingletonMap should not be equal to a larger Map", self.equals(largerMap));

        // 4. Inequality when the other Map has the same size but a different key/value
        Map<String, Integer> differentEntry = new HashMap<>();
        differentEntry.put("key", 99); // same key, different value
        assertFalse("SingletonMap should not be equal when values differ", self.equals(differentEntry));

        Map<String, Integer> differentKey = new HashMap<>();
        differentKey.put("otherKey", 42); // different key, same value
        assertFalse("SingletonMap should not be equal when keys differ", self.equals(differentKey));

        // 5. Inequality with a non‑Map object
        assertFalse("SingletonMap should not be equal to a non‑Map object", self.equals("not a map"));

        // 6. Equality when the SingletonMap is uninitialized (key == UNINITIALIZED)
        // Assuming a no‑arg constructor creates an uninitialized map.
        SingletonMap<Object, Object> uninitialized = new SingletonMap<>();
        Map<Object, Object> emptyMap = new HashMap<>();
        assertTrue("Uninitialized SingletonMap should be equal to an empty Map", uninitialized.equals(emptyMap));

        // Adding an entry to the other map makes sizes differ → should be false
        emptyMap.put("something", "value");
        assertFalse("Uninitialized SingletonMap should not be equal to a non‑empty Map", uninitialized.equals(emptyMap));
    }
}
