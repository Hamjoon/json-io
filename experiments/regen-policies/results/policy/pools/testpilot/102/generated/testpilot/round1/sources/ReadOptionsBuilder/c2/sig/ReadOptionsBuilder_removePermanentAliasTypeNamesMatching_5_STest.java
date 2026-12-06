package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        try {
            // Access the private static Set that holds the permanent alias type names
            Field field = ReadOptionsBuilder.class.getDeclaredField("permanentAliasTypeNames");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<String> aliasSet = (Set<String>) field.get(null);

            // Ensure a clean start
            aliasSet.clear();

            // Populate the set with known values
            aliasSet.add("com.example.Foo");
            aliasSet.add("com.example.Bar");
            aliasSet.add("org.test.Baz");

            // Verify initial state
            assertEquals(3, aliasSet.size());
            assertTrue(aliasSet.contains("com.example.Foo"));
            assertTrue(aliasSet.contains("com.example.Bar"));
            assertTrue(aliasSet.contains("org.test.Baz"));

            // Remove entries matching the pattern for com.example.* classes
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

            // After removal, only the non‑matching entry should remain
            assertEquals(1, aliasSet.size());
            assertTrue(aliasSet.contains("org.test.Baz"));
            assertFalse(aliasSet.contains("com.example.Foo"));
            assertFalse(aliasSet.contains("com.example.Bar"));

            // Attempt to remove with a pattern that matches nothing
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("nonexistent\\.Class.*");

            // The set should be unchanged
            assertEquals(1, aliasSet.size());
            assertTrue(aliasSet.contains("org.test.Baz"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed: " + e);
        }
    }
}
