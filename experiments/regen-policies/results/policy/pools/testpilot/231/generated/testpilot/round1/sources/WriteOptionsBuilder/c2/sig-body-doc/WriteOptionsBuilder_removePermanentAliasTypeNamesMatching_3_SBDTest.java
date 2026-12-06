package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original content to restore after test
        Map<String, String> original = Map.copyOf(aliasMap);
        try {
            // Insert test entries
            aliasMap.put("com.example.TestClass", "TestAlias");
            aliasMap.put("org.other.OtherClass", "OtherAlias");

            // Verify entries are present before removal
            assertTrue(aliasMap.containsKey("com.example.TestClass"));
            assertTrue(aliasMap.containsKey("org.other.OtherClass"));

            // Invoke the method under test with a pattern that matches only the first entry
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // The matching entry should be removed
            assertFalse("Matching alias should be removed", aliasMap.containsKey("com.example.TestClass"));
            // The non‑matching entry should remain untouched
            assertTrue("Non‑matching alias should remain", aliasMap.containsKey("org.other.OtherClass"));
        } finally {
            // Restore the original map state to avoid side effects for other tests
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
