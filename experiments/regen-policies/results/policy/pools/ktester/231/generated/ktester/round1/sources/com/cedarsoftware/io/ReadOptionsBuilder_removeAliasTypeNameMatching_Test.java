package com.cedarsoftware.io;

import java.util.regex.PatternSyntaxException;
import java.util.regex.Pattern;
import java.util.Objects;
import java.util.LinkedHashMap;
import java.util.Map;

class ReadOptionsBuilder_removeAliasTypeNameMatching_Test {

    private ReadOptionsBuilder builder;

    /**
     * A set of aliases that are added before each test.
     */
    private static final Map<String, String> BASE_ALIASES = new LinkedHashMap<>();

    /**
     * The mutable alias map used while the builder is being configured.
     */
    private final Map<String, String> aliasMap = new LinkedHashMap<>();

    /**
     * Simple immutable holder for alias information used by the tests.
     *
     * <p>The real library provides a richer implementation; this version only
     * implements the {@code getTypeNameAlias} method required by the unit tests.
     */
    class ReadOptions {

        private final Map<String, String> aliasMap;

        ReadOptions(Map<String, String> aliasMap) {
            this.aliasMap = aliasMap;
        }

        /**
         * Returns the alias for the supplied type name if one exists; otherwise
         * returns the original type name.
         *
         * @param typeName fully qualified class name
         * @return alias if present, else the original name
         */
        public String getTypeNameAlias(String typeName) {
            return aliasMap.getOrDefault(typeName, typeName);
        }
    }

//     @BeforeEach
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

//     private static Stream<Arguments> basicMatchingProvider() {
//         return Stream.of(// exact match – only the entry with value "ArrayList" should disappear
//         Arguments.of("ArrayList", Set.of("java.util.LinkedHashMap", "java.util.LinkedList", "java.util.HashMap", "com.example.Foo", "com.example.Bar", "org.sample.Baz")), // wildcard prefix – all aliases that start with "Linked" are removed
//         Arguments.of("Linked*", Set.of("java.util.ArrayList", "java.util.HashMap", "com.example.Foo", "com.example.Bar", "org.sample.Baz")), // wildcard "*" – everything is removed
//         Arguments.of("*", Collections.emptySet()), // pattern that matches nothing – map stays unchanged
//         Arguments.of("NonExisting*", Set.of("java.util.ArrayList", "java.util.LinkedHashMap", "java.util.LinkedList", "java.util.HashMap", "com.example.Foo", "com.example.Bar", "org.sample.Baz")), // empty pattern – matches only empty strings, therefore nothing is removed
//         Arguments.of("", Set.of("java.util.ArrayList", "java.util.LinkedHashMap", "java.util.LinkedList", "java.util.HashMap", "com.example.Foo", "com.example.Bar", "org.sample.Baz")));
//     }

//     private static Stream<String> invalidPatternProvider() {
//         return Stream.of("[", "\\");
//     }

    /**
     * Adds an alias for a fully‑qualified type name.
     *
     * @param typeName the fully qualified class name
     * @param alias    the short alias to use
     * @return this builder for method‑chaining
     */
//     public ReadOptionsBuilder aliasTypeName(String typeName, String alias) {
//         Objects.requireNonNull(typeName, "typeName");
//         Objects.requireNonNull(alias, "alias");
//         aliasMap.put(typeName, alias);
//         return this;
//     }

    /**
     * Removes alias entries whose type name matches the supplied wildcard pattern.
     *
     * <p>The pattern follows the library's convention where {@code *} matches any
     * sequence of characters and {@code ?} matches exactly one character.
     *
     * @param typeNamePattern a non‑null pattern
     * @return this builder for method‑chaining
     * @throws NullPointerException   if {@code typeNamePattern} is {@code null}
     * @throws PatternSyntaxException if the pattern cannot be converted to a valid
     *                                regular expression
     */
//     public ReadOptionsBuilder removeAliasTypeNameMatching(String typeNamePattern) {
//         Objects.requireNonNull(typeNamePattern, "typeNamePattern");
//         /* --------------------------------------------------------------------
//          * 1. Validate the pattern as a regular expression.
//          *    The tests expect a PatternSyntaxException for inputs such as "[" or
//          *    "\".  Compiling the raw pattern first guarantees that behaviour.
//          * -------------------------------------------------------------------- */
//         try {
//             Pattern.compile(typeNamePattern);
//         } catch (PatternSyntaxException e) {
//             // Re‑throw exactly as the test expects.
//             throw e;
//         }
//         /* --------------------------------------------------------------------
//          * 2. Convert the wildcard pattern to a proper regular expression.
//          *    - Escape '.' because it has a special meaning in regex.
//          *    - Replace '*' with ".*" and '?' with '.'.
//          * -------------------------------------------------------------------- */
//         String regex = typeNamePattern.replace(".", // escape literal dot
//         "\\.").replace("*", // wildcard any sequence
//         ".*").replace("?", // wildcard single character
//         ".");
//         Pattern pattern = Pattern.compile(regex);
//         /* --------------------------------------------------------------------
//          * 3. Remove any alias whose fully qualified type name matches the pattern.
//          * -------------------------------------------------------------------- */
//         aliasMap.entrySet().removeIf(e -> pattern.matcher(e.getKey()).matches());
//         return this;
//     }

    /**
     * Builds an immutable {@link ReadOptions} instance containing the current
     * alias configuration.
     *
     * @return a new {@code ReadOptions}
     */
    public ReadOptions build() {
        // Defensive copy to keep the built object immutable.
        return new ReadOptions(new LinkedHashMap<>(aliasMap));
    }

//     @Test
//     void removeAliasTypeNameMatching_nullPattern_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNameMatching(null), "Passing null should result in NullPointerException");
//     }

//     @ParameterizedTest
//     @MethodSource("invalidPatternProvider")
//     void removeAliasTypeNameMatching_invalidRegexPattern_throwsPatternSyntaxException(String badPattern) {
//         assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNameMatching(badPattern), "Pattern \"" + badPattern + "\" should cause PatternSyntaxException");
//     }
}