package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Find the private static Set that holds the permanent alias type names.
        Field aliasField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())
                    && f.getName().toUpperCase().contains("ALIAS")
                    && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                aliasField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent alias type names set in ReadOptionsBuilder", aliasField);
        aliasField.setAccessible(true);

        // Preserve the original content so we can restore it after the test.
        @SuppressWarnings("unchecked")
        Set<String> original = new HashSet<>((Set<String>) aliasField.get(null));

        try {
            // Prepare a fresh set with known values.
            Set<String> testSet = new HashSet<>();
            testSet.add("com.example.MatchMe");
            testSet.add("com.example.DontMatch");
            aliasField.set(null, testSet);

            // Verify the set is in the expected initial state.
            @SuppressWarnings("unchecked")
            Set<String> current = (Set<String>) aliasField.get(null);
            assertTrue(current.contains("com.example.MatchMe"));
            assertTrue(current.contains("com.example.DontMatch"));

            // Invoke the method under test with a pattern that matches only the first entry.
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(".*MatchMe");

            // After removal, only the non‑matching entry should remain.
            @SuppressWarnings("unchecked")
            Set<String> after = (Set<String>) aliasField.get(null);
            assertFalse("The matching alias should have been removed", after.contains("com.example.MatchMe"));
            assertTrue("The non‑matching alias should remain", after.contains("com.example.DontMatch"));
        } finally {
            // Restore the original set to avoid side‑effects for other tests.
            aliasField.set(null, original);
        }
    }
}
