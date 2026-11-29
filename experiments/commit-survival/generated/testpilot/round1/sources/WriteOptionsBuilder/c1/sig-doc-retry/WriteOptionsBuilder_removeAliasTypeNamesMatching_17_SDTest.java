package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_17_SDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Build a WriteOptionsBuilder and add a few type aliases.
        // The current WriteOptionsBuilder API expects the fully‑qualified class name as a String.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAlias("dateAlias", Date.class.getName())          // java.util.Date
                .addAlias("stringAlias", String.class.getName())      // java.lang.String
                .addAlias("intAlias", Integer.class.getName());       // java.lang.Integer

        // Access the private map that stores the alias → fully‑qualified type name mapping
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Verify that all three aliases are present before removal
        assertEquals(3, aliasMap.size());
        assertTrue(aliasMap.containsKey("dateAlias"));
        assertTrue(aliasMap.containsKey("stringAlias"));
        assertTrue(aliasMap.containsKey("intAlias"));

        // Remove aliases whose type name matches the pattern "java.util.*"
        builder.removeAliasTypeNamesMatching("java.util.*");

        // Re‑read the map after the removal operation
        @SuppressWarnings("unchecked")
        Map<String, String> afterRemoval = (Map<String, String>) aliasField.get(builder);

        // The alias for java.util.Date should be gone; the others must stay
        assertEquals(2, afterRemoval.size());
        assertFalse("Alias for java.util.Date should have been removed", afterRemoval.containsKey("dateAlias"));
        assertTrue("Alias for java.lang.String must remain", afterRemoval.containsKey("stringAlias"));
        assertTrue("Alias for java.lang.Integer must remain", afterRemoval.containsKey("intAlias"));

        // Verify that a pattern that matches nothing leaves the map unchanged
        builder.removeAliasTypeNamesMatching("non.existing.*");
        @SuppressWarnings("unchecked")
        Map<String, String> finalMap = (Map<String, String>) aliasField.get(builder);
        assertEquals(afterRemoval, finalMap);
    }
}
