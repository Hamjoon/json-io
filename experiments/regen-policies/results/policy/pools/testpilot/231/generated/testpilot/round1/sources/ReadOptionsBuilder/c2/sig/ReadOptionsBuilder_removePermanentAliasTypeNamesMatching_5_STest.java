package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 */
public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal permanent alias set via reflection.
        Field field = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> aliasSet = (Set<String>) field.get(null);

        // Ensure a clean state for the test.
        aliasSet.clear();

        // Add a couple of permanent alias type names.
        ReadOptionsBuilder.addPermanentAliasTypeNames("com.test.MyClass", "org.example.OtherClass");

        // Verify that both names are present.
        assertTrue("Alias set should contain com.test.MyClass", aliasSet.contains("com.test.MyClass"));
        assertTrue("Alias set should contain org.example.OtherClass", aliasSet.contains("org.example.OtherClass"));
        assertEquals("Alias set should contain exactly 2 entries", 2, aliasSet.size());

        // Remove the alias that matches the given pattern.
        // The pattern is interpreted as a regular expression; using exact match here.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.test\\.MyClass");

        // Verify that the matching alias has been removed and the other remains.
        assertFalse("Alias set should no longer contain com.test.MyClass", aliasSet.contains("com.test.MyClass"));
        assertTrue("Alias set should still contain org.example.OtherClass", aliasSet.contains("org.example.OtherClass"));
        assertEquals("Alias set should contain exactly 1 entry after removal", 1, aliasSet.size());

        // Call the removal method with a pattern that matches nothing and ensure the set is unchanged.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("non.existent.*");
        assertTrue("Alias set should still contain org.example.OtherClass", aliasSet.contains("org.example.OtherClass"));
        assertEquals("Alias set should still contain exactly 1 entry", 1, aliasSet.size());

        // Clean up for any subsequent tests.
        aliasSet.clear();
    }
}
