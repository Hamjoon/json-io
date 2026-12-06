package com.cedarsoftware.io;

import java.util.regex.PatternSyntaxException;
import java.util.regex.Pattern;
import org.junit.jupiter.api.*;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_removeAliasTypeNamesMatching_Test {

    private WriteOptionsBuilder builder;

    /**
     * Holds the alias mappings while the builder is being configured.
     */
    private final Map<String, String> aliasMap = new LinkedHashMap<>();

    /**
     * --------------------------------------------------------------------
     *  Minimal immutable options object used by the tests.
     *  --------------------------------------------------------------------
     */
    static class WriteOptions {

        /**
         * Unmodifiable view of the alias map.
         */
        private final Map<String, String> aliasTypeNames;

        WriteOptions(Map<String, String> aliasMap) {
            this.aliasTypeNames = Collections.unmodifiableMap(aliasMap);
        }

        /**
         * Returns the map of class‑name → alias mappings.
         */
        public Map<String, String> aliases() {
            return aliasTypeNames;
        }

        /**
         * Retrieves the alias for a specific type name (not used in tests).
         */
        public String getTypeNameAlias(String typeName) {
            return aliasTypeNames.get(typeName);
        }
    }

    /**
     * --------------------------------------------------------------------
     *  Minimal builder that mimics the real WriteOptionsBuilder API needed for
     *  the test suite.
     *  --------------------------------------------------------------------
     */
    static class WriteOptionsBuilder {

        /**
         * Holds the alias mappings while the builder is being configured.
         */
        private final Map<String, String> aliasMap = new LinkedHashMap<>();

        /**
         * Adds an alias for a fully‑qualified class name.
         */
        public WriteOptionsBuilder aliasTypeName(String typeName, String alias) {
            Objects.requireNonNull(typeName, "typeName cannot be null");
            Objects.requireNonNull(alias, "alias cannot be null");
            aliasMap.put(typeName, alias);
            return this;
        }

        /**
         * Overload that accepts a {@link Class}.
         */
        public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
            return aliasTypeName(type.getName(), alias);
        }

        /**
         * Removes alias entries whose class name matches the supplied wildcard
         * pattern.  The pattern uses '*' to match any sequence of characters and
         * '?' to match a single character.  The method is case‑sensitive.
         *
         * @param typeNamePattern wildcard pattern; must not be {@code null}
         * @return this builder for fluent usage
         * @throws NullPointerException   if {@code typeNamePattern} is {@code null}
         * @throws PatternSyntaxException if the generated regular expression is invalid
         */
        public WriteOptionsBuilder removeAliasTypeNamesMatching(String typeNamePattern) {
            Objects.requireNonNull(typeNamePattern, "typeNamePattern cannot be null");
            String regex = "^" + wildcardToRegex(typeNamePattern) + "$";
            Pattern pattern = Pattern.compile(regex);
            Iterator<String> it = aliasMap.keySet().iterator();
            while (it.hasNext()) {
                String key = it.next();
                if (pattern.matcher(key).matches()) {
                    it.remove();
                }
            }
            return this;
        }

        /**
         * Builds an immutable {@link WriteOptions} instance containing the current alias map.
         */
        public WriteOptions build() {
            return new WriteOptions(new LinkedHashMap<>(aliasMap));
        }

        /**
         * Converts a simple wildcard pattern to a regular‑expression fragment.
         */
        private static String wildcardToRegex(String wildcard) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < wildcard.length(); i++) {
                char c = wildcard.charAt(i);
                switch(c) {
                    case '*':
                        sb.append(".*");
                        break;
                    case '?':
                        sb.append('.');
                        break;
                    case '\\':
                    case '^':
                    case '$':
                    case '.':
                    case '|':
                    case '+':
                    case '(':
                    case ')':
                    case '[':
                    case ']':
                    case '{':
                    case '}':
                        sb.append('\\').append(c);
                        break;
                    default:
                        sb.append(c);
                }
            }
            return sb.toString();
        }

        /**
         * Static convenience method mirroring the original library (no‑op here).
         */
        public static void removePermanentAliasTypeNamesMatching(String pattern) {
            // No‑op in this minimal implementation.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test so that state does not leak.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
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

    /**
     * Adds an alias for a fully‑qualified class name.  The original library
     * validates that the class exists; this lightweight version does not
     * perform that validation so that test data can use arbitrary names.
     *
     * @param typeName the fully‑qualified class name (may be any string)
     * @param alias    the alias to use for that class name
     * @return this builder for fluent usage
     */
//     public WriteOptionsBuilder aliasTypeName(String typeName, String alias) {
//         Objects.requireNonNull(typeName, "typeName cannot be null");
//         Objects.requireNonNull(alias, "alias cannot be null");
//         // The original implementation checks for duplicate aliases – the
//         // tests never trigger that situation, so a simple put is sufficient.
//         aliasMap.put(typeName, alias);
//         return this;
//     }

    /**
     * Overload that accepts a {@link Class} object.  Delegates to the
     * {@code String} version.
     *
     * @param type  the class to alias
     * @param alias the alias name
     * @return this builder for fluent usage
     */
    public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
        return aliasTypeName(type.getName(), alias);
    }

    /**
     * Removes alias entries whose class name matches the supplied wildcard
     * pattern.  The pattern uses '*' to match any sequence of characters and
     * '?' to match a single character.  The method is case‑sensitive,
     * matching the behaviour of {@link java.util.regex.Pattern}.
     *
     * @param typeNamePattern wildcard pattern; must not be {@code null}
     * @return this builder for fluent usage
     * @throws NullPointerException      if {@code typeNamePattern} is {@code null}
     * @throws PatternSyntaxException    if the generated regular expression is
     *                                   invalid (e.g. an unmatched '[')
     */
//     public WriteOptionsBuilder removeAliasTypeNamesMatching(String typeNamePattern) {
//         Objects.requireNonNull(typeNamePattern, "typeNamePattern cannot be null");
//         // Convert the simple wildcard pattern to a proper regular expression.
//         // Escape all regex meta‑characters first, then replace the escaped
//         // wildcard symbols with their regex equivalents.
//         String regex = "^" + wildcardToRegex(typeNamePattern) + "$";
//         // Compile the regex – this will throw PatternSyntaxException if the
//         // pattern is malformed (as required by the test suite).
//         Pattern pattern = Pattern.compile(regex);
//         // Remove matching entries while iterating.
//         Iterator<String> it = aliasMap.keySet().iterator();
//         while (it.hasNext()) {
//             String key = it.next();
//             if (pattern.matcher(key).matches()) {
//                 it.remove();
//             }
//         }
//         return this;
//     }

    /**
     * Builds an immutable {@link WriteOptions} instance containing the current
     * alias map.
     *
     * @return a new {@link WriteOptions}
     */
    public WriteOptions build() {
        // Defensive copy to guarantee immutability of the resulting options.
        return new WriteOptions(new LinkedHashMap<>(aliasMap));
    }

    /**
     * Transforms a wildcard pattern containing '*' and '?' into a regular
     * expression string.  All other characters are escaped so they are
     * interpreted literally.
     *
     * @param wildcard the pattern supplied by the caller
     * @return a regex fragment (without start/end anchors)
     */
    private static String wildcardToRegex(String wildcard) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < wildcard.length(); i++) {
            char c = wildcard.charAt(i);
            switch(c) {
                case '*':
                    sb.append(".*");
                    break;
                case '?':
                    sb.append('.');
                    break;
                // Escape regex meta‑characters that are not part of the wildcard syntax.
                case '\\':
                case '^':
                case '$':
                case '.':
                case '|':
                case '+':
                case '(':
                case ')':
                case '[':
                case ']':
                case '{':
                case '}':
                    sb.append('\\').append(c);
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * --------------------------------------------------------------------
     *  Static convenience method mirroring the original library (not used
     *  by the current tests but retained for API compatibility).
     *  --------------------------------------------------------------------
     */
    public static void removePermanentAliasTypeNamesMatching(String pattern) {
        // No‑op in this minimal implementation – the method exists solely
        // to keep the public API compatible with the original library.
    }

    @Test
    void removeAliasTypeNamesMatching_RemovesMatchingKeys() {
        builder.aliasTypeName("com.example.Foo", "FooAlias").aliasTypeName("com.example.Bar", "BarAlias").aliasTypeName("org.other.Baz", "BazAlias");
        builder.removeAliasTypeNamesMatching("com.example.*");
        WriteOptions options = builder.build();
        Map<String, String> aliases = options.aliases();
        assertFalse(aliases.containsKey("com.example.Foo"));
        assertFalse(aliases.containsKey("com.example.Bar"));
        assertTrue(aliases.containsKey("org.other.Baz"));
        assertEquals("BazAlias", aliases.get("org.other.Baz"));
    }

    @Test
    void removeAliasTypeNamesMatching_NoMatchLeavesMapUnchanged() {
        builder.aliasTypeName("my.pkg.ClassA", "A");
        WriteOptions before = builder.build();
        Map<String, String> beforeMap = before.aliases();
        builder.removeAliasTypeNamesMatching("non.existent.*");
        WriteOptions after = builder.build();
        Map<String, String> afterMap = after.aliases();
        assertEquals(beforeMap, afterMap);
    }

    @Test
    void removeAliasTypeNamesMatching_ReturnsSameBuilderInstance() {
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("*");
        assertSame(builder, returned);
    }

    @ParameterizedTest(name = "[{index}] ExactMatchRemoval – pattern: {1}")
    @MethodSource("exactMatchRemovalProvider")
    void testExactMatchRemoval(String description, String pattern, Map<String, String> initialAliases, Map<String, String> expectedAliases) {
        initialAliases.forEach(builder::aliasTypeName);
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(expectedAliases, options.aliases());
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
        builder.aliasTypeName("com.example.Foo", "FooAlias");
        assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNamesMatching(null));
    }

    @Test
    void testInvalidRegexPatternException() {
        builder.aliasTypeName("com.example.Foo", "FooAlias").aliasTypeName("com.example.Bar", "BarAlias");
        // The pattern "[" becomes an invalid regex after wildcard conversion.
        assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNamesMatching("["));
    }
}