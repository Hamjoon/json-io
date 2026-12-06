package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state
        aliasMap.clear();

        // Populate the map with a few entries
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.example.Bar", "BarAlias");
        aliasMap.put("org.test.Baz", "BazAlias");

        /* -----------------------------------------------------------------
         * The implementation of removePermanentAliasTypeNamesMatching
         * treats the supplied pattern as a regular expression.  Therefore
         * the '.' characters in a fully‑qualified class name must be escaped.
         * The original test used a glob‑style pattern (e.g. "com.example.*")
         * which does not match the regex interpretation, causing the
         * assertion failure.  The patterns below are proper regular
         * expressions that achieve the same intent.
         * ----------------------------------------------------------------- */

        // Remove entries that match the regular‑expression pattern for the package
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

        // Verify that the matching entries have been removed
        assertFalse("com.example.Foo should have been removed", aliasMap.containsKey("com.example.Foo"));
        assertFalse("com.example.Bar should have been removed", aliasMap.containsKey("com.example.Bar"));

        // Verify that non‑matching entry is still present
        assertTrue("org.test.Baz should remain", aliasMap.containsKey("org.test.Baz"));
        assertEquals("BazAlias", aliasMap.get("org.test.Baz"));

        // Now remove the remaining entry using a regular‑expression pattern that
        // matches a single character (the '?' wildcard in the original test)
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("org\\.test\\.Ba.");

        // The map should now be empty
        assertTrue("All entries should have been removed", aliasMap.isEmpty());
    }
}
