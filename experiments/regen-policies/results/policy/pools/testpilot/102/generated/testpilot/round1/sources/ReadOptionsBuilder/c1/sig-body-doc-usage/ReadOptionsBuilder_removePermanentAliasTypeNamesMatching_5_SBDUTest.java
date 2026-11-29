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
            // Insert test entries
            aliasMap.put("com.example.TestClassA", "aliasA");
            aliasMap.put("com.example.TestClassB", "aliasB");
            aliasMap.put("com.example.TestClassC", "specialAlias");

            // Verify they are present before removal
            assertTrue(aliasMap.containsValue("aliasA"));
            assertTrue(aliasMap.containsValue("aliasB"));
            assertTrue(aliasMap.containsValue("specialAlias"));

            // Remove only the alias that matches the pattern "aliasA"
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("aliasA");

            // aliasA should be gone, others should stay
            assertFalse("aliasA should have been removed", aliasMap.containsValue("aliasA"));
            assertTrue("aliasB should remain", aliasMap.containsValue("aliasB"));
            assertTrue("specialAlias should remain", aliasMap.containsValue("specialAlias"));

            // Now remove using a wildcard pattern that matches the remaining aliases
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("alias*");

            // Both aliasB and specialAlias should now be removed
            assertFalse(aliasMap.containsValue("aliasB"));
            assertFalse(aliasMap.containsValue("specialAlias"));
        } finally {
            // Restore the original map contents to avoid side‑effects on other tests
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
