package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 */
public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field baseAliasField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        baseAliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) baseAliasField.get(null);

        // Preserve original content so we can restore it after the test
        Map<String, String> original = new HashMap<>(baseAliasMap);
        try {
            // Prepare a known state
            baseAliasMap.clear();
            baseAliasMap.put("com.example.Foo", "FooAlias");
            baseAliasMap.put("org.test.Bar", "BarAlias");
            baseAliasMap.put("com.example.sub.Baz", "BazAlias");

            // Invoke the method under test with a wildcard pattern
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Verify that only the entries whose keys match the pattern were removed
            assertEquals("Only one entry should remain after removal", 1, baseAliasMap.size());
            assertTrue("Remaining entry should be the non‑matching key",
                    baseAliasMap.containsKey("org.test.Bar"));
            assertEquals("Alias for the remaining key must be unchanged",
                    "BarAlias", baseAliasMap.get("org.test.Bar"));

            // Call the method with a pattern that matches nothing and ensure map stays unchanged
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("non.existent.*");
            assertEquals("Map size should stay the same when pattern matches nothing", 1, baseAliasMap.size());
            assertTrue("Existing entry must still be present", baseAliasMap.containsKey("org.test.Bar"));
        } finally {
            // Restore the original map contents to avoid side‑effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
