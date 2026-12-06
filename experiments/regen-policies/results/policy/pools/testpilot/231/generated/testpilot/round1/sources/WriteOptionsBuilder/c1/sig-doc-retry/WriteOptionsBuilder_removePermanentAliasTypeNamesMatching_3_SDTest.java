package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // The field that stores the permanent alias mappings has changed name in recent versions.
        // Try the known possible names until we find the correct one.
        String[] possibleNames = {
                "permanentAliasTypeNames",          // original name used by the failing test
                "permanentAliasTypeNamesMap",       // name used in newer releases
                "permanentAliasTypeNamesCache",     // another possible name
                "PERMANENT_ALIAS_TYPE_NAMES"        // just in case it became a constant
        };

        Field cacheField = null;
        for (String name : possibleNames) {
            try {
                cacheField = WriteOptionsBuilder.class.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }

        assertNotNull("Unable to locate the permanent alias cache field in WriteOptionsBuilder", cacheField);
        cacheField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> cache = (Map<String, String>) cacheField.get(null);

        // Start from a clean state.
        cache.clear();

        // Populate the cache with a mixture of class names.
        cache.put("com.example.Foo", "FooAlias");
        cache.put("com.example.Bar", "BarAlias");
        cache.put("com.example.F1",  "F1Alias");
        cache.put("org.test.Baz",   "BazAlias");

        // Invoke the method under test with a wildcard pattern that should match
        // all entries whose fully‑qualified name starts with "com.example.".
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // All matching entries must have been removed.
        assertFalse("Foo should have been removed", cache.containsKey("com.example.Foo"));
        assertFalse("Bar should have been removed", cache.containsKey("com.example.Bar"));
        assertFalse("F1 should have been removed", cache.containsKey("com.example.F1"));

        // Entries that do not match the pattern must remain untouched.
        assertTrue("Baz should remain", cache.containsKey("org.test.Baz"));
        assertEquals("BazAlias", cache.get("org.test.Baz"));
    }
}
