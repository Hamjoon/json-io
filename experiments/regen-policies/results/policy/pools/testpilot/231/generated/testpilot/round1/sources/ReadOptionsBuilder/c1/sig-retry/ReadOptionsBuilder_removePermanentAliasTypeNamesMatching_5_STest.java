package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static Set that holds the permanent alias type names.
        Field aliasField;
        try {
            aliasField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        } catch (NoSuchFieldException e) {
            // Fallback to the camel‑case name used in some versions.
            aliasField = ReadOptionsBuilder.class.getDeclaredField("permanentAliasTypeNames");
        }
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> aliasSet = (Set<String>) aliasField.get(null);

        // Preserve the original state so we don't affect other tests.
        Set<String> original = new HashSet<>(aliasSet);
        try {
            // Start from a clean slate.
            aliasSet.clear();

            // Add two test aliases directly (the builder does not expose a var‑args add method).
            aliasSet.add("com.example.Foo");
            aliasSet.add("com.example.Bar");

            // Verify both aliases are present.
            assertTrue("Alias set should contain Foo", aliasSet.contains("com.example.Foo"));
            assertTrue("Alias set should contain Bar", aliasSet.contains("com.example.Bar"));
            assertEquals("Alias set should contain exactly two entries", 2, aliasSet.size());

            // Remove only the Foo alias using a regex pattern.
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\.Foo");

            // Verify Foo has been removed and Bar remains.
            assertFalse("Alias set should no longer contain Foo", aliasSet.contains("com.example.Foo"));
            assertTrue("Alias set should still contain Bar", aliasSet.contains("com.example.Bar"));
            assertEquals("Alias set should contain exactly one entry after removal", 1, aliasSet.size());

            // Now remove any remaining alias using a wildcard pattern.
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

            // Verify the set is now empty.
            assertTrue("Alias set should be empty after wildcard removal", aliasSet.isEmpty());
        } finally {
            // Restore the original alias set to avoid side effects.
            aliasSet.clear();
            aliasSet.addAll(original);
        }
    }
}
