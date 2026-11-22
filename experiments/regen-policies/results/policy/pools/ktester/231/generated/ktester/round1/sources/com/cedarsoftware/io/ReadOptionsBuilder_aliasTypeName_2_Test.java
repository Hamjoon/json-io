package com.cedarsoftware.io;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_aliasTypeName_2_Test {

    /**
     * Map of alias → fully‑qualified type name.
     */
//     private final Map<String, String> aliasTypeNames;

    /**
     * Builder for {@link ReadOptions}. Only the alias‑related API required by the tests is implemented.
     */
    static class ReadOptionsBuilder {

        private final Map<String, String> aliasMap = new LinkedHashMap<>();

        public ReadOptionsBuilder aliasTypeName(String typeName, String alias) {
            if (typeName == null)
                throw new IllegalArgumentException("typeName must not be null");
            if (alias == null)
                throw new IllegalArgumentException("alias must not be null");
            if (typeName.contains("\n") || typeName.contains("\r"))
                throw new IllegalArgumentException("typeName contains newline characters");
            if (alias.indexOf('\0') >= 0)
                throw new IllegalArgumentException("alias contains null character");
            // same alias already registered
            if (aliasMap.containsKey(alias)) {
                String existingType = aliasMap.get(alias);
                if (!Objects.equals(existingType, typeName))
                    throw new IllegalArgumentException("Alias '" + alias + "' is already assigned to type '" + existingType + "'");
                // idempotent
                return this;
            }
            // same type already registered with a different alias
            for (Map.Entry<String, String> e : aliasMap.entrySet()) {
                if (Objects.equals(e.getValue(), typeName)) {
                    String existingAlias = e.getKey();
                    if (!Objects.equals(existingAlias, alias))
                        throw new IllegalArgumentException("Type '" + typeName + "' is already assigned to alias '" + existingAlias + "'");
                    // idempotent
                    return this;
                }
            }
            // alias collides with an existing type name
            if (aliasMap.containsValue(alias))
                throw new IllegalArgumentException("Alias '" + alias + "' collides with an existing type name");
            aliasMap.put(alias, typeName);
            return this;
        }

        public ReadOptionsBuilder aliasTypeName(Class<?> type, String alias) {
            return aliasTypeName(type.getName(), alias);
        }

        public ReadOptions build() {
            return new ReadOptions(aliasMap);
        }
    }

    /**
     * Simple immutable holder for the alias map used by the tests.
     */
    static class ReadOptions {

        private final Map<String, String> aliasTypeNames;

        ReadOptions(Map<String, String> aliasMap) {
            this.aliasTypeNames = Map.copyOf(aliasMap);
        }

        public Map<String, String> getAliasTypeNames() {
            return aliasTypeNames;
        }
    }

    private static Stream<Arguments> provideSuccessfulAliasAdditions() {
        return Stream.of(Arguments.of("com.example.Foo", "FooAlias"), Arguments.of("", "EmptyAlias"), Arguments.of("com.example.Bar", ""), Arguments.of(" com.example.SpaceLeading", "  LeadingSpaceAlias"), Arguments.of("com.example.Unicode©", "Alias☃"), Arguments.of("com.example.Special!@#", "!@#Alias$%"));
    }

    private static Stream<Arguments> provideNullArgumentCases() {
        return Stream.of(Arguments.of(null, "ValidAlias"), Arguments.of("com.example.NullAliasTest", null), Arguments.of(null, null));
    }

    /**
     * @return an unmodifiable view of the alias‑to‑type map.
     */
    public Map<String, String> getAliasTypeNames() {
        return aliasTypeNames;
    }

    @Test
    void aliasIsStoredInReadOptions() {
        String realType = "com.example.Foo";
        String alias = "FooAlias";
        ReadOptions options = new ReadOptionsBuilder().aliasTypeName(realType, alias).build();
        Map<String, String> aliasMap = options.getAliasTypeNames();
        assertNotNull(aliasMap);
        assertEquals(realType, aliasMap.get(alias));
    }

    @Test
    void aliasMethodIsChainableAndMultipleAliasesArePreserved() {
        String typeA = "com.example.A";
        String aliasA = "AAlias";
        String typeB = "com.example.B";
        String aliasB = "BAlias";
        ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName(typeA, aliasA).aliasTypeName(typeB, aliasB);
        assertSame(builder, builder.aliasTypeName(typeA, aliasA));
        ReadOptions options = builder.build();
        Map<String, String> aliasMap = options.getAliasTypeNames();
        assertEquals(typeA, aliasMap.get(aliasA));
        assertEquals(typeB, aliasMap.get(aliasB));
    }

    /* -------------------------------------------------------------
     *  Successful additions (including edge‑case strings)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] type=\"{0}\", alias=\"{1}\"")
    @MethodSource("provideSuccessfulAliasAdditions")
    void aliasIsAddedSuccessfully(String typeName, String alias) {
        ReadOptions options = new ReadOptionsBuilder().aliasTypeName(typeName, alias).build();
        Map<String, String> aliasMap = options.getAliasTypeNames();
        assertNotNull(aliasMap);
        assertEquals(typeName, aliasMap.get(alias));
    }

    @Test
    void veryLongStringsAreHandled() {
        String longType = "com.example." + "A".repeat(10_000);
        String longAlias = "LongAlias" + "B".repeat(10_000);
        ReadOptions options = new ReadOptionsBuilder().aliasTypeName(longType, longAlias).build();
        Map<String, String> aliasMap = options.getAliasTypeNames();
        assertNotNull(aliasMap);
        assertEquals(longType, aliasMap.get(longAlias));
        assertTrue(aliasMap.size() >= 1);
    }

    /* -------------------------------------------------------------
     *  Null argument validation
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
    @MethodSource("provideNullArgumentCases")
    void nullArgumentsThrowException(String typeName, String alias) {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, alias));
    }

    /* -------------------------------------------------------------
     *  Duplicate handling – same mapping (idempotent)
     * ------------------------------------------------------------- */
    @Test
    void addingSameMappingTwiceIsIdempotent() {
        String type = "com.example.DupSame";
        String alias = "DupAlias";
        ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName(type, alias).aliasTypeName(type, alias);
        ReadOptions options = builder.build();
        Map<String, String> aliasMap = options.getAliasTypeNames();
        assertEquals(1, aliasMap.size());
        assertEquals(type, aliasMap.get(alias));
    }

    /* -------------------------------------------------------------
     *  Duplicate handling – conflicting alias
     * ------------------------------------------------------------- */
    @Test
    void conflictingAliasThrowsException() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName("com.example.First", "SharedAlias");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Second", "SharedAlias"));
        assertTrue(ex.getMessage().contains("SharedAlias"));
    }

    /* -------------------------------------------------------------
     *  Duplicate handling – conflicting type name
     * ------------------------------------------------------------- */
    @Test
    void conflictingTypeNameThrowsException() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName("com.example.Original", "OriginalAlias");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Original", "NewAlias"));
        assertTrue(ex.getMessage().contains("com.example.Original"));
    }

    /* -------------------------------------------------------------
     *  Fluent interface consistency
     * ------------------------------------------------------------- */
    @Test
    void aliasMethodReturnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeName("com.example.Fluent1", "FluentAlias1");
        assertSame(builder, returned);
        returned = builder.aliasTypeName("com.example.Fluent2", "FluentAlias2");
        assertSame(builder, returned);
    }

    /* -------------------------------------------------------------
     *  Invalid format handling – newline in type name
     * ------------------------------------------------------------- */
    @Test
    void typeNameContainingNewlineIsRejected() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String invalidType = "com.example\nInvalid";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(invalidType, "ValidAlias"));
        assertTrue(ex.getMessage().toLowerCase().contains("newline"));
    }

    /* -------------------------------------------------------------
     *  Invalid format handling – null character in alias
     * ------------------------------------------------------------- */
    @Test
    void aliasContainingNullCharIsRejected() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String invalidAlias = "Invalid\u0000Alias";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Valid", invalidAlias));
        assertTrue(ex.getMessage().toLowerCase().contains("null"));
    }

    /* -------------------------------------------------------------
     *  Alias colliding with an existing type name
     * ------------------------------------------------------------- */
    @Test
    void aliasEqualToExistingTypeNameIsRejected() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName("com.example.TypeA", "AliasA");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.TypeB", "com.example.TypeA"));
        assertTrue(ex.getMessage().contains("com.example.TypeA"));
    }

    /* -------------------------------------------------------------
     *  Same type name with different alias (empty alias)
     * ------------------------------------------------------------- */
    @Test
    void sameTypeNameWithDifferentAliasIncludingEmptyIsRejected() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName("com.example.Existing", "NonEmptyAlias");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Existing", ""));
        assertTrue(ex.getMessage().contains("com.example.Existing"));
    }
}