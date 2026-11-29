package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field baseAliasField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        baseAliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) baseAliasField.get(null);

        // Preserve original content to restore after test
        Map<String, String> originalCopy = Map.copyOf(baseAliasMap);

        try {
            // Ensure a clean state for the test
            baseAliasMap.clear();

            // Populate the map with known entries
            baseAliasMap.put("com.mycompany.Foo", "FooAlias");
            baseAliasMap.put("com.mycompany.sub.Bar", "BarAlias");
            baseAliasMap.put("com.example.Baz", "BazAlias");

            // Verify initial state
            assertEquals(3, baseAliasMap.size());
            assertTrue(baseAliasMap.containsKey("com.mycompany.Foo"));
            assertTrue(baseAliasMap.containsKey("com.mycompany.sub.Bar"));
            assertTrue(baseAliasMap.containsKey("com.example.Baz"));

            // Invoke the method under test with a proper regex pattern
            // The method expects a regular expression, not a wildcard.
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.mycompany\\..*");

            // Verify that matching entries have been removed
            assertEquals(1, baseAliasMap.size());
            assertFalse(baseAliasMap.containsKey("com.mycompany.Foo"));
            assertFalse(baseAliasMap.containsKey("com.mycompany.sub.Bar"));
            // Non‑matching entry should remain
            assertTrue(baseAliasMap.containsKey("com.example.Baz"));
        } finally {
            // Restore original map contents to avoid side‑effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
