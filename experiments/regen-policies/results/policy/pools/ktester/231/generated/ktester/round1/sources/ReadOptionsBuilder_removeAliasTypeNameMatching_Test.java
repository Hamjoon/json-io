package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

class ReadOptionsBuilder_removeAliasTypeNameMatching_Test {

    private ReadOptionsBuilder builder;

    /**
     * A set of aliases that are added before each test.
     */
    private static final Map<String, String> BASE_ALIASES = new LinkedHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // start from a fresh builder for each test
        builder = new ReadOptionsBuilder().aliasTypeName("com.example.Foo", "FooAlias").aliasTypeName("com.example.Bar", "BarAlias");
    }

    /**
     * Returns the alias value for a type after the removal operation, or the original type name
     *  if the alias has been removed.
     */
    private String getAliasOrOriginal(ReadOptions ro, String typeName) {
        return ro.getTypeNameAlias(typeName);
    }

    private static Stream<Arguments> basicMatchingProvider() {
        return Stream.of(// exact match – only the entry with value "ArrayList" should disappear
        Arguments.of("ArrayList", Set.of("java.util.LinkedHashMap", "java.util.LinkedList", "java.util.HashMap", "com.example.Foo", "com.example.Bar", "org.sample.Baz")), // wildcard prefix – all aliases that start with "Linked" are removed
        Arguments.of("Linked*", Set.of("java.util.ArrayList", "java.util.HashMap", "com.example.Foo", "com.example.Bar", "org.sample.Baz")), // pattern that matches nothing – map stays unchanged
        Arguments.of("NonExisting*", Set.of("java.util.ArrayList", "java.util.LinkedHashMap", "java.util.LinkedList", "java.util.HashMap", "com.example.Foo", "com.example.Bar", "org.sample.Baz")), // wildcard "*" – everything is removed
        Arguments.of("*", Collections.emptySet()), // empty pattern – matches only empty strings, therefore nothing is removed
        Arguments.of("", Set.of("java.util.ArrayList", "java.util.LinkedHashMap", "java.util.LinkedList", "java.util.HashMap", "com.example.Foo", "com.example.Bar", "org.sample.Baz")));
    }

    private static Stream<String> invalidPatternProvider() {
        return Stream.of("[", "\\");
    }

    @Test
    void removeAliasTypeNameMatching_removesOnlyMatchingAlias() {
        // Verify both aliases are present before removal
        ReadOptions before = builder.build();
        assertEquals("FooAlias", before.getTypeNameAlias("com.example.Foo"));
        assertEquals("BarAlias", before.getTypeNameAlias("com.example.Bar"));
        // Remove aliases whose type name matches the pattern "com.example.F*"
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("com.example.F*");
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        ReadOptions after = builder.build();
        // The Foo alias should be removed (fallback to the original type name)
        assertEquals("com.example.Foo", after.getTypeNameAlias("com.example.Foo"));
        // The Bar alias should remain unchanged
        assertEquals("BarAlias", after.getTypeNameAlias("com.example.Bar"));
    }

    @Test
    void removeAliasTypeNameMatching_removesAllWhenPatternMatchesAll() {
        // Ensure both aliases are present initially
        ReadOptions before = builder.build();
        assertEquals("FooAlias", before.getTypeNameAlias("com.example.Foo"));
        assertEquals("BarAlias", before.getTypeNameAlias("com.example.Bar"));
        // Use a wildcard that matches any type name
        builder.removeAliasTypeNameMatching("*");
        ReadOptions after = builder.build();
        // Both aliases should be removed
        assertEquals("com.example.Foo", after.getTypeNameAlias("com.example.Foo"));
        assertEquals("com.example.Bar", after.getTypeNameAlias("com.example.Bar"));
    }

    @Test
    void removeAliasTypeNameMatching_doesNotAffectUnrelatedAliases() {
        // Add a third alias that should not be touched by the pattern
        builder.aliasTypeName("org.sample.Baz", "BazAlias");
        ReadOptions before = builder.build();
        assertEquals("BazAlias", before.getTypeNameAlias("org.sample.Baz"));
        // Pattern that only matches the 'Bar' type
        builder.removeAliasTypeNameMatching("com.example.Bar");
        ReadOptions after = builder.build();
        // Foo and Baz should stay, Bar should be removed
        assertEquals("FooAlias", after.getTypeNameAlias("com.example.Foo"));
        assertEquals("com.example.Bar", after.getTypeNameAlias("com.example.Bar"));
        assertEquals("BazAlias", after.getTypeNameAlias("org.sample.Baz"));
    }

    @ParameterizedTest(name = "Pattern \"{0}\" removes aliases not in {1}")
    @MethodSource("basicMatchingProvider")
    void removeAliasTypeNameMatching_basicMatching(String pattern, Set<String> stillAliased) {
        // act
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching(pattern);
        assertSame(builder, returned, "Method should return the same builder for chaining");
        ReadOptions ro = builder.build();
        // assert – every entry that should stay still returns its alias,
        // every other entry falls back to the original type name
        BASE_ALIASES.forEach((type, alias) -> {
            String actual = getAliasOrOriginal(ro, type);
            if (stillAliased.contains(type)) {
                assertEquals(alias, actual, () -> "Alias for " + type + " should remain after pattern \"" + pattern + "\"");
            } else {
                assertEquals(type, actual, () -> "Alias for " + type + " should have been removed by pattern \"" + pattern + "\"");
            }
        });
    }

    @Test
    void removeAliasTypeNameMatching_trailingWildcard() {
        // pattern "*List" should remove aliases ending with "List"
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("*List");
        assertSame(builder, returned);
        ReadOptions ro = builder.build();
        // Expected: ArrayList and LinkedList disappear; others stay
        assertEquals("java.util.ArrayList", ro.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("java.util.LinkedList", ro.getTypeNameAlias("java.util.LinkedList"));
        assertEquals("LinkedHashMap", ro.getTypeNameAlias("java.util.LinkedHashMap"));
        assertEquals("HashMap", ro.getTypeNameAlias("java.util.HashMap"));
        assertEquals("FooAlias", ro.getTypeNameAlias("com.example.Foo"));
        assertEquals("BarAlias", ro.getTypeNameAlias("com.example.Bar"));
        assertEquals("BazAlias", ro.getTypeNameAlias("org.sample.Baz"));
    }

    @Test
    void removeAliasTypeNameMatching_internalWildcard() {
        // pattern "Linked*Map" matches only "LinkedHashMap"
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("Linked*Map");
        assertSame(builder, returned);
        ReadOptions ro = builder.build();
        assertEquals("ArrayList", ro.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("java.util.LinkedHashMap", ro.getTypeNameAlias("java.util.LinkedHashMap"));
        assertEquals("LinkedList", ro.getTypeNameAlias("java.util.LinkedList"));
        assertEquals("HashMap", ro.getTypeNameAlias("java.util.HashMap"));
        assertEquals("FooAlias", ro.getTypeNameAlias("com.example.Foo"));
        assertEquals("BarAlias", ro.getTypeNameAlias("com.example.Bar"));
        assertEquals("BazAlias", ro.getTypeNameAlias("org.sample.Baz"));
    }

    @Test
    void removeAliasTypeNameMatching_caseSensitivity() {
        // lower‑case pattern should not match "ArrayList"
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("arraylist");
        assertSame(builder, returned);
        ReadOptions ro = builder.build();
        // No removal expected
        assertEquals("ArrayList", ro.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("LinkedHashMap", ro.getTypeNameAlias("java.util.LinkedHashMap"));
        assertEquals("LinkedList", ro.getTypeNameAlias("java.util.LinkedList"));
    }

    @Test
    void removeAliasTypeNameMatching_singleCharacterWildcard() {
        // pattern "A?rayList" matches "ArrayList"
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("A?rayList");
        assertSame(builder, returned);
        ReadOptions ro = builder.build();
        assertEquals("java.util.ArrayList", ro.getTypeNameAlias("java.util.ArrayList"));
        // other aliases stay untouched
        assertEquals("LinkedHashMap", ro.getTypeNameAlias("java.util.LinkedHashMap"));
        assertEquals("LinkedList", ro.getTypeNameAlias("java.util.LinkedList"));
    }

    @Test
    void removeAliasTypeNameMatching_nullPattern_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNameMatching(null), "Passing null should result in NullPointerException");
    }

    @Test
    void removeAliasTypeNameMatching_duplicateAliasValues() {
        // add two different type names that share the same alias "Common"
        builder.aliasTypeName("com.example.One", "Common").aliasTypeName("com.example.Two", "Common");
        // verify they are present before removal
        ReadOptions before = builder.build();
        assertEquals("Common", before.getTypeNameAlias("com.example.One"));
        assertEquals("Common", before.getTypeNameAlias("com.example.Two"));
        // remove using the exact alias value
        builder.removeAliasTypeNameMatching("Common");
        ReadOptions after = builder.build();
        // Both entries should have been removed
        assertEquals("com.example.One", after.getTypeNameAlias("com.example.One"));
        assertEquals("com.example.Two", after.getTypeNameAlias("com.example.Two"));
    }

    @Test
    void removeAliasTypeNameMatching_chainedRemovals() {
        // first removal – eliminate all aliases that start with "Linked"
        builder.removeAliasTypeNameMatching("Linked*");
        // second removal – eliminate any remaining alias that ends with "Map"
        builder.removeAliasTypeNameMatching("*Map");
        ReadOptions ro = builder.build();
        // Expected remaining aliases: ArrayList, FooAlias, BarAlias, BazAlias
        assertEquals("ArrayList", ro.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("java.util.LinkedHashMap", ro.getTypeNameAlias("java.util.LinkedHashMap"));
        assertEquals("java.util.LinkedList", ro.getTypeNameAlias("java.util.LinkedList"));
        assertEquals("FooAlias", ro.getTypeNameAlias("com.example.Foo"));
        assertEquals("BarAlias", ro.getTypeNameAlias("com.example.Bar"));
        assertEquals("BazAlias", ro.getTypeNameAlias("org.sample.Baz"));
    }

    @ParameterizedTest
    @MethodSource("invalidPatternProvider")
    void removeAliasTypeNameMatching_invalidRegexPattern_throwsPatternSyntaxException(String badPattern) {
        assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNameMatching(badPattern), "Pattern \"" + badPattern + "\" should cause PatternSyntaxException");
    }
}
