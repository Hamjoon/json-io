package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Locate the static Map that holds the permanent alias type names.
        Map<String, String> aliasMap = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, String> candidate = (Map<String, String>) f.get(null);
                // The map used for aliasing is never null; pick the first suitable one.
                if (candidate != null) {
                    aliasMap = candidate;
                    break;
                }
            }
        }
        assertNotNull("Unable to locate the permanent alias map in ReadOptionsBuilder", aliasMap);

        // Ensure a clean state for the test.
        aliasMap.clear();

        // Populate the map with a mixture of class names that should match and not match the pattern.
        aliasMap.put("com.mycompany.Foo", "FooAlias");
        aliasMap.put("com.mycompany.bar.Baz", "BazAlias");
        aliasMap.put("org.other.Other", "OtherAlias");
        aliasMap.put("com.mycompanyX.Qux", "QuxAlias"); // similar prefix but should NOT match "com.mycompany.*"

        // Verify initial state.
        assertEquals(4, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.mycompany.Foo"));
        assertTrue(aliasMap.containsKey("com.mycompany.bar.Baz"));
        assertTrue(aliasMap.containsKey("org.other.Other"));
        assertTrue(aliasMap.containsKey("com.mycompanyX.Qux"));

        // Invoke the method under test: remove all aliases whose class name matches the wildcard pattern.
        // The method expects a regular‑expression, not a simple wildcard, so we must escape the dots.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.mycompany\\..*");

        // After removal, only entries whose class name does NOT match the pattern should remain.
        assertEquals(2, aliasMap.size());
        assertFalse("Alias for com.mycompany.Foo should have been removed", aliasMap.containsKey("com.mycompany.Foo"));
        assertFalse("Alias for com.mycompany.bar.Baz should have been removed", aliasMap.containsKey("com.mycompany.bar.Baz"));
        assertTrue("Alias for org.other.Other should remain", aliasMap.containsKey("org.other.Other"));
        assertTrue("Alias for com.mycompanyX.Qux should remain (pattern does not match)", aliasMap.containsKey("com.mycompanyX.Qux"));
    }
}
