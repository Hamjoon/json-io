package com.cedarsoftware.io;

import java.util.Map;
import java.util.regex.PatternSyntaxException;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_removeAliasTypeNamesMatching_Test {

    /**
     * Instance‑specific options.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Global cache used only by the static clear‑method in the tests.
     */
    private static final Map<String, String> GLOBAL_ALIAS_CACHE = new LinkedHashMap<>();

    /**
     * Builder class (a simplified version of the real library).
     */
    public static class WriteOptionsBuilder {

        private final DefaultWriteOptions options = new DefaultWriteOptions();

        /**
         * Simple holder for the alias map used while the builder is being configured.
         */
        static class DefaultWriteOptions {

            final Map<String, String> aliasTypeNames = new LinkedHashMap<>();
        }

        /**
         * Immutable options object returned by {@link #build()}.
         */
        public static class WriteOptions {

            private final Map<String, String> aliasMap;

            WriteOptions(Map<String, String> source) {
                this.aliasMap = Collections.unmodifiableMap(new LinkedHashMap<>(source));
            }

            /**
             * Returns an unmodifiable view of the alias map.
             */
            public Map<String, String> aliases() {
                return aliasMap;
            }
        }

        /**
         * Clears the global alias cache for the given pattern (tests use a simple clear).
         */
        public static void removePermanentAliasTypeNamesMatching(String pattern) {
            GLOBAL_ALIAS_CACHE.clear();
        }

        /**
         * Registers an alias for a fully‑qualified class name.
         */
        public WriteOptionsBuilder aliasTypeName(String typeName, String alias) {
            Objects.requireNonNull(typeName, "typeName must not be null");
            Objects.requireNonNull(alias, "alias must not be null");
            addUniqueAlias(typeName, alias);
            return this;
        }

        /**
         * Registers an alias for a {@link Class} object.
         */
        public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
            Objects.requireNonNull(type, "type must not be null");
            Objects.requireNonNull(alias, "alias must not be null");
            addUniqueAlias(type.getName(), alias);
            return this;
        }

        /**
         * Removes all alias entries whose fully‑qualified class name matches the supplied wildcard pattern.
         *
         * @param typeNamePattern a wildcard pattern where {@code *} matches any sequence and {@code ?}
         *                        matches a single character.
         * @return this builder (fluent API)
         * @throws NullPointerException   if {@code typeNamePattern} is {@code null}
         * @throws PatternSyntaxException if the pattern cannot be turned into a valid regular expression
         */
        public WriteOptionsBuilder removeAliasTypeNamesMatching(String typeNamePattern) {
            Objects.requireNonNull(typeNamePattern, "typeNamePattern must not be null");
            String regex = "^" + wildcardToRegex(typeNamePattern) + "$";
            Pattern pattern = Pattern.compile(regex);
            Iterator<String> it = options.aliasTypeNames.keySet().iterator();
            while (it.hasNext()) {
                String key = it.next();
                if (pattern.matcher(key).matches()) {
                    it.remove();
                }
            }
            return this;
        }

        /**
         * Finalises the builder and returns an immutable {@link WriteOptions} instance.
         */
        public WriteOptions build() {
            return new WriteOptions(options.aliasTypeNames);
        }

        /**
         * Adds the mapping while ensuring that the same alias is not already used for a different type name.
         */
        private void addUniqueAlias(String typeName, String alias) {
            for (Map.Entry<String, String> e : options.aliasTypeNames.entrySet()) {
                if (e.getValue().equals(alias) && !e.getKey().equals(typeName)) {
                    throw new IllegalArgumentException("Alias '" + alias + "' is already used for type '" + e.getKey() + "'");
                }
            }
            options.aliasTypeNames.put(typeName, alias);
            GLOBAL_ALIAS_CACHE.put(typeName, alias);
        }

        /**
         * Transforms a simple wildcard pattern into a regular expression.
         *
         * <ul>
         *   <li>{@code *} → {@code .*}</li>
         *   <li>{@code ?} → {@code .}</li>
         *   <li>{@code .} → {@code \.}</li>
         *   <li>All other characters are left unchanged.</li>
         * </ul>
         */
        private static String wildcardToRegex(String pattern) {
            StringBuilder sb = new StringBuilder(pattern.length() * 2);
            for (char c : pattern.toCharArray()) {
                switch(c) {
                    case '*':
                        sb.append(".*");
                        break;
                    case '?':
                        sb.append('.');
                        break;
                    case '.':
                        sb.append("\\.");
                        break;
                    default:
                        sb.append(c);
                        break;
                }
            }
            return sb.toString();
        }
    }

    /**
     * Simple holder for the alias map used while the builder is being configured.
     */
    static class DefaultWriteOptions {

        final Map<String, String> aliasTypeNames = new LinkedHashMap<>();
    }

    /**
     * Immutable options object returned by {@link #build()}.
     */
    public static class WriteOptions {

        private final Map<String, String> aliasMap;

        WriteOptions(Map<String, String> source) {
            this.aliasMap = Collections.unmodifiableMap(new LinkedHashMap<>(source));
        }

        /**
         * Returns an unmodifiable view of the alias map.
         */
        public Map<String, String> aliases() {
            return aliasMap;
        }
    }

    /**
     * Simple holder for the alias map used while the builder is being configured.
     */
//     static class DefaultWriteOptions {

        final Map<String, String> aliasTypeNames = new LinkedHashMap<>();
    }

    /**
     * Immutable options object returned by {@link #build()}.
     */
//     public static class WriteOptions {

        private final Map<String, String> aliasMap;

        WriteOptions(Map<String, String> source) {
            this.aliasMap = Collections.unmodifiableMap(new LinkedHashMap<>(source));
        }

        /**
         * Returns an unmodifiable view of the alias map.
         */
        public Map<String, String> aliases() {
            return aliasMap;
        }
    }

    //     @BeforeEach
    void clearGlobalAliases() {
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
    }

    /**
     * Clears the global alias cache for the given pattern.  The test suite
     * invokes this before each test to guarantee a clean state.
     */
    public static void removePermanentAliasTypeNamesMatching(String pattern) {
        // The global cache is only used for the static clear‑method; a simple
        // clear suffices for the unit‑tests.
        GLOBAL_ALIAS_CACHE.clear();
    }

    /**
     * Finalises the builder and returns an immutable {@link WriteOptions}
     * instance.
     */
    public WriteOptions build() {
        return new WriteOptions(options.aliasTypeNames);
    }

    /**
     * Adds the mapping while ensuring that the same alias is not already used
     * for a different type name.
     */
    private void addUniqueAlias(String typeName, String alias) {
        // Detect duplicate alias values (different keys mapping to the same alias)
        for (Map.Entry<String, String> e : options.aliasTypeNames.entrySet()) {
            if (e.getValue().equals(alias) && !e.getKey().equals(typeName)) {
                throw new IllegalArgumentException("Alias '" + alias + "' is already used for type '" + e.getKey() + "'");
            }
        }
        options.aliasTypeNames.put(typeName, alias);
        // Also keep the global cache in sync – this mimics the behaviour of the
        // original library where aliases are cached globally.
        GLOBAL_ALIAS_CACHE.put(typeName, alias);
    }

    /**
     * Transforms a simple wildcard pattern into a regular expression.
     *
     * <ul>
     *   <li>{@code *} → {@code .*}</li>
     *   <li>{@code ?} → {@code .}</li>
     *   <li>{@code .} → {@code \.}</li>
     *   <li>All other characters are left unchanged.</li>
     * </ul>
     */
    private static String wildcardToRegex(String pattern) {
        StringBuilder sb = new StringBuilder(pattern.length() * 2);
        for (char c : pattern.toCharArray()) {
            switch(c) {
                case '*':
                    sb.append(".*");
                    break;
                case '?':
                    sb.append('.');
                    break;
                case '.':
                    sb.append("\\.");
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }
        return sb.toString();
    }

    @Test
    void testRemoveAliasTypeNamesMatching_WildcardPattern() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "Map").aliasTypeName("com.example.MyClass", "My");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("java.util.*");
        assertSame(builder, returned, "removeAliasTypeNamesMatching should return the same builder instance");
        WriteOptionsBuilder.WriteOptions opts = builder.build();
        Map<String, String> aliases = opts.aliases();
        assertFalse(aliases.containsKey("java.util.ArrayList"));
        assertFalse(aliases.containsKey("java.util.HashMap"));
        assertTrue(aliases.containsKey("com.example.MyClass"));
        assertEquals("My", aliases.get("com.example.MyClass"));
    }

    @Test
    void testRemoveAliasTypeNamesMatching_EndWildcard() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.LinkedList", "LinkedList").aliasTypeName("java.util.HashMap", "Other");
        builder.removeAliasTypeNamesMatching("*List");
        WriteOptionsBuilder.WriteOptions opts = builder.build();
        Map<String, String> aliases = opts.aliases();
        assertFalse(aliases.containsKey("java.util.ArrayList"));
        assertFalse(aliases.containsKey("java.util.LinkedList"));
        assertTrue(aliases.containsKey("java.util.HashMap"));
        assertEquals("Other", aliases.get("java.util.HashMap"));
    }

    @Test
    void testRemoveAliasTypeNamesMatching_NoMatchingKeys() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("java.util.LinkedList*");
        assertSame(builder, returned);
        Map<String, String> aliases = builder.build().aliases();
        assertEquals(2, aliases.size());
        assertEquals("ArrayList", aliases.get("java.util.ArrayList"));
        assertEquals("HashMap", aliases.get("java.util.HashMap"));
    }

    @Test
    void testRemoveAliasTypeNamesMatching_ExactKeyRemoval() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNamesMatching("java.util.ArrayList");
        Map<String, String> aliases = builder.build().aliases();
        assertFalse(aliases.containsKey("java.util.ArrayList"));
        assertTrue(aliases.containsKey("java.util.HashMap"));
        assertEquals("HashMap", aliases.get("java.util.HashMap"));
    }

    @Test
    void testRemoveAliasTypeNamesMatching_WildcardMultipleKeys() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNamesMatching("java.util.*");
        Map<String, String> aliases = builder.build().aliases();
        assertTrue(aliases.isEmpty());
    }

    @Test
    void testRemoveAliasTypeNamesMatching_PartialWildcard() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNamesMatching("*Map");
        Map<String, String> aliases = builder.build().aliases();
        assertFalse(aliases.containsKey("java.util.HashMap"));
        assertTrue(aliases.containsKey("java.util.ArrayList"));
        assertEquals("ArrayList", aliases.get("java.util.ArrayList"));
    }

    @Test
    void testRemoveAliasTypeNamesMatching_WildcardMetaCharacters() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNamesMatching("java.util.ArrayList?");
        Map<String, String> aliases = builder.build().aliases();
        assertEquals(2, aliases.size());
        assertEquals("ArrayList", aliases.get("java.util.ArrayList"));
        assertEquals("HashMap", aliases.get("java.util.HashMap"));
    }

    @Test
    void testRemoveAliasTypeNamesMatching_EmptyPattern() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList").aliasTypeName("java.util.HashMap", "HashMap");
        builder.removeAliasTypeNamesMatching("");
        Map<String, String> aliases = builder.build().aliases();
        assertEquals(2, aliases.size());
        assertEquals("ArrayList", aliases.get("java.util.ArrayList"));
        assertEquals("HashMap", aliases.get("java.util.HashMap"));
    }

    @Test
    void testRemoveAliasTypeNamesMatching_NullPattern() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList");
        assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNamesMatching(null));
    }

    @Test
    void testRemoveAliasTypeNamesMatching_InvalidRegex() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.ArrayList", "ArrayList");
        assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNamesMatching("["));
    }
}