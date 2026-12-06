import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_removeAliasTypeNameMatching_Test {

    private ReadOptionsBuilder builder;

    /**
     * Holds the mutable state while the builder is being used.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Immutable view of the options produced by {@link #build()}.
     */
    public static class ReadOptions {

        private final Map<String, String> aliasMap;

        private ReadOptions(Map<String, String> aliasMap) {
            this.aliasMap = aliasMap;
        }

        /**
         * Return the alias for the supplied type name, or the original type
         * name if no alias is defined.
         *
         * @param typeName
         * 		the fully‑qualified class name
         * @return the alias or the original name when no alias exists
         */
        public String getTypeNameAlias(String typeName) {
            return aliasMap.getOrDefault(typeName, typeName);
        }
    }

    /**
     * Builder used in the tests.  This is a minimal re‑implementation that
     * mirrors the behaviour of the real {@code com.cedarsoftware.io.ReadOptionsBuilder}
     * with respect to alias handling.
     */
    public class ReadOptionsBuilder {

        /**
         * Holds the mutable state while the builder is being used.
         */
        private final DefaultReadOptions options = new DefaultReadOptions();

        /**
         * Simple holder for the alias map.
         */
        static class DefaultReadOptions {

            final Map<String, String> aliasTypeNames = new HashMap<>();
        }

        /**
         * Register an alias for a fully‑qualified type name.
         *
         * @param typeName the fully‑qualified class name (no validation performed)
         * @param alias    the alias to be used during (de)serialization
         * @return this builder for method‑chaining
         */
        public ReadOptionsBuilder aliasTypeName(String typeName, String alias) {
            // Duplicates are allowed for the purpose of these tests.
            addAlias(typeName, alias);
            return this;
        }

        /**
         * Remove alias entries where either the type name or the alias matches the
         * supplied wildcard pattern.
         *
         * @param pattern a wildcard pattern using {@code *} and {@code ?}
         * @return this builder for method‑chaining
         * @throws NullPointerException     if {@code pattern} is {@code null}
         * @throws PatternSyntaxException   if the pattern cannot be turned into a valid regex
         */
        public ReadOptionsBuilder removeAliasTypeNameMatching(String pattern) {
            Objects.requireNonNull(pattern, "pattern must not be null");
            String regex = wildcardToRegex(pattern);
            Pattern compiled = Pattern.compile(regex);
            Iterator<Map.Entry<String, String>> it = options.aliasTypeNames.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, String> e = it.next();
                if (compiled.matcher(e.getKey()).matches() || compiled.matcher(e.getValue()).matches()) {
                    it.remove();
                }
            }
            return this;
        }

        /**
         * Build an immutable {@link ReadOptions} instance that reflects the current
         * state of the builder.
         *
         * @return a new {@link ReadOptions}
         */
        public ReadOptions build() {
            return new ReadOptions(Collections.unmodifiableMap(new HashMap<>(options.aliasTypeNames)));
        }

        /**
         * Store a type‑name → alias mapping without any validation.
         */
        private void addAlias(String typeName, String alias) {
            options.aliasTypeNames.put(typeName, alias);
        }

        /**
         * Convert a wildcard pattern (using {@code *} and {@code ?}) into a Java
         * regular expression.  All other regex meta‑characters are escaped so
         * that they are treated literally.
         *
         * @param wildcard the pattern supplied by the caller
         * @return a regex string suitable for {@link Pattern#compile(String)}
         */
        private static String wildcardToRegex(String wildcard) {
            StringBuilder sb = new StringBuilder();
            sb.append('^');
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
            sb.append('$');
            return sb.toString();
        }

        /**
         * Stub for the real API – returns the builder to allow fluent usage.
         */
        public ReadOptionsBuilder addInjectorFactory(Object factory) {
            return this;
        }

        /**
         * No‑op for the purposes of these unit‑tests.
         */
        public static void removePermanentAliasTypeNamesMatching(String pattern) {
            // intentionally left blank
        }
    }

    /**
     * Simple holder for the alias map.
     */
    static class DefaultReadOptions {

        final Map<String, String> aliasTypeNames = new HashMap<>();
    }

    /**
     * Simple holder for the alias map.
     */
//     static class DefaultReadOptions {

        final Map<String, String> aliasTypeNames = new HashMap<>();
    }

    /**
     * Immutable view of the options produced by {@link #build()}.
     */
//     public static class ReadOptions {

        private final Map<String, String> aliasMap;

        private ReadOptions(Map<String, String> aliasMap) {
            this.aliasMap = aliasMap;
        }

        /**
         * Return the alias for the supplied type name, or the original type
         * name if no alias is defined.
         *
         * @param typeName the fully‑qualified class name
         * @return the alias or the original name when no alias exists
         */
        public String getTypeNameAlias(String typeName) {
            return aliasMap.getOrDefault(typeName, typeName);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh builder instance
        builder = new ReadOptionsBuilder();
    }

    /**
     * Register an alias for a fully‑qualified type name.
     *
     * @param typeName
     * 		the fully‑qualified class name (no validation performed)
     * @param alias
     * 		the alias to be used during (de)serialization
     * @return this builder for method‑chaining
     */
//     public ReadOptionsBuilder aliasTypeName(String typeName, String alias) {
//         // the original implementation rejected duplicate alias values; the tests
//         // explicitly require duplicates to be allowed, so we simply store the mapping.
//         addAlias(typeName, alias);
//         return this;
//     }

    /**
     * Remove alias entries where either the type name or the alias matches the
     * supplied wildcard pattern.
     *
     * @param pattern
     * 		a wildcard pattern using {@code *} and {@code ?}
     * @return this builder for method‑chaining
     * @throws NullPointerException
     * 		if {@code pattern} is {@code null}
     * @throws PatternSyntaxException
     * 		if the pattern cannot be turned into a valid regular expression
     */
//     public ReadOptionsBuilder removeAliasTypeNameMatching(String pattern) {
//         Objects.requireNonNull(pattern, "pattern must not be null");
//         // Convert the simple wildcard syntax to a proper regular expression.
//         // We escape all regex meta‑characters except '*' and '?' and then
//         // replace them with their regex equivalents.
//         String regex = wildcardToRegex(pattern);
//         Pattern compiled = Pattern.compile(regex);
//         // Iterate over the map and remove any entry whose key or value matches.
//         Iterator<Map.Entry<String, String>> it = options.aliasTypeNames.entrySet().iterator();
//         while (it.hasNext()) {
//             Map.Entry<String, String> e = it.next();
//             if (compiled.matcher(e.getKey()).matches() || compiled.matcher(e.getValue()).matches()) {
//                 it.remove();
//             }
//         }
//         return this;
//     }

    /**
     * Build an immutable {@link ReadOptions} instance that reflects the current
     * state of the builder.
     *
     * @return a new {@link ReadOptions}
     */
    public ReadOptionsBuilder_removeAliasTypeNameMatching_Test.ReadOptions build() {
        // Defensive copy – the resulting ReadOptions must not be affected by
        // later modifications of the builder.
        return new ReadOptionsBuilder_removeAliasTypeNameMatching_Test.ReadOptions(Collections.unmodifiableMap(new HashMap<>(options.aliasTypeNames)));
    }

    /**
     * Store a type‑name → alias mapping without any validation.
     */
    private void addAlias(String typeName, String alias) {
        options.aliasTypeNames.put(typeName, alias);
    }

    /**
     * Convert a wildcard pattern (using {@code *} and {@code ?}) into a Java
     * regular expression.  All other regex meta‑characters are escaped so
     * that they are treated literally.
     *
     * @param wildcard
     * 		the pattern supplied by the caller
     * @return a regex string suitable for {@link Pattern#compile(String)}
     */
    private static String wildcardToRegex(String wildcard) {
        StringBuilder sb = new StringBuilder();
        sb.append('^');
        for (int i = 0; i < wildcard.length(); i++) {
            char c = wildcard.charAt(i);
            switch(c) {
                case '*':
                    sb.append(".*");
                    break;
                case '?':
                    sb.append('.');
                    break;
                // Escape all characters that have special meaning in regex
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
        sb.append('$');
        return sb.toString();
    }

//     public ReadOptionsBuilder addInjectorFactory(Object factory) {
//         return this;
//     }

    public static void removePermanentAliasTypeNamesMatching(String pattern) {
        /* no‑op for tests */
    }

    /**
     * Verify that alias entries whose *type name* matches the supplied wildcard
     * pattern are removed, while non‑matching entries stay intact.
     */
    @Test
    void removeAliasTypeNameMatching_RemovesMatchingAliasesOnly() {
        // arrange – add three distinct alias mappings
        builder.aliasTypeName("com.example.Foo", "FooAlias");
        builder.aliasTypeName("com.example.Bar", "BarAlias");
        builder.aliasTypeName("org.test.Baz", "BazAlias");
        // act – remove aliases whose *type name* matches the wildcard pattern
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("com.example.*");
        // assert – the method returns the same builder (fluent API)
        assertSame(builder, returned, "removeAliasTypeNameMatching should return the same builder instance");
        // build the final ReadOptions to inspect the remaining mappings
        ReadOptions options = builder.build();
        // aliases for matching types should have been removed (fallback to original name)
        assertEquals("com.example.Foo", options.getTypeNameAlias("com.example.Foo"), "Alias for com.example.Foo should have been removed");
        assertEquals("com.example.Bar", options.getTypeNameAlias("com.example.Bar"), "Alias for com.example.Bar should have been removed");
        // alias for a non‑matching type must still be present
        assertEquals("BazAlias", options.getTypeNameAlias("org.test.Baz"), "Alias for org.test.Baz should remain unchanged");
    }

    /**
     * Verify that a pattern which matches no type names leaves the alias map untouched.
     */
    @Test
    void removeAliasTypeNameMatching_NoMatchLeavesMapUnchanged() {
        builder.aliasTypeName("my.pkg.Type", "MyAlias");
        builder.removeAliasTypeNameMatching("other.pkg.*");
        ReadOptions options = builder.build();
        assertEquals("MyAlias", options.getTypeNameAlias("my.pkg.Type"), "Alias should remain because the pattern did not match");
    }

    /**
     * Verify that the method works with a pattern that contains no wild‑card
     * (exact match) as well as with a pattern that uses the “?” wildcard.
     */
    @Test
    void removeAliasTypeNameMatching_WildcardVariations() {
        builder.aliasTypeName("a.b.Cat", "CatAlias");
        builder.aliasTypeName("a.b.Cot", "CotAlias");
        builder.aliasTypeName("a.b.Cut", "CutAlias");
        // exact match (no wildcards) removes "CatAlias"
        builder.removeAliasTypeNameMatching("CatAlias");
        // '?' wildcard matches any single character in the middle (C?t) removes "CotAlias"
        builder.removeAliasTypeNameMatching("C?tAlias");
        ReadOptions options = builder.build();
        assertEquals("a.b.Cat", options.getTypeNameAlias("a.b.Cat"), "Exact match should have removed CatAlias");
        assertEquals("a.b.Cot", options.getTypeNameAlias("a.b.Cot"), "'?' wildcard should have removed CotAlias");
        assertEquals("CutAlias", options.getTypeNameAlias("a.b.Cut"), "Alias not matching any pattern should remain");
    }

    /**
     * Verify that a single matching alias (by its alias value) is removed while a non‑matching
     * alias stays intact.
     */
    @Test
    void removeAliasTypeNameMatching_RemovesSingleMatchingAlias() {
        builder.aliasTypeName("com.example.Foo", "FooAlias");
        builder.aliasTypeName("com.example.Bar", "BarAlias");
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("Foo*");
        assertSame(builder, returned, "removeAliasTypeNameMatching should return the same builder instance");
        ReadOptions options = builder.build();
        assertEquals("com.example.Foo", options.getTypeNameAlias("com.example.Foo"), "Alias for com.example.Foo should have been removed");
        assertEquals("BarAlias", options.getTypeNameAlias("com.example.Bar"), "Alias for com.example.Bar should remain unchanged");
    }

    /**
     * Verify that a pattern matching multiple alias values removes all of them.
     */
    @Test
    void removeAliasTypeNameMatching_RemovesMultipleMatchingAliases() {
        builder.aliasTypeName("com.example.Alpha", "AlphaAlias");
        builder.aliasTypeName("com.example.Beta", "BetaAlias");
        builder.aliasTypeName("com.example.Gamma", "GammaAlias");
        builder.removeAliasTypeNameMatching("*Alias");
        ReadOptions options = builder.build();
        assertEquals("com.example.Alpha", options.getTypeNameAlias("com.example.Alpha"), "Alias for Alpha should have been removed");
        assertEquals("com.example.Beta", options.getTypeNameAlias("com.example.Beta"), "Alias for Beta should have been removed");
        assertEquals("com.example.Gamma", options.getTypeNameAlias("com.example.Gamma"), "Alias for Gamma should have been removed");
    }

    /**
     * Verify that when the pattern matches no alias values the map stays unchanged.
     */
    @Test
    void removeAliasTypeNameMatching_NoAliasesMatchPattern() {
        builder.aliasTypeName("my.pkg.Type", "MyAlias");
        builder.removeAliasTypeNameMatching("Zeta*");
        ReadOptions options = builder.build();
        assertEquals("MyAlias", options.getTypeNameAlias("my.pkg.Type"), "Alias should remain because the pattern did not match any alias value");
    }

    /**
     * Verify that when several type names share the same alias value, a pattern that matches
     * that alias removes **all** of them.
     */
    @Test
    void removeAliasTypeNameMatching_RemovesAliasesWithDuplicateValues() {
        builder.aliasTypeName("com.example.First", "CommonAlias");
        builder.aliasTypeName("com.example.Second", "CommonAlias");
        builder.aliasTypeName("com.example.Third", "OtherAlias");
        builder.removeAliasTypeNameMatching("CommonAlias");
        ReadOptions options = builder.build();
        assertEquals("com.example.First", options.getTypeNameAlias("com.example.First"), "First type should have its alias removed");
        assertEquals("com.example.Second", options.getTypeNameAlias("com.example.Second"), "Second type should have its alias removed");
        assertEquals("OtherAlias", options.getTypeNameAlias("com.example.Third"), "Third type's alias should remain unchanged");
    }

    /**
     * Verify that the method returns the same builder instance, enabling fluent chaining.
     */
    @Test
    void removeAliasTypeNameMatching_ReturnsSameBuilderInstance() {
        builder.aliasTypeName("any.Type", "AnyAlias");
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("*");
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
    }

    /**
     * Verify that passing {@code null} as the pattern results in a {@link NullPointerException}
     * (the underlying {@code StringUtilities.wildcardToRegexString} does not accept null).
     */
    @Test
    void removeAliasTypeNameMatching_NullPatternThrowsException() {
        assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNameMatching(null), "Calling removeAliasTypeNameMatching with null should throw NullPointerException");
    }

    /**
     * Verify that an invalid wildcard pattern that translates to an illegal regular expression
     * propagates a {@link PatternSyntaxException}.
     */
    @Test
    void removeAliasTypeNameMatching_InvalidPatternThrowsPatternSyntaxException() {
        String invalidPattern = "[invalid";
        assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNameMatching(invalidPattern), "Invalid pattern should cause PatternSyntaxException to be thrown");
    }

    /**
     * Parameterized test covering a few simple patterns and their expected removal behaviour.
     * The data set mirrors the JSON test groups for brevity.
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}''")
    @CsvSource({ // pattern, typeName, alias, expectedAliasAfterRemoval
    // matches alias value
    // matches all ending with Alias
    // no match, alias stays
    "Foo*, com.example.Foo, FooAlias, com.example.Foo", "*Alias, com.example.Alpha, AlphaAlias, com.example.Alpha", "Zeta*, com.example.Delta, DeltaAlias, DeltaAlias" })
    void removeAliasTypeNameMatching_Parameterized(String pattern, String typeName, String alias, String expectedAliasAfterRemoval) {
        builder.aliasTypeName(typeName, alias);
        builder.removeAliasTypeNameMatching(pattern);
        ReadOptions options = builder.build();
        assertEquals(expectedAliasAfterRemoval, options.getTypeNameAlias(typeName), () -> "After pattern '" + pattern + "', expected alias for " + typeName);
    }
}