package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static BASE_ALIAS_MAPPINGS field
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) field.get(null);

        // Preserve original content to restore after test
        Map<String, String> original = new HashMap<>(aliasMap);

        try {
            // Insert test entries
            aliasMap.put("com.mycompany.Foo", "FooAlias");
            aliasMap.put("com.mycompany.Bar", "BarAlias");
            aliasMap.put("com.other.Baz", "BazAlias");

            // Verify entries are present before removal
            assertTrue(aliasMap.containsKey("com.mycompany.Foo"));
            assertTrue(aliasMap.containsKey("com.mycompany.Bar"));
            assertTrue(aliasMap.containsKey("com.other.Baz"));

            // Invoke the method under test.
            // The method expects a regular‑expression pattern, not a glob.
            // Escape the dots and match any class name after the package.
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.mycompany\\..*");

            // Entries matching the pattern should be removed
            assertFalse("Alias for com.mycompany.Foo should be removed", aliasMap.containsKey("com.mycompany.Foo"));
            assertFalse("Alias for com.mycompany.Bar should be removed", aliasMap.containsKey("com.mycompany.Bar"));

            // Non‑matching entries must remain untouched
            assertTrue("Alias for com.other.Baz should remain", aliasMap.containsKey("com.other.Baz"));
        } finally {
            // Restore the original map state to avoid side‑effects for other tests
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
