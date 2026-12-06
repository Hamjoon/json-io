package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

class WriteOptionsBuilder_removeAliasTypeNamesMatching_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test so that state does not leak.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the builder reference – helps the GC and makes the intent clear.
        builder = null;
    }

    private static Stream<Arguments> exactMatchRemovalProvider() {
        return Stream.of(Arguments.of("Exact match should remove only the specified key", "com.example.Foo", Map.of("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias"), Map.of("com.example.Bar", "BarAlias")));
    }

    private static Stream<Arguments> wildcardRemovalPrefixProvider() {
        return Stream.of(Arguments.of("Wildcard prefix should remove all keys starting with com.example.", "com.example.*", Map.of("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias", "org.other.Baz", "BazAlias"), Map.of("org.other.Baz", "BazAlias")));
    }

    private static Stream<Arguments> wildcardRemovalSuffixProvider() {
        return Stream.of(Arguments.of("Wildcard suffix should remove keys ending with 'Bar'", "*Bar", Map.of("com.example.Foo", "FooAlias", "com.example.FooBar", "FooBarAlias", "com.example.Bar", "BarAlias"), Map.of("com.example.Foo", "FooAlias")));
    }

    private static Stream<Arguments> noMatchPatternProvider() {
        return Stream.of(Arguments.of("Pattern that matches nothing should leave the map unchanged", "non.existent.*", Map.of("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias", "org.other.Baz", "BazAlias"), Map.of("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias", "org.other.Baz", "BazAlias")));
    }

    private static Stream<Arguments> emptyPatternProvider() {
        return Stream.of(Arguments.of("Empty pattern matches only an empty key – no removal expected", "", Map.of("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias"), Map.of("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias")));
    }

    private static Stream<Arguments> complexWildcardProvider() {
        return Stream.of(Arguments.of("Pattern com.*.Foo* matches two entries; third entry stays", "com.*.Foo*", Map.of("com.example.FooOne", "A", "com.test.FooTwo", "B", "com.example.Bar", "C"), Map.of("com.example.Bar", "C")));
    }

    private static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(Arguments.of("Upper‑case pattern should not match lower‑case keys (regex is case‑sensitive)", "COM.EXAMPLE.FOO", Map.of("com.example.Foo", "Alias"), Map.of("com.example.Foo", "Alias")));
    }

    private static Stream<Arguments> patternMatchesAllProvider() {
        return Stream.of(Arguments.of("Wildcard '*' should remove every alias entry", "*", Map.of("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias", "org.other.Baz", "BazAlias"), Collections.emptyMap()));
    }

    @Test
    void removeAliasTypeNamesMatching_RemovesMatchingKeys() {
        // GIVEN – a builder with several alias entries
        builder.aliasTypeName("com.example.Foo", "FooAlias").aliasTypeName("com.example.Bar", "BarAlias").aliasTypeName("org.other.Baz", "BazAlias");
        // WHEN – we remove all aliases whose type name starts with "com.example."
        builder.removeAliasTypeNamesMatching("com.example.*");
        // THEN – only the matching entries are gone, others remain
        WriteOptions options = builder.build();
        Map<String, String> aliases = options.aliases();
        assertFalse(aliases.containsKey("com.example.Foo"), "Alias for com.example.Foo should have been removed");
        assertFalse(aliases.containsKey("com.example.Bar"), "Alias for com.example.Bar should have been removed");
        assertTrue(aliases.containsKey("org.other.Baz"), "Alias for org.other.Baz should remain untouched");
        assertEquals("BazAlias", aliases.get("org.other.Baz"));
    }

    @Test
    void removeAliasTypeNamesMatching_NoMatchLeavesMapUnchanged() {
        // GIVEN – a builder with a single alias entry
        builder.aliasTypeName("my.pkg.ClassA", "A");
        // Capture the map before removal
        WriteOptions before = builder.build();
        Map<String, String> beforeMap = before.aliases();
        // WHEN – we try to remove aliases that do not exist
        builder.removeAliasTypeNamesMatching("non.existent.*");
        // THEN – the alias map is unchanged
        WriteOptions after = builder.build();
        Map<String, String> afterMap = after.aliases();
        assertEquals(beforeMap, afterMap, "Alias map should be unchanged when pattern matches nothing");
    }

    @Test
    void removeAliasTypeNamesMatching_ReturnsSameBuilderInstance() {
        // GIVEN – a fresh builder
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("*");
        // THEN – the method returns the same builder (fluent API)
        assertSame(builder, returned, "removeAliasTypeNamesMatching should return the same WriteOptionsBuilder instance");
    }

    @ParameterizedTest(name = "[{index}] ExactMatchRemoval – pattern: {1}")
    @MethodSource("exactMatchRemovalProvider")
    void testExactMatchRemoval(String description, String pattern, Map<String, String> initialAliases, Map<String, String> expectedAliases) {
        // GIVEN
        initialAliases.forEach(builder::aliasTypeName);
        // WHEN
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        // THEN
        assertSame(builder, returned, "Method must return the same builder instance (fluent API)");
        WriteOptions options = builder.build();
        assertEquals(expectedAliases, options.aliases(), "Alias map after removal does not match expectation");
    }

    @ParameterizedTest(name = "[{index}] WildcardRemovalPrefix – pattern: {1}")
    @MethodSource("wildcardRemovalPrefixProvider")
    void testWildcardRemovalPrefix(String description, String pattern, Map<String, String> initialAliases, Map<String, String> expectedAliases) {
        initialAliases.forEach(builder::aliasTypeName);
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(expectedAliases, options.aliases());
    }

    @ParameterizedTest(name = "[{index}] WildcardRemovalSuffix – pattern: {1}")
    @MethodSource("wildcardRemovalSuffixProvider")
    void testWildcardRemovalSuffix(String description, String pattern, Map<String, String> initialAliases, Map<String, String> expectedAliases) {
        initialAliases.forEach(builder::aliasTypeName);
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(expectedAliases, options.aliases());
    }

    @ParameterizedTest(name = "[{index}] NoMatchPattern – pattern: {1}")
    @MethodSource("noMatchPatternProvider")
    void testNoMatchPattern(String description, String pattern, Map<String, String> initialAliases, Map<String, String> expectedAliases) {
        initialAliases.forEach(builder::aliasTypeName);
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(expectedAliases, options.aliases());
    }

    @ParameterizedTest(name = "[{index}] EmptyPattern – pattern: \"{1}\"")
    @MethodSource("emptyPatternProvider")
    void testEmptyPattern(String description, String pattern, Map<String, String> initialAliases, Map<String, String> expectedAliases) {
        initialAliases.forEach(builder::aliasTypeName);
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(expectedAliases, options.aliases());
    }

    @ParameterizedTest(name = "[{index}] MultipleMatchesComplexWildcard – pattern: {1}")
    @MethodSource("complexWildcardProvider")
    void testMultipleMatchesComplexWildcard(String description, String pattern, Map<String, String> initialAliases, Map<String, String> expectedAliases) {
        initialAliases.forEach(builder::aliasTypeName);
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(expectedAliases, options.aliases());
    }

    @ParameterizedTest(name = "[{index}] CaseSensitivity – pattern: {1}")
    @MethodSource("caseSensitivityProvider")
    void testCaseSensitivity(String description, String pattern, Map<String, String> initialAliases, Map<String, String> expectedAliases) {
        initialAliases.forEach(builder::aliasTypeName);
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(expectedAliases, options.aliases());
    }

    @ParameterizedTest(name = "[{index}] PatternMatchesAll – pattern: {1}")
    @MethodSource("patternMatchesAllProvider")
    void testPatternMatchesAll(String description, String pattern, Map<String, String> initialAliases, Map<String, String> expectedAliases) {
        initialAliases.forEach(builder::aliasTypeName);
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(expectedAliases, options.aliases(), "All entries should have been removed when pattern matches everything");
    }

    @Test
    void testNullPatternException() {
        // GIVEN – a builder with at least one alias (state does not matter for the exception)
        builder.aliasTypeName("com.example.Foo", "FooAlias");
        // WHEN / THEN – passing null must throw NullPointerException
        assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNamesMatching(null), "Calling removeAliasTypeNamesMatching(null) should throw NullPointerException");
    }

    @Test
    void testInvalidRegexPatternException() {
        // GIVEN – a builder with some aliases
        builder.aliasTypeName("com.example.Foo", "FooAlias").aliasTypeName("com.example.Bar", "BarAlias");
        // The pattern "[" becomes an invalid regex after wildcard conversion.
        assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNamesMatching("["), "Invalid regex pattern should cause PatternSyntaxException");
    }
}
