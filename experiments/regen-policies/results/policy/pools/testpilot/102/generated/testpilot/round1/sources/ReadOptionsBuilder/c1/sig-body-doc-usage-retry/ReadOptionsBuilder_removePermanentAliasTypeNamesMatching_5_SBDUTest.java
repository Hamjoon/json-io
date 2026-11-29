package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal alias map via reflection
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) f.get(null);

        // Preserve original state so we can restore it after the test
        Map<String, String> original = new HashMap<>(aliasMap);

        try {
            // Insert test entries (key = fully‑qualified class name, value = alias)
            aliasMap.put("com.example.TestClassA", "aliasA");
            aliasMap.put("com.example.TestClassB", "aliasB");
            aliasMap.put("com.example.TestClassC", "specialAlias");

            // Verify they are present before removal
            assertTrue(aliasMap.containsKey("com.example.TestClassA"));
            assertTrue(aliasMap.containsKey("com.example.TestClassB"));
            assertTrue(aliasMap.containsKey("com.example.TestClassC"));

            // Remove only the entry whose *key* matches the exact class name
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.TestClassA");

            // The entry for TestClassA should be gone, the others should stay
            assertFalse("TestClassA entry should have been removed", aliasMap.containsKey("com.example.TestClassA"));
            assertTrue("TestClassB entry should remain", aliasMap.containsKey("com.example.TestClassB"));
            assertTrue("TestClassC entry should remain", aliasMap.containsKey("com.example.TestClassC"));

            // Now remove using a wildcard pattern that matches the remaining class names
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\.TestClass.*");

            // Both remaining entries should now be removed
            assertFalse("TestClassB entry should have been removed", aliasMap.containsKey("com.example.TestClassB"));
            assertFalse("TestClassC entry should have been removed", aliasMap.containsKey("com.example.TestClassC"));
        } finally {
            // Restore the original map contents to avoid side‑effects on other tests
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
