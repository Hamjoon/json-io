package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Locate the private static map that holds the permanent alias type names.
        Field aliasMapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                aliasMapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the permanent alias map field in ReadOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(null);

        // Ensure a clean state before the test.
        aliasMap.clear();

        // Insert a known alias that matches the pattern we will later remove.
        aliasMap.put("myAlias", "com.mycompany.Foo");
        assertFalse("Alias map should contain the test entry before removal", aliasMap.isEmpty());

        // The method expects a regular‑expression pattern, not a simple wildcard.
        // Escape the dot characters and use ".*" to match any class name under the package.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.mycompany\\..*");

        // Verify that the matching entry has been removed.
        assertTrue("Alias map should be empty after removing matching aliases", aliasMap.isEmpty());
    }
}
