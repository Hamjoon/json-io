package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_STest {

    /**
     * Helper that discovers the private static {@code Set<String>} that holds the permanent alias type names.
     * The actual field name may differ between library versions, so we locate it by type and a name hint.
     */
    @SuppressWarnings("unchecked")
    private static Set<String> getPermanentAliasSet() throws ReflectiveOperationException {
        Field aliasField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                // Prefer a field whose name mentions "alias"
                if (f.getName().toLowerCase().contains("alias")) {
                    aliasField = f;
                    break;
                }
            }
        }
        if (aliasField == null) {
            throw new NoSuchFieldException("Unable to locate the permanent alias Set in ReadOptionsBuilder");
        }
        aliasField.setAccessible(true);
        return (Set<String>) aliasField.get(null);
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        try {
            // Obtain the internal set and start from a clean state
            Set<String> aliasSet = getPermanentAliasSet();
            aliasSet.clear();

            // Populate the set using the public API (so the test works even if the field name changes)
            ReadOptionsBuilder.addPermanentAliasTypeNames(
                    "com.example.Foo",
                    "com.example.Bar",
                    "org.test.Baz"
            );

            // Verify the initial contents
            assertEquals("Initial size should be 3", 3, aliasSet.size());
            assertTrue(aliasSet.contains("com.example.Foo"));
            assertTrue(aliasSet.contains("com.example.Bar"));
            assertTrue(aliasSet.contains("org.test.Baz"));

            // Remove entries that match the given regex
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

            // After removal only the non‑matching entry must remain
            assertEquals("Only one entry should remain after removal", 1, aliasSet.size());
            assertTrue(aliasSet.contains("org.test.Baz"));
            assertFalse(aliasSet.contains("com.example.Foo"));
            assertFalse(aliasSet.contains("com.example.Bar"));

            // Attempt to remove with a pattern that matches nothing – the set must stay unchanged
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("nonexistent\\.Class.*");
            assertEquals("Set size must stay unchanged when pattern matches nothing", 1, aliasSet.size());
            assertTrue(aliasSet.contains("org.test.Baz"));
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed: " + e);
        }
    }
}
