package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SUTest {

    /**
     * Helper that discovers the private static {@code Set<String>} used by {@link ReadOptionsBuilder}
     * to store permanent alias type names.  The exact field name may differ between library versions,
     * so we locate it by type and modifiers rather than by a hard‑coded name.
     */
    @SuppressWarnings("unchecked")
    private static Set<String> getPermanentAliasSet() throws Exception {
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                && Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(null);
                if (value == null) {
                    // initialise the set if the implementation lazily creates it
                    Set<String> newSet = new HashSet<>();
                    f.set(null, newSet);
                    return newSet;
                }
                return (Set<String>) value;
            }
        }
        throw new IllegalStateException("Unable to locate the permanent alias type names set in ReadOptionsBuilder");
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the (possibly lazily‑initialised) static set that stores the permanent alias type names.
        Set<String> aliasSet = getPermanentAliasSet();

        // Ensure a clean state – this prevents interference from other tests that might have run earlier.
        aliasSet.clear();

        // Populate the set with two entries: one that matches the pattern and one that does not.
        aliasSet.add("com.example.Foo");
        aliasSet.add("org.other.Bar");

        // Verify the initial state.
        assertTrue("Setup failure – expected alias missing", aliasSet.contains("com.example.Foo"));
        assertTrue("Setup failure – expected alias missing", aliasSet.contains("org.other.Bar"));

        // Invoke the method under test – it should remove any entry matching the wildcard pattern.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // The matching entry must be gone, the non‑matching entry must remain.
        assertFalse("Alias matching the pattern should have been removed", aliasSet.contains("com.example.Foo"));
        assertTrue("Alias not matching the pattern must remain", aliasSet.contains("org.other.Bar"));
    }
}
