package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForNull_3_SBTest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // Scenario 1: Map with non‑null, null and missing keys (String → Integer)
        Map<String, Integer> intMap = new HashMap<>();
        intMap.put("present", 7);
        intMap.put("nullValue", null);
        Integer defaultInt = 99;

        // non‑null value should be returned unchanged
        assertEquals(Integer.valueOf(7), MetaUtils.getValueWithDefaultForNull(intMap, "present", defaultInt));

        // explicit null value should cause the default to be returned
        assertEquals(defaultInt, MetaUtils.getValueWithDefaultForNull(intMap, "nullValue", defaultInt));

        // missing key should also cause the default to be returned
        assertEquals(defaultInt, MetaUtils.getValueWithDefaultForNull(intMap, "missing", defaultInt));

        // Scenario 2: Different generic types (Integer → String)
        Map<Integer, String> strMap = new HashMap<>();
        strMap.put(1, "one");
        strMap.put(2, null);
        String defaultStr = "default";

        // existing non‑null value
        assertEquals("one", MetaUtils.getValueWithDefaultForNull(strMap, 1, defaultStr));

        // key present with null value
        assertEquals(defaultStr, MetaUtils.getValueWithDefaultForNull(strMap, 2, defaultStr));

        // key absent
        assertEquals(defaultStr, MetaUtils.getValueWithDefaultForNull(strMap, 3, defaultStr));
    }
}
