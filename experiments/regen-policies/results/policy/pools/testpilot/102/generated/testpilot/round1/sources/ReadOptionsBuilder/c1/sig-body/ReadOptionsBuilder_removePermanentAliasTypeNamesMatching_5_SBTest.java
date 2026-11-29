package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original content so we can restore it after the test
        Map<String, String> originalCopy = new HashMap<>(baseAliasMap);
        try {
            // Insert test data
            baseAliasMap.put("aliasFoo", "com.example.Foo");
            baseAliasMap.put("aliasBar", "com.example.Bar");
            baseAliasMap.put("aliasBaz", "org.test.Baz");

            // Verify that the entries are present before removal
            assertTrue(baseAliasMap.containsKey("aliasFoo"));
            assertTrue(baseAliasMap.containsKey("aliasBar"));
            assertTrue(baseAliasMap.containsKey("aliasBaz"));

            // Invoke the method under test with a wildcard pattern that matches the first two entries
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // The matching entries should have been removed
            assertFalse("aliasFoo should have been removed", baseAliasMap.containsKey("aliasFoo"));
            assertFalse("aliasBar should have been removed", baseAliasMap.containsKey("aliasBar"));

            // The non‑matching entry must remain untouched
            assertTrue("aliasBaz should remain", baseAliasMap.containsKey("aliasBaz"));
            assertEquals("org.test.Baz", baseAliasMap.get("aliasBaz"));
        } finally {
            // Restore the original map state to avoid side effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
