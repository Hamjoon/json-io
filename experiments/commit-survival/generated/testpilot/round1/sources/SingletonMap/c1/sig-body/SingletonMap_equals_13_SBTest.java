package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;

public class SingletonMap_equals_13_SBTest {

    @Test
    public void testEquals() throws Exception {
        // 1. Reflexive equality
        SingletonMap map1 = new SingletonMap("key", "value");
        assertTrue("SingletonMap should be equal to itself", map1.equals(map1));

        // 2. Equality with another Map containing the same single entry
        Map<String, String> sameEntry = new HashMap<>();
        sameEntry.put("key", "value");
        assertTrue("SingletonMap should be equal to a Map with the same entry", map1.equals(sameEntry));
        // HashMap's equals should also consider them equal
        assertTrue("HashMap should be equal to SingletonMap with the same entry", sameEntry.equals(map1));

        // 3. Different key
        Map<String, String> diffKey = new HashMap<>();
        diffKey.put("otherKey", "value");
        assertFalse("SingletonMap should not be equal when the key differs", map1.equals(diffKey));

        // 4. Different value
        Map<String, String> diffValue = new HashMap<>();
        diffValue.put("key", "otherValue");
        assertFalse("SingletonMap should not be equal when the value differs", map1.equals(diffValue));

        // 5. Different size (more entries)
        Map<String, String> largerMap = new HashMap<>();
        largerMap.put("key", "value");
        largerMap.put("extra", "extraValue");
        assertFalse("SingletonMap should not be equal to a larger Map", map1.equals(largerMap));

        // 6. Different size (empty map)
        Map<String, String> emptyMap = new HashMap<>();
        assertFalse("SingletonMap should not be equal to an empty Map", map1.equals(emptyMap));

        // 7. Non‑Map object
        Object notAMap = "I am not a map";
        assertFalse("SingletonMap should not be equal to a non‑Map object", map1.equals(notAMap));

        // 8. Uninitialized SingletonMap (key == UNINITIALIZED)
        // The class defines a sentinel called UNINITIALIZED; we obtain it via reflection.
        java.lang.reflect.Field uninitField = SingletonMap.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object UNINITIALIZED = uninitField.get(null);

        // Create an instance using the default constructor (if present) or via reflection.
        SingletonMap uninitMap;
        try {
            uninitMap = new SingletonMap(); // default ctor expected for deserialization use‑case
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: allocate without invoking a constructor
            java.lang.reflect.Constructor<SingletonMap> ctor =
                    SingletonMap.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            uninitMap = ctor.newInstance();
        }

        // Force the internal key to the UNINITIALIZED sentinel (simulating the deserialized state)
        java.lang.reflect.Field keyField = SingletonMap.class.getDeclaredField("key");
        keyField.setAccessible(true);
        keyField.set(uninitMap, UNINITIALIZED);

        // The size of an uninitialized SingletonMap should be 0
        assertEquals("Uninitialized SingletonMap should report size 0", 0, uninitMap.size());

        // Equality with an empty map should be true (size matches and key is UNINITIALIZED)
        assertTrue("Uninitialized SingletonMap should be equal to an empty Map", uninitMap.equals(emptyMap));
        // Conversely, empty map should consider it equal via its own equals implementation
        assertTrue("Empty HashMap should be equal to an uninitialized SingletonMap", emptyMap.equals(uninitMap));
    }
}
