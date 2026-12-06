package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDUTest {

    // Simple class used for alias testing
    public static class TestClass {
        public int value = 42;
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Locate the internal permanent‑alias map inside WriteOptionsBuilder
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the map should be static and have String keys/values
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    mapField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the permanent alias map field in WriteOptionsBuilder", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // -----------------------------------------------------------------
        // 2. Ensure a clean state and add a known alias entry
        // -----------------------------------------------------------------
        aliasMap.clear();
        String className = TestClass.class.getName();
        String alias = "MyAlias";
        aliasMap.put(className, alias);
        assertTrue("Alias map should contain the test entry before removal", aliasMap.containsKey(className));

        // -----------------------------------------------------------------
        // 3. Invoke the method under test with a pattern that matches the class name
        // -----------------------------------------------------------------
        // The API uses * as a wildcard for any sequence of characters.
        // Using "*TestClass" will match the fully‑qualified name of TestClass.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*TestClass");

        // -----------------------------------------------------------------
        // 4. Verify that the matching entry has been removed
        // -----------------------------------------------------------------
        assertFalse("Alias map should no longer contain the test entry after removal", aliasMap.containsKey(className));

        // -----------------------------------------------------------------
        // 5. Add the entry again and verify that a non‑matching pattern does NOT remove it
        // -----------------------------------------------------------------
        aliasMap.put(className, alias);
        assertTrue("Alias map should contain the test entry before non‑matching removal", aliasMap.containsKey(className));

        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.otherpackage.*");
        assertTrue("Alias map should still contain the test entry after non‑matching removal", aliasMap.containsKey(className));

        // Clean up for other tests
        aliasMap.clear();
    }
}
