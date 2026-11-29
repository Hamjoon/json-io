package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Locate the private static alias map inside WriteOptionsBuilder.
        // -----------------------------------------------------------------
        Field aliasMapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // heuristic: the field that holds permanent aliases is a static Map
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    aliasMapField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the permanent alias map field in WriteOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(null);
        assertNotNull("Alias map should not be null", aliasMap);

        // -----------------------------------------------------------------
        // 2. Preserve original state so the test does not pollute global data.
        // -----------------------------------------------------------------
        Map<String, String> original = new HashMap<>(aliasMap);
        try {
            // -----------------------------------------------------------------
            // 3. Populate the map with two entries: one that matches the pattern,
            //    one that does not.
            // -----------------------------------------------------------------
            String matchingKey = "com.example.Foo";
            String matchingAlias = "FooAlias";
            String nonMatchingKey = "org.other.Bar";
            String nonMatchingAlias = "BarAlias";

            aliasMap.put(matchingKey, matchingAlias);
            aliasMap.put(nonMatchingKey, nonMatchingAlias);

            assertTrue("Map should contain the matching entry before removal", aliasMap.containsKey(matchingKey));
            assertTrue("Map should contain the non‑matching entry before removal", aliasMap.containsKey(nonMatchingKey));

            // -----------------------------------------------------------------
            // 4. Invoke the method under test.
            // -----------------------------------------------------------------
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // -----------------------------------------------------------------
            // 5. Verify that the matching entry has been removed and the other
            //    entry is still present.
            // -----------------------------------------------------------------
            assertFalse("Matching entry should have been removed", aliasMap.containsKey(matchingKey));
            assertTrue("Non‑matching entry must remain", aliasMap.containsKey(nonMatchingKey));
        } finally {
            // -----------------------------------------------------------------
            // 6. Restore the original map contents.
            // -----------------------------------------------------------------
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
