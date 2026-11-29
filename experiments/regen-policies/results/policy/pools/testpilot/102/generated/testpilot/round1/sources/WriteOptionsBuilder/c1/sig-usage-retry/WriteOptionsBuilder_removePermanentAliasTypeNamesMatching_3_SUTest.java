package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static map that holds permanent alias type names
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        aliasField.setAccessible(true);

        // Preserve the original state so the test does not affect other tests
        @SuppressWarnings("unchecked")
        Map<String, String> original = new HashMap<>((Map<String, String>) aliasField.get(null));

        try {
            // Directly add a permanent alias that we will later try to remove
            @SuppressWarnings("unchecked")
            Map<String, String> aliasMap = (Map<String, String>) aliasField.get(null);
            aliasMap.put("myAlias", "com.example.MyClass");

            // Verify the alias was added
            assertTrue("Alias should have been added", aliasMap.containsKey("myAlias"));
            assertEquals("com.example.MyClass", aliasMap.get("myAlias"));

            // Remove aliases that match the given pattern
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Verify the alias was removed
            @SuppressWarnings("unchecked")
            Map<String, String> afterRemoval = (Map<String, String>) aliasField.get(null);
            assertFalse("Alias should have been removed by pattern", afterRemoval.containsKey("myAlias"));
        } finally {
            // Restore the original map to avoid side‑effects for other tests
            aliasField.set(null, original);
        }
    }
}
