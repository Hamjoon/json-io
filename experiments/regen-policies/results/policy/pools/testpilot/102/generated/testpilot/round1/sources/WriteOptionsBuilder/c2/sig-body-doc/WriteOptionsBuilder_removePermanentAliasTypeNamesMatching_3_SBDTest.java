package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static BASE_ALIAS_MAPPINGS field
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original state to restore after test
        Map<String, String> originalCopy = Map.copyOf(baseAliasMap);

        try {
            // Insert test entries
            baseAliasMap.put("com.example.Foo", "FooAlias");
            baseAliasMap.put("com.example.Bar", "BarAlias");
            baseAliasMap.put("org.sample.Test", "TestAlias");

            // Verify entries are present before removal
            assertTrue(baseAliasMap.containsKey("com.example.Foo"));
            assertTrue(baseAliasMap.containsKey("com.example.Bar"));
            assertTrue(baseAliasMap.containsKey("org.sample.Test"));

            // Remove entries matching the pattern "com.example.F*"
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.F*");

            // Foo should be removed, Bar and Test should remain
            assertFalse("Foo entry should have been removed", baseAliasMap.containsKey("com.example.Foo"));
            assertTrue("Bar entry should remain", baseAliasMap.containsKey("com.example.Bar"));
            assertTrue("Test entry should remain", baseAliasMap.containsKey("org.sample.Test"));

            // Now remove entries matching a pattern with a single-character wildcard
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("org.sample.T?st");

            // Test entry should be removed
            assertFalse("Test entry should have been removed", baseAliasMap.containsKey("org.sample.Test"));
            // Bar should still be present
            assertTrue("Bar entry should still be present", baseAliasMap.containsKey("com.example.Bar"));
        } finally {
            // Restore original map contents to avoid side‑effects on other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
