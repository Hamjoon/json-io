package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link MetaUtils#getValueWithDefaultForNull(Map, Object, Object)}.
 */
public class MetaUtils_getValueWithDefaultForNull_11_STest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // ---- String → Integer map -------------------------------------------------
        Map<String, Integer> stringIntMap = new HashMap<>();
        stringIntMap.put("present", 10);   // non‑null value
        stringIntMap.put("nullVal", null); // explicit null value

        Integer defaultInt = 99;

        // value present and non‑null → should return the map value
        assertEquals(Integer.valueOf(10),
                MetaUtils.getValueWithDefaultForNull(stringIntMap, "present", defaultInt));

        // value present but null → should return the default
        assertEquals(defaultInt,
                MetaUtils.getValueWithDefaultForNull(stringIntMap, "nullVal", defaultInt));

        // key absent → should return the default
        assertEquals(defaultInt,
                MetaUtils.getValueWithDefaultForNull(stringIntMap, "missing", defaultInt));

        // Ensure the map has not been altered by the utility method
        assertTrue(stringIntMap.containsKey("present"));
        assertTrue(stringIntMap.containsKey("nullVal"));
        assertEquals(2, stringIntMap.size());

        // ---- Integer → String map -------------------------------------------------
        Map<Integer, String> intStringMap = new HashMap<>();
        intStringMap.put(1, "one");
        intStringMap.put(2, null); // explicit null

        String defaultStr = "default";

        // existing non‑null value
        assertEquals("one",
                MetaUtils.getValueWithDefaultForNull(intStringMap, 1, defaultStr));

        // existing null value → default
        assertEquals(defaultStr,
                MetaUtils.getValueWithDefaultForNull(intStringMap, 2, defaultStr));

        // missing key → default
        assertEquals(defaultStr,
                MetaUtils.getValueWithDefaultForNull(intStringMap, 3, defaultStr));
    }
}
