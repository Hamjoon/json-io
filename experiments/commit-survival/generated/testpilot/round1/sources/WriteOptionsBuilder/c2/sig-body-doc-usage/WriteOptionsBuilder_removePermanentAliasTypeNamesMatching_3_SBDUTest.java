package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original content to restore after test
        Map<String, String> originalCopy = new java.util.HashMap<>(aliasMap);
        try {
            // Clear any existing entries and set up known test data
            aliasMap.clear();
            aliasMap.put("com.mycompany.Foo", "FooAlias");
            aliasMap.put("com.mycompany.bar.Baz", "BazAlias");
            aliasMap.put("org.other.Test", "TestAlias");

            // Verify initial state
            assertTrue(aliasMap.containsKey("com.mycompany.Foo"));
            assertTrue(aliasMap.containsKey("com.mycompany.bar.Baz"));
            assertTrue(aliasMap.containsKey("org.other.Test"));

            // Invoke the method under test with a wildcard pattern
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

            // Assert that matching entries have been removed
            assertFalse("Alias for com.mycompany.Foo should be removed",
                    aliasMap.containsKey("com.mycompany.Foo"));
            assertFalse("Alias for com.mycompany.bar.Baz should be removed",
                    aliasMap.containsKey("com.mycompany.bar.Baz"));

            // Assert that non‑matching entries remain untouched
            assertTrue("Alias for org.other.Test should remain",
                    aliasMap.containsKey("org.other.Test"));
        } finally {
            // Restore original map contents to avoid side effects for other tests
            aliasMap.clear();
            aliasMap.putAll(originalCopy);
        }
    }
}
