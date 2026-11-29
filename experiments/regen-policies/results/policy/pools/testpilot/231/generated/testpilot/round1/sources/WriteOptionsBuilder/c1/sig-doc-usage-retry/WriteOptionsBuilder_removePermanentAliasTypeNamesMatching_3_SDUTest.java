package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDUTest {

    // Simple class used for testing alias removal
    static class TestClass {
        public int value = 42;
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the internal permanent‑alias map (the field name changed
        //    between library versions).  The map lives either in
        //    WriteOptionsBuilder or in WriteOptions, and its name may be
        //    upper‑case or lower‑case.
        // -----------------------------------------------------------------
        Field mapField = null;
        Class<?>[] candidateClasses = {WriteOptionsBuilder.class, WriteOptions.class};
        String[] candidateNames   = {"PERMANENT_ALIAS_MAP", "permanentAliasMap"};

        for (Class<?> clazz : candidateClasses) {
            for (String name : candidateNames) {
                try {
                    mapField = clazz.getDeclaredField(name);
                    break; // found it
                } catch (NoSuchFieldException ignored) {
                    // try next name
                }
            }
            if (mapField != null) break; // stop searching classes
        }

        assertNotNull("Could not locate the permanent‑alias map field via reflection", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);
        assertNotNull("Alias map should not be null", aliasMap);

        // -----------------------------------------------------------------
        // 2. Insert a known alias entry for the test class
        // -----------------------------------------------------------------
        String className = TestClass.class.getName(); // e.g.
        // com.cedarsoftware.io.WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDUTest$TestClass
        String alias = "MyTestAlias";
        aliasMap.put(className, alias);
        assertTrue("Alias map must contain the test entry before removal", aliasMap.containsKey(className));

        // -----------------------------------------------------------------
        // 3. Call the method under test with a pattern that matches the class name
        // -----------------------------------------------------------------
        // The pattern uses * as a wildcard – it should match the fully‑qualified name above.
        String pattern = "com.cedarsoftware.io.*TestClass";
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);

        // -----------------------------------------------------------------
        // 4. Verify that the entry has been removed
        // -----------------------------------------------------------------
        assertFalse("Alias map must NOT contain the test entry after removal", aliasMap.containsKey(className));

        // -----------------------------------------------------------------
        // 5. Clean‑up: ensure the map is left in its original state for other tests
        // -----------------------------------------------------------------
        aliasMap.remove(className);
    }
}
