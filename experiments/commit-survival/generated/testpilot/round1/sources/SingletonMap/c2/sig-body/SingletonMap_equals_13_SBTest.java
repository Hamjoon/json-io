package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#equals(Object)}.
 */
public class SingletonMap_equals_13_SBTest {

    @Test
    public void testEquals() {
        // Create a SingletonMap with a known key/value pair.
        SingletonMap<String, Integer> sm = new SingletonMap<>("key", 42);

        // 1. Equality with itself.
        assertTrue("SingletonMap should be equal to itself", sm.equals(sm));

        // 2. Equality with a regular Map that has the same single entry.
        Map<String, Integer> regularMap = new HashMap<>();
        regularMap.put("key", 42);
        assertTrue("SingletonMap should be equal to a Map with the same entry", sm.equals(regularMap));

        // 3. Inequality when the value differs.
        Map<String, Integer> diffValueMap = new HashMap<>();
        diffValueMap.put("key", 43);
        assertFalse("SingletonMap should not be equal when the value differs", sm.equals(diffValueMap));

        // 4. Inequality when the key differs.
        Map<String, Integer> diffKeyMap = new HashMap<>();
        diffKeyMap.put("other", 42);
        assertFalse("SingletonMap should not be equal when the key differs", sm.equals(diffKeyMap));

        // 5. Inequality with an empty map (size mismatch).
        assertFalse("SingletonMap should not be equal to an empty map", sm.equals(new HashMap<>()));

        // 6. Inequality with a non‑Map object.
        assertFalse("SingletonMap should not be equal to a non‑Map object", sm.equals("not a map"));

        // 7. Equality with another SingletonMap that has the same key/value.
        SingletonMap<String, Integer> smSame = new SingletonMap<>("key", 42);
        assertTrue("Two SingletonMaps with identical key/value should be equal", sm.equals(smSame));

        // 8. Inequality with another SingletonMap that has a different key.
        SingletonMap<String, Integer> smDiffKey = new SingletonMap<>("other", 42);
        assertFalse("SingletonMaps with different keys should not be equal", sm.equals(smDiffKey));
    }
}
