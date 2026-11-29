package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SUTest {

    /**
     * Retrieves the internal {@code Set<String>} that stores the permanent alias type names.
     * The field name has changed across versions of json‑io, so we try a few known
     * possibilities before giving up.
     *
     * @return the mutable set used by {@link ReadOptionsBuilder}
     * @throws Exception if the set cannot be located or accessed
     */
    @SuppressWarnings("unchecked")
    private static Set<String> getPermanentAliasSet() throws Exception {
        String[] possibleNames = {
                "PERMANENT_ALIAS_TYPE_NAMES",          // original name
                "PERMANENT_ALIAS_TYPE_NAMES_SET",      // newer name
                "PERMANENT_ALIAS_TYPE_NAMES_COLLECTION" // fallback guess
        };

        for (String name : possibleNames) {
            try {
                Field f = ReadOptionsBuilder.class.getDeclaredField(name);
                f.setAccessible(true);
                Object o = f.get(null);
                if (o instanceof Set) {
                    return (Set<String>) o;
                }
            } catch (NoSuchFieldException ignored) {
                // try the next possible name
            }
        }
        throw new NoSuchFieldException(
                "Unable to locate the permanent‑alias type‑name Set in ReadOptionsBuilder. " +
                "Tried field names: PERMANENT_ALIAS_TYPE_NAMES, PERMANENT_ALIAS_TYPE_NAMES_SET, " +
                "PERMANENT_ALIAS_TYPE_NAMES_COLLECTION");
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal set that holds the permanent alias type names.
        Set<String> aliasSet = getPermanentAliasSet();

        // Ensure a clean state – remove everything that might already be present.
        // The builder treats the pattern "*" as “match any string”, so this clears the set.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
        aliasSet.clear(); // defensive – in case the wildcard does not clear everything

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
