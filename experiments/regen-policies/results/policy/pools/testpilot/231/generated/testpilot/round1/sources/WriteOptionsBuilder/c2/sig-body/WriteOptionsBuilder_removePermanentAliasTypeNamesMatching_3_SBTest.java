package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 */
public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseMap = (Map<String, String>) mapField.get(null);

        // Preserve original content so we can restore it after the test
        Map<String, String> original = new HashMap<>(baseMap);
        try {
            // Start with a clean map and add known entries
            baseMap.clear();
            baseMap.put("com.example.Foo", "FooAlias");
            baseMap.put("org.test.Bar", "BarAlias");
            baseMap.put("com.example.sub.Baz", "BazAlias");

            // Remove entries that match the wildcard pattern "com.example.*"
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Verify that only the non‑matching entry remains
            assertEquals("Only one entry should remain after removal", 1, baseMap.size());
            assertTrue("Remaining entry should be org.test.Bar", baseMap.containsKey("org.test.Bar"));
            assertEquals("BarAlias", baseMap.get("org.test.Bar"));

            // Verify that a pattern that matches nothing leaves the map unchanged
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("non.existent.*");
            assertEquals("Map size should stay the same when pattern matches nothing", 1, baseMap.size());
            assertTrue("org.test.Bar should still be present", baseMap.containsKey("org.test.Bar"));
        } finally {
            // Restore the original map contents to avoid side‑effects for other tests
            baseMap.clear();
            baseMap.putAll(original);
        }
    }
}
