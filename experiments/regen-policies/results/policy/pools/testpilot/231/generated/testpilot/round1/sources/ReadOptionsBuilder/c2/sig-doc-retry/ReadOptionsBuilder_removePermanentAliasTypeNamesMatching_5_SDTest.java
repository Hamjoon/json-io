package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // Locate the private static map that holds the permanent alias type names.
        // The field name changed between library versions, so we try the two
        // known possibilities.
        // -----------------------------------------------------------------
        Field mapField;
        try {
            mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        } catch (NoSuchFieldException e) {
            // Fallback for newer/older versions of the library
            mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES_MAP");
        }
        mapField.setAccessible(true);
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // -----------------------------------------------------------------
        // Ensure a clean state before the test.
        // -----------------------------------------------------------------
        aliasMap.clear();

        // Populate the map with a few entries.
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.example.Bar", "BarAlias");
        aliasMap.put("org.test.Baz", "BazAlias");
        aliasMap.put("org.test.Qux", "QuxAlias");

        // Verify that all entries are present initially.
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("com.example.Bar"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));
        assertTrue(aliasMap.containsKey("org.test.Qux"));

        // -----------------------------------------------------------------
        // Remove entries that match the pattern "com.example.*"
        // -----------------------------------------------------------------
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // Entries under com.example.* should be gone.
        assertFalse(aliasMap.containsKey("com.example.Foo"));
        assertFalse(aliasMap.containsKey("com.example.Bar"));

        // Entries that do not match should remain.
        assertTrue(aliasMap.containsKey("org.test.Baz"));
        assertTrue(aliasMap.containsKey("org.test.Qux"));

        // -----------------------------------------------------------------
        // Now test a pattern with the '?' wildcard.
        // The pattern "org.test.B?z" should match "org.test.Baz" only.
        // -----------------------------------------------------------------
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("org.test.B?z");

        // "org.test.Baz" should be removed, "org.test.Qux" should stay.
        assertFalse(aliasMap.containsKey("org.test.Baz"));
        assertTrue(aliasMap.containsKey("org.test.Qux"));
    }
}
