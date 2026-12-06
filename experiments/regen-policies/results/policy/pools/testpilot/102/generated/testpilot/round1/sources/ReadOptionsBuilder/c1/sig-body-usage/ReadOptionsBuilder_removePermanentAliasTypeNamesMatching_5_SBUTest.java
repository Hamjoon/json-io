package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original content to restore after test
        Map<String, String> originalCopy = new HashMap<>(baseAliasMap);

        try {
            // Insert test data
            baseAliasMap.put("aliasToRemove", "com.example.TestClass");
            baseAliasMap.put("aliasToKeep",   "org.other.KeepClass");

            // Ensure both entries are present before removal
            assertTrue(baseAliasMap.containsKey("aliasToRemove"));
            assertTrue(baseAliasMap.containsKey("aliasToKeep"));

            // Invoke the method under test
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Verify that the matching entry was removed
            assertFalse("Matching alias should be removed", baseAliasMap.containsKey("aliasToRemove"));
            // Verify that the non‑matching entry remains
            assertTrue("Non‑matching alias should stay", baseAliasMap.containsKey("aliasToKeep"));
        } finally {
            // Restore original map state to avoid side effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
