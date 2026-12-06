package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonMap#containsValue(Object)}.
 */
public class SingletonMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal (initialized) map – value matches
        // -----------------------------------------------------------------
        SingletonMap map = new SingletonMap("key", "value");
        assertTrue("containsValue should return true for the stored value", map.containsValue("value"));

        // -----------------------------------------------------------------
        // 2. Normal (initialized) map – value does NOT match
        // -----------------------------------------------------------------
        assertFalse("containsValue should return false for a different value", map.containsValue("other"));
        assertFalse("containsValue should return false for null when stored value is non‑null", map.containsValue(null));

        // -----------------------------------------------------------------
        // 3. Un‑initialized map – value field set to the internal sentinel
        // -----------------------------------------------------------------
        // Obtain the private static sentinel used by SingletonMap
        Field sentinelField = SingletonMap.class.getDeclaredField("UNINITIALIZED");
        sentinelField.setAccessible(true);
        Object sentinel = sentinelField.get(null);

        // Replace the internal value with the sentinel to simulate an un‑initialized map
        Field valueField = SingletonMap.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(map, sentinel);

        // After forcing the map into the un‑initialized state, containsValue must be false
        assertFalse("containsValue must return false when the map is un‑initialized (any argument)",
                map.containsValue("value"));
        assertFalse("containsValue must return false when the map is un‑initialized (null argument)",
                map.containsValue(null));
    }
}
