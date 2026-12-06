package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class SingletonMap_keySet_10_SBTest {

    @Test
    public void testKeySet() throws Exception {
        // Create a SingletonMap with a concrete key/value pair.
        SingletonMap<String, Integer> map = new SingletonMap<>("myKey", 123);

        // Verify that keySet() returns a singleton set containing the key.
        Set<String> keySet = map.keySet();
        assertEquals("keySet should contain exactly one element", 1, keySet.size());
        assertTrue("keySet should contain the inserted key", keySet.contains("myKey"));

        // Use reflection to reset the internal key to the UNINITIALIZED sentinel,
        // which simulates an empty SingletonMap.
        Field keyField = SingletonMap.class.getDeclaredField("key");
        keyField.setAccessible(true);
        Field uninitField = SingletonMap.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object uninitialized = uninitField.get(null);
        keyField.set(map, uninitialized);

        // After resetting, keySet() must be empty.
        Set<String> emptyKeySet = map.keySet();
        assertTrue("keySet should be empty after resetting to UNINITIALIZED", emptyKeySet.isEmpty());
    }
}
