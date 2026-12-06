package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class SingletonMap_keySet_10_SBTest {

    @Test
    public void testKeySet() throws Exception {
        // Create an instance using the no‑arg constructor (it exists in the library)
        SingletonMap<String, Integer> map = new SingletonMap<>();

        // Access the private static UNINITIALIZED sentinel
        Field uninitField = SingletonMap.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object UNINITIALIZED = uninitField.get(null);

        // Access the private 'key' field
        Field keyField = SingletonMap.class.getDeclaredField("key");
        keyField.setAccessible(true);

        // ---- Scenario 1: map is empty (key == UNINITIALIZED) ----
        keyField.set(map, UNINITIALIZED);
        Set<String> emptySet = map.keySet();
        assertTrue("keySet() should be empty when the map is uninitialized", emptySet.isEmpty());

        // ---- Scenario 2: map contains a single entry ----
        String realKey = "myKey";
        keyField.set(map, realKey);
        Set<String> singletonSet = map.keySet();
        assertEquals("keySet() should contain exactly one element", 1, singletonSet.size());
        assertTrue("keySet() should contain the real key", singletonSet.contains(realKey));
    }
}
