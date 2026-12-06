package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class WriteOptionsBuilder_aliasTypeName_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        builder = null;
    }

    /**
     * Provides a stream of arguments: {@code Class<?> type}, {@code String alias},
     * and the {@code String expectedResult} that {@link WriteOptions#getTypeNameAlias}
     * should return after the alias is added.
     *
     * The expected result follows the actual implementation of
     * {@code DefaultWriteOptions#getTypeNameAlias}: if the stored alias is {@code null},
     * the method falls back to the original class name.
     */
    private static Stream<Arguments> aliasProvider() {
        return Stream.of(// Basic positive case
        Arguments.of(java.util.ArrayList.class, "ArrayListAlias", "ArrayListAlias"), // Alias is null – implementation returns the original class name
        Arguments.of(java.util.HashMap.class, null, java.util.HashMap.class.getName()), // Core JDK class
        Arguments.of(java.lang.String.class, "StrAlias", "StrAlias"), // Empty string alias
        Arguments.of(java.util.LinkedList.class, "", ""), // Special characters in alias
        Arguments.of(java.util.HashSet.class, "$pecial_@Alias!", "$pecial_@Alias!"), // Alias identical to fully‑qualified name
        Arguments.of(java.lang.Integer.class, "java.lang.Integer", "java.lang.Integer"), // Primitive type
        Arguments.of(int.class, "intAlias", "intAlias"), // Array class
        Arguments.of(String[].class, "StringArrayAlias", "StringArrayAlias"), // Overwrite scenario – first call (null alias) then later non‑null alias
        // This entry only tests the second call; the first call is exercised in a dedicated test.
        Arguments.of(java.util.TreeMap.class, "TreeMapAlias", "TreeMapAlias"));
    }

    @Test
    void aliasTypeNameAddsAliasAndReturnsSameBuilder() {
        // GIVEN
        Class<?> type = java.util.ArrayList.class;
        String alias = "ArrayListAlias";
        // WHEN
        WriteOptionsBuilder returned = builder.aliasTypeName(type, alias);
        // THEN
        assertSame(builder, returned, "aliasTypeName should return the same builder instance for chaining");
        WriteOptions options = builder.build();
        assertEquals(alias, options.getTypeNameAlias(type.getName()), "The alias should be stored and retrievable via WriteOptions");
    }

    @Test
    void aliasTypeNameCanAddMultipleAliases() {
        // GIVEN
        Class<?> type1 = java.util.HashMap.class;
        Class<?> type2 = java.util.LinkedList.class;
        String alias1 = "MapAlias";
        String alias2 = "ListAlias";
        // WHEN
        builder.aliasTypeName(type1, alias1).aliasTypeName(type2, alias2);
        WriteOptions options = builder.build();
        // THEN
        assertEquals(alias1, options.getTypeNameAlias(type1.getName()), "First alias should be stored correctly");
        assertEquals(alias2, options.getTypeNameAlias(type2.getName()), "Second alias should be stored correctly");
        // Verify that a non‑aliased type returns its own name
        assertEquals(String.class.getName(), options.getTypeNameAlias(String.class.getName()), "Unaliased type should return its original name");
    }

    @ParameterizedTest(name = "[{index}] aliasTypeName({0}, \"{1}\") → \"{2}\"")
    @MethodSource("aliasProvider")
    void aliasTypeNameVariousScenarios(Class<?> type, String alias, String expectedResult) {
        // GIVEN
        // (builder is freshly created by @BeforeEach)
        // WHEN
        builder.aliasTypeName(type, alias);
        WriteOptions options = builder.build();
        // THEN
        assertEquals(expectedResult, options.getTypeNameAlias(type.getName()), () -> String.format("Alias for %s should resolve to \"%s\"", type.getName(), expectedResult));
    }

    @Test
    void aliasTypeNameNullClassThrowsNPE() {
        // GIVEN
        Class<?> nullClass = null;
        String alias = "SomeAlias";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.aliasTypeName(nullClass, alias), "Providing a null Class should result in NullPointerException");
    }

    @Test
    void aliasTypeNameOverwriteExistingAlias() {
        // GIVEN
        Class<?> type = java.util.ArrayList.class;
        String firstAlias = "FirstAlias";
        String secondAlias = "SecondAlias";
        // WHEN – first registration
        builder.aliasTypeName(type, firstAlias);
        // Overwrite with a second alias
        builder.aliasTypeName(type, secondAlias);
        WriteOptions options = builder.build();
        // THEN
        assertEquals(secondAlias, options.getTypeNameAlias(type.getName()), "The later alias should overwrite the earlier one");
    }

    @Test
    void aliasTypeNameNullThenNonNullOverwrite() {
        // GIVEN
        Class<?> type = java.util.TreeMap.class;
        String nullAlias = null;
        String realAlias = "TreeMapAlias";
        // WHEN – store a null alias first (implementation will fallback to class name)
        builder.aliasTypeName(type, nullAlias);
        // Overwrite with a real alias
        builder.aliasTypeName(type, realAlias);
        WriteOptions options = builder.build();
        // THEN
        assertEquals(realAlias, options.getTypeNameAlias(type.getName()), "A subsequent non‑null alias should overwrite a previous null entry");
    }
}
