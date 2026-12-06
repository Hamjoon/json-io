package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static Set that holds the permanent alias type names.
        Field field = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> aliasSet = (Set<String>) field.get(null);

        // Ensure a clean state.
        aliasSet.clear();

        // Populate the set with known values.
        aliasSet.add("com.example.Foo");
        aliasSet.add("com.example.Bar");
        aliasSet.add("org.test.Baz");

        // Remove entries that match the given pattern.
        // The implementation treats the pattern as a simple wildcard where '*' matches any characters.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // Verify that matching entries have been removed.
        assertFalse("com.example.Foo should have been removed", aliasSet.contains("com.example.Foo"));
        assertFalse("com.example.Bar should have been removed", aliasSet.contains("com.example.Bar"));

        // Verify that non‑matching entries remain untouched.
        assertTrue("org.test.Baz should remain", aliasSet.contains("org.test.Baz"));

        // A pattern that matches nothing must not affect the remaining entries.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("non.existing.*");
        assertTrue("org.test.Baz should still remain after non‑matching removal", aliasSet.contains("org.test.Baz"));
    }
}
