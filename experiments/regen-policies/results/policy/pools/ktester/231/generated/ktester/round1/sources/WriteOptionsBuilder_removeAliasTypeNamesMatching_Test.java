package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removeAliasTypeNamesMatching_Test {

    /**
     * Clear the global alias cache before every test.
     */
    @BeforeEach
    void clearGlobalAliases() {
        // The static method removes all cached aliases that match the pattern.
        // Using "*" matches every entry, giving us a fresh builder for each test.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
    }

    /**
     * Verify that aliases matching a wildcard pattern are removed and that the
     * builder returns itself (fluent API).
     */
    @Test
    void testRemoveAliasTypeNamesMatching_WildcardPattern() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "Map").aliasTypeName("com.example.MyClass", "My");
        // invoke the method under test
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("java.util.*");
        // fluent API – should be the same instance
        assertSame(builder, returned, "removeAliasTypeNamesMatching should return the same builder instance");
        // build the final options and inspect the alias map
        WriteOptions opts = builder.build();
        Map<String, String> aliases = opts.aliases();
        assertFalse(aliases.containsKey("java.util.ArrayList"), "Alias for java.util.ArrayList should have been removed");
        assertFalse(aliases.containsKey("java.util.HashMap"), "Alias for java.util.HashMap should have been removed");
        assertTrue(aliases.containsKey("com.example.MyClass"), "Alias for com.example.MyClass should remain untouched");
        assertEquals("My", aliases.get("com.example.MyClass"));
    }

    /**
     * Verify that a pattern ending with a wildcard removes only matching keys.
     */
    @Test
    void testRemoveAliasTypeNamesMatching_EndWildcard() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.LinkedList", "LinkedList").aliasTypeName("java.util.HashMap", // a non‑list type
        "Other");
        // remove all alias keys that end with "List"
        builder.removeAliasTypeNamesMatching("*List");
        WriteOptions opts = builder.build();
        Map<String, String> aliases = opts.aliases();
        assertFalse(aliases.containsKey("java.util.ArrayList"), "Alias ending with List should be removed");
        assertFalse(aliases.containsKey("java.util.LinkedList"), "Alias ending with List should be removed");
        assertTrue(aliases.containsKey("java.util.HashMap"), "Alias not matching the pattern should remain");
        assertEquals("Other", aliases.get("java.util.HashMap"));
    }

    /**
     * Pattern does not match any existing alias keys; the alias map should remain unchanged.
     */
    @Test
    void testRemoveAliasTypeNamesMatching_NoMatchingKeys() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        // pattern that matches nothing
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("java.util.LinkedList*");
        assertSame(builder, returned, "Method should return the same builder instance");
        Map<String, String> aliases = builder.build().aliases();
        assertEquals(2, aliases.size(), "Alias map size should remain unchanged");
        assertEquals("ArrayList", aliases.get("java.util.ArrayList"));
        assertEquals("HashMap", aliases.get("java.util.HashMap"));
    }

    /**
     * Exact key removal – only the matching entry should be removed.
     */
    @Test
    void testRemoveAliasTypeNamesMatching_ExactKeyRemoval() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNamesMatching("java.util.ArrayList");
        Map<String, String> aliases = builder.build().aliases();
        assertFalse(aliases.containsKey("java.util.ArrayList"), "Exact match should be removed");
        assertTrue(aliases.containsKey("java.util.HashMap"), "Non‑matching key should stay");
        assertEquals("HashMap", aliases.get("java.util.HashMap"));
    }

    /**
     * Wildcard pattern matching multiple keys – both entries should be removed.
     */
    @Test
    void testRemoveAliasTypeNamesMatching_WildcardMultipleKeys() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNamesMatching("java.util.*");
        Map<String, String> aliases = builder.build().aliases();
        assertTrue(aliases.isEmpty(), "All matching aliases should be removed");
    }

    /**
     * Partial wildcard "*Map" matches only keys ending with "Map".
     */
    @Test
    void testRemoveAliasTypeNamesMatching_PartialWildcard() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNamesMatching("*Map");
        Map<String, String> aliases = builder.build().aliases();
        assertFalse(aliases.containsKey("java.util.HashMap"), "HashMap entry should be removed");
        assertTrue(aliases.containsKey("java.util.ArrayList"), "ArrayList entry should remain");
        assertEquals("ArrayList", aliases.get("java.util.ArrayList"));
    }

    /**
     * The '?' wildcard is converted to '.' in the regex; the pattern does not match any key.
     */
    @Test
    void testRemoveAliasTypeNamesMatching_WildcardMetaCharacters() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        // '?' becomes '.'; "java.util.ArrayList?" does not match any existing key
        builder.removeAliasTypeNamesMatching("java.util.ArrayList?");
        Map<String, String> aliases = builder.build().aliases();
        assertEquals(2, aliases.size(), "No entries should be removed");
        assertEquals("ArrayList", aliases.get("java.util.ArrayList"));
        assertEquals("HashMap", aliases.get("java.util.HashMap"));
    }

    /**
     * Empty pattern translates to a regex that matches only the empty string,
     * therefore no alias keys are removed.
     */
    @Test
    void testRemoveAliasTypeNamesMatching_EmptyPattern() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNamesMatching("");
        Map<String, String> aliases = builder.build().aliases();
        assertEquals(2, aliases.size(), "Empty pattern should not remove any entries");
        assertEquals("ArrayList", aliases.get("java.util.ArrayList"));
        assertEquals("HashMap", aliases.get("java.util.HashMap"));
    }

    /**
     * Passing {@code null} as the pattern should result in a {@link NullPointerException}.
     */
    @Test
    void testRemoveAliasTypeNamesMatching_NullPattern() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList");
        assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNamesMatching(null), "Null pattern should throw NullPointerException");
    }

    /**
     * An invalid pattern that cannot be converted to a valid regex should cause a {@link PatternSyntaxException}.
     */
    @Test
    void testRemoveAliasTypeNamesMatching_InvalidRegex() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList");
        // '[' is not a valid wildcard pattern after conversion (unmatched character class)
        assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNamesMatching("["), "Invalid pattern should throw PatternSyntaxException");
    }
}
