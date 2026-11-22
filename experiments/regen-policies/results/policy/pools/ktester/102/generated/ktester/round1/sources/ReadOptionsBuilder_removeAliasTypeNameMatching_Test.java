package com.cedarsoftware.io;

import java.util.Map;
import java.util.regex.PatternSyntaxException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Objects;
import java.util.regex.Pattern;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_removeAliasTypeNameMatching_Test {

    private ReadOptionsBuilder builder;

    /**
     * The mutable options object that actually holds the data.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Exposes the internal options for the test suite via reflection.
     */
    private static class DefaultReadOptions {

        /**
         * Map of fully‑qualified type name → alias.
         */
        final Map<String, String> aliasTypeNames = new HashMap<>();

        /**
         * Returns the alias for {@code typeName} if one is registered; otherwise
         * returns {@code typeName} itself (the behaviour expected by the tests).
         */
        public String getTypeNameAlias(String typeName) {
            String alias = aliasTypeNames.get(typeName);
            return alias != null ? alias : typeName;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test and populate it with a few aliases.
        builder = new ReadOptionsBuilder();
        builder.aliasTypeName("java.util.ArrayList", "ArrayList");
        builder.aliasTypeName("java.util.HashMap", "HashMap");
        builder.aliasTypeName("java.lang.String", "String");
    }

    /**
     * Helper that uses reflection to obtain the internal {@code DefaultReadOptions}
     * instance stored inside the builder.
     */
    private Object getOptionsObject(ReadOptionsBuilder b) throws Exception {
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        return optionsField.get(b);
    }

    /**
     * Calls {@code DefaultReadOptions#getTypeNameAlias(String)} via reflection.
     */
    private String getTypeNameAlias(ReadOptionsBuilder b, String typeName) throws Exception {
        Object options = getOptionsObject(b);
        // The method is public on DefaultReadOptions, so we can invoke it directly.
        return (String) options.getClass().getMethod("getTypeNameAlias", String.class).invoke(options, typeName);
    }

    /**
     * Adds an alias for a fully‑qualified class name.
     */
//     public ReadOptionsBuilder aliasTypeName(String typeName, String alias) {
//         Objects.requireNonNull(typeName, "typeName is null");
//         Objects.requireNonNull(alias, "alias is null");
//         addUniqueAlias(typeName, alias);
//         return this;
//     }

    /**
     * Internal helper that checks for duplicate aliases (the same alias used for a
     * different fully‑qualified name).  The original library only logs a warning;
     * for the purpose of the kata we simply ignore the duplicate – the tests only
     * care that the map contains a single entry for a given alias.
     */
    private void addUniqueAlias(String type, String alias) {
        // If the alias is already used for a *different* type we do not replace it.
        for (Map.Entry<String, String> e : options.aliasTypeNames.entrySet()) {
            if (e.getValue().equals(alias) && !e.getKey().equals(type)) {
                // Duplicate alias – keep the first registration (original behaviour).
                return;
            }
        }
        options.aliasTypeNames.put(type, alias);
    }

    /**
     * Remove alias entries where the fully‑qualified class name matches the supplied
     * wildcard pattern.  The pattern uses {@code *} for “any sequence” and {@code ?}
     * for “any single character”.  The match is case‑sensitive.
     *
     * @param typeNamePattern pattern to match class names; must not be {@code null}
     * @return this builder for fluent chaining
     * @throws NullPointerException      if {@code typeNamePattern} is {@code null}
     * @throws PatternSyntaxException    if the generated regular expression is invalid
     */
//     public ReadOptionsBuilder removeAliasTypeNameMatching(String typeNamePattern) {
//         Objects.requireNonNull(typeNamePattern, "typeNamePattern is null");
//         // Convert the simple wildcard pattern to a proper regular expression.
//         // 1. Quote the whole pattern so that all regex meta‑characters are escaped.
//         // 2. Replace the escaped wildcard symbols with their regex equivalents.
//         // 3. Anchor the expression so that it matches the whole type name.
//         String regex = "^" + Pattern.quote(typeNamePattern).replace("\\*", ".*").replace("\\?", ".") + "$";
//         final Pattern pattern;
//         try {
//             pattern = Pattern.compile(regex);
//         } catch (PatternSyntaxException e) {
//             // Propagate exactly as the original API specifies.
//             throw e;
//         }
//         // Remove matching entries safely using an iterator.
//         Iterator<Map.Entry<String, String>> it = options.aliasTypeNames.entrySet().iterator();
//         while (it.hasNext()) {
//             Map.Entry<String, String> entry = it.next();
//             if (pattern.matcher(entry.getKey()).matches()) {
//                 it.remove();
//             }
//         }
//         return this;
//     }

    @Test
    void removeAliasMatchingPatternRemovesOnlyMatchingEntries() throws Exception {
        // Verify initial state via the public API
        assertEquals("ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals("HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        assertEquals("String", getTypeNameAlias(builder, "java.lang.String"));
        // Act: remove aliases whose *type name* matches the wildcard pattern
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("java.util.*");
        // Verify fluent return
        assertSame(builder, returned, "Method should return the same builder instance");
        // The two java.util aliases should be gone; the original type name is returned
        assertEquals("java.util.ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals("java.util.HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        // The java.lang alias should remain unchanged
        assertEquals("String", getTypeNameAlias(builder, "java.lang.String"));
    }

    @Test
    void removeAliasMatchingPatternWhenNoMatchLeavesMapUnchanged() throws Exception {
        // Act: use a pattern that matches nothing
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("non.existing.*");
        // Verify fluent return
        assertSame(builder, returned);
        // All aliases should still be present
        assertEquals("ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals("HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        assertEquals("String", getTypeNameAlias(builder, "java.lang.String"));
    }

    /**
     * Helper that uses reflection to obtain the internal alias map.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getAliasMap(ReadOptionsBuilder b) throws Exception {
        Object options = getOptionsObject(b);
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        return (Map<String, String>) aliasMapField.get(options);
    }

    @Test
    void removeAliasMatchingWildcardStarList_RemovesOnlyArrayList() throws Exception {
        // arrange
        builder.aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        // act
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("*List");
        // assert fluent return
        assertSame(builder, returned, "Method must return the same builder instance");
        // alias for ArrayList should be gone (original name returned)
        assertEquals("java.util.ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        // HashMap alias stays
        assertEquals("HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        // internal map size should be 1
        assertEquals(1, getAliasMap(builder).size());
    }

    @Test
    void removeAliasMatchingWildcardHash_RemovesOnlyHashMap() throws Exception {
        builder.aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNameMatching("Hash*");
        assertEquals("ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals("java.util.HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        assertEquals(1, getAliasMap(builder).size());
    }

    @Test
    void removeAliasPatternMatchesNoAlias_LeavesMapUnchanged() throws Exception {
        builder.aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNameMatching("NonExistingAlias");
        assertEquals("ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals("HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        assertEquals(2, getAliasMap(builder).size());
    }

    @Test
    void removeAliasWildcardStar_RemovesAllAliases() throws Exception {
        builder.aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap").aliasTypeName("java.lang.String", "String");
        builder.removeAliasTypeNameMatching("*");
        // all aliases gone – original type names returned
        assertEquals("java.util.ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals("java.util.HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        assertEquals("java.lang.String", getTypeNameAlias(builder, "java.lang.String"));
        assertTrue(getAliasMap(builder).isEmpty());
    }

    @Test
    void removeAliasPatternWithQuestionMark_RemovesMatchingAlias() throws Exception {
        builder.aliasTypeName("com.example.MyXClass", "MyXClass").aliasTypeName("com.example.Other", "Other");
        builder.removeAliasTypeNameMatching("My?Class");
        assertEquals("com.example.MyXClass", getTypeNameAlias(builder, "com.example.MyXClass"));
        assertEquals("Other", getTypeNameAlias(builder, "com.example.Other"));
        assertEquals(1, getAliasMap(builder).size());
    }

    @Test
    void removeAliasPatternWithDot_EscapesRegexMetaCharacter() throws Exception {
        builder.aliasTypeName("com.example.MyClass", "My.Class").aliasTypeName("com.example.Other", "Other");
        builder.removeAliasTypeNameMatching("My.Class");
        assertEquals("com.example.MyClass", getTypeNameAlias(builder, "com.example.MyClass"));
        assertEquals("Other", getTypeNameAlias(builder, "com.example.Other"));
        assertEquals(1, getAliasMap(builder).size());
    }

    @Test
    void removeAliasNullPattern_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNameMatching(null));
    }

    @Test
    void removeAliasInvalidRegexPattern_ThrowsPatternSyntaxException() {
        // The wildcard conversion will keep the '[' which makes the regex invalid.
        assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNameMatching("[UnclosedBracket"));
    }

    @Test
    void removeAliasCaseSensitive_NoRemovalWhenCaseDiffers() throws Exception {
        builder.aliasTypeName("java.util.HashMap", "HashMap");
        // lower‑case pattern
        builder.removeAliasTypeNameMatching("hashmap");
        assertEquals("HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        assertEquals(1, getAliasMap(builder).size());
    }

    @Test
    void removeAliasEmptyPattern_NoRemoval() throws Exception {
        builder.aliasTypeName("java.util.ArrayList", "ArrayList");
        builder.removeAliasTypeNameMatching("");
        assertEquals("ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals(1, getAliasMap(builder).size());
    }

    @Test
    void removeAliasPatternMatchesKeyNotValue_MapUnchanged() throws Exception {
        builder.aliasTypeName("java.util.ArrayList", "ArrayList");
        builder.removeAliasTypeNameMatching("java.util.*");
        // alias value unchanged
        assertEquals("ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals(1, getAliasMap(builder).size());
    }

    @Test
    void removeAliasMultipleMatches_StarMapStar_RemovesBothMapAliases() throws Exception {
        builder.aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap").aliasTypeName("java.util.LinkedHashMap", "LinkedHashMap");
        builder.removeAliasTypeNameMatching("*Map*");
        // Only the entry whose *type name* does NOT contain "Map" (ArrayList) should stay.
        assertEquals("ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals("java.util.HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        assertEquals("java.util.LinkedHashMap", getTypeNameAlias(builder, "java.util.LinkedHashMap"));
        assertEquals(1, getAliasMap(builder).size());
    }

    @Test
    void fluentApiVerification_ReturnsSameInstance() {
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("*");
        assertSame(builder, returned);
    }

    @Test
    void successiveCalls_CumulativeRemoval() throws Exception {
        builder.aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNameMatching("*List");
        assertEquals("java.util.ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals("HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        assertEquals(1, getAliasMap(builder).size());
        builder.removeAliasTypeNameMatching("Hash*");
        assertEquals("java.util.ArrayList", getTypeNameAlias(builder, "java.util.ArrayList"));
        assertEquals("java.util.HashMap", getTypeNameAlias(builder, "java.util.HashMap"));
        assertTrue(getAliasMap(builder).isEmpty());
    }

    @Test
    void emptyAliasMap_NoExceptionAndRemainsEmpty() throws Exception {
        // builder created with no aliases (we clear the map for safety)
        getAliasMap(builder).clear();
        assertTrue(getAliasMap(builder).isEmpty());
        builder.removeAliasTypeNameMatching("*");
        assertTrue(getAliasMap(builder).isEmpty());
    }
}