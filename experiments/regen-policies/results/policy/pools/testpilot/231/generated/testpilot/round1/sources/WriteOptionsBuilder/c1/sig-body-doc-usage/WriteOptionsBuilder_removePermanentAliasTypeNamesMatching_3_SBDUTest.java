package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static BASE_ALIAS_MAPPINGS field
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) field.get(null);

        // Preserve original content to restore after test
        Map<String, String> original = Map.copyOf(aliasMap);

        try {
            // Insert test entries
            aliasMap.put("com.example.Foo", "FooAlias");
            aliasMap.put("com.example.Bar", "BarAlias");
            aliasMap.put("org.other.Baz", "BazAlias");

            // Verify entries are present before removal
            assertTrue(aliasMap.containsKey("com.example.Foo"));
            assertTrue(aliasMap.containsKey("com.example.Bar"));
            assertTrue(aliasMap.containsKey("org.other.Baz"));

            // Invoke the method under test
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Matching keys should be removed
            assertFalse("com.example.Foo should have been removed", aliasMap.containsKey("com.example.Foo"));
            assertFalse("com.example.Bar should have been removed", aliasMap.containsKey("com.example.Bar"));

            // Non‑matching key should remain
            assertTrue("org.other.Baz should remain", aliasMap.containsKey("org.other.Baz"));
        } finally {
            // Restore original map contents to avoid side‑effects for other tests
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
