package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonMap#equals(Object)}.
 */
public class SingletonMap_equals_13_SBTest {

    @Test
    public void testEquals() throws Exception {
        // 1. Reflexive equality – the same instance should be equal to itself.
        SingletonMap<String, String> mapSelf = new SingletonMap<>("key", "value");
        assertTrue("SingletonMap should be equal to itself", mapSelf.equals(mapSelf));

        // 2. Equality with a regular Map that contains the same single entry.
        Map<String, String> regularSame = new HashMap<>();
        regularSame.put("key", "value");
        assertTrue("SingletonMap should be equal to a Map with the same entry",
                mapSelf.equals(regularSame));

        // 3. Inequality when the other Map has the same size but a different value.
        Map<String, String> regularDiffValue = new HashMap<>();
        regularDiffValue.put("key", "different");
        assertFalse("SingletonMap should not be equal when values differ",
                mapSelf.equals(regularDiffValue));

        // 4. Inequality when the other Map has a different key.
        Map<String, String> regularDiffKey = new HashMap<>();
        regularDiffKey.put("otherKey", "value");
        assertFalse("SingletonMap should not be equal when keys differ",
                mapSelf.equals(regularDiffKey));

        // 5. Inequality when the other Map has a different size.
        Map<String, String> regularLarger = new HashMap<>();
        regularLarger.put("key", "value");
        regularLarger.put("extra", "extra");
        assertFalse("SingletonMap should not be equal to a larger Map",
                mapSelf.equals(regularLarger));

        // 6. Inequality when the argument is not a Map.
        assertFalse("SingletonMap should not be equal to a non‑Map object",
                mapSelf.equals("not a map"));

        // 7. Equality when the SingletonMap is uninitialized (key == UNINITIALIZED).
        //    We create an instance via the default constructor (if present) or via reflection.
        SingletonMap<?, ?> uninitMap;
        try {
            // Prefer a public no‑arg constructor if it exists.
            uninitMap = SingletonMap.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // Fall back to reflection: create an instance with the two‑arg constructor
            // and then force the internal key to the sentinel UNINITIALIZED value.
            uninitMap = SingletonMap.class.getDeclaredConstructor(Object.class, Object.class)
                    .newInstance(null, null);
            Field keyField = SingletonMap.class.getDeclaredField("key");
            keyField.setAccessible(true);
            Field uninitField = SingletonMap.class.getDeclaredField("UNINITIALIZED");
            uninitField.setAccessible(true);
            Object uninitSentinel = uninitField.get(null);
            keyField.set(uninitMap, uninitSentinel);
        }

        // The uninitialized map should behave like an empty map.
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("Uninitialized SingletonMap should be equal to an empty Map",
                uninitMap.equals(emptyMap));
        assertFalse("Uninitialized SingletonMap should not be equal to a non‑empty Map",
                uninitMap.equals(regularSame));
    }
}
