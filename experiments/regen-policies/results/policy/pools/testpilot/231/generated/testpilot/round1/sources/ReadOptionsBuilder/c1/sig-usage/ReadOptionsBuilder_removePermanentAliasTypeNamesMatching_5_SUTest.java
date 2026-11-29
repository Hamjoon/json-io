package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static field that stores the permanent alias type names.
        Field aliasField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        aliasField.setAccessible(true);

        // Ensure we start with a clean set to avoid cross‑test contamination.
        @SuppressWarnings("unchecked")
        Set<String> aliasSet = (Set<String>) aliasField.get(null);
        if (aliasSet == null) {
            aliasSet = new HashSet<>();
            aliasField.set(null, aliasSet);
        } else {
            aliasSet.clear();
        }

        // Populate the set with two entries: one that matches the pattern and one that does not.
        aliasSet.add("com.example.Foo");
        aliasSet.add("org.other.Bar");

        // Verify the initial state.
        assertTrue(aliasSet.contains("com.example.Foo"));
        assertTrue(aliasSet.contains("org.other.Bar"));

        // Invoke the method under test – it should remove any entry matching the wildcard pattern.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // The matching entry must be gone, the non‑matching entry must remain.
        assertFalse("Alias matching the pattern should have been removed", aliasSet.contains("com.example.Foo"));
        assertTrue("Alias not matching the pattern must remain", aliasSet.contains("org.other.Bar"));
    }
}
