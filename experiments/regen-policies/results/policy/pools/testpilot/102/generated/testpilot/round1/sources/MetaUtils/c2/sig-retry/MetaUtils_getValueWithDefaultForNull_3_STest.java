package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MetaUtils_getValueWithDefaultForNull_3_STest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // Normal map with a non‑null value
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        assertEquals("value1", MetaUtils.getValueWithDefaultForNull(map, "key1", "default"));

        // Map contains the key but the associated value is null → default should be returned
        map.put("key2", null);
        assertEquals("default", MetaUtils.getValueWithDefaultForNull(map, "key2", "default"));

        // Key is absent from the map → default should be returned
        assertEquals("default", MetaUtils.getValueWithDefaultForNull(map, "missingKey", "default"));

        // The map itself is null → method is expected to throw NullPointerException
        assertThrows(NullPointerException.class,
                () -> MetaUtils.getValueWithDefaultForNull(null, "anyKey", "default"));

        // Verify generic handling with a different type
        Map<Integer, Integer> intMap = new HashMap<>();
        intMap.put(1, 100);
        assertEquals(Integer.valueOf(100), MetaUtils.getValueWithDefaultForNull(intMap, 1, 0));
        intMap.put(2, null);
        assertEquals(Integer.valueOf(0), MetaUtils.getValueWithDefaultForNull(intMap, 2, 0));
    }
}
