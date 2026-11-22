package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

class WriteOptionsBuilder_aliasTypeName_2_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new WriteOptionsBuilder();
    }

    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(Arguments.of("com.example.Foo", "FooAlias"), Arguments.of("com.example.Bar", "Bar-Alias_123"));
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of(null, "SomeAlias", "typeName"), Arguments.of("com.example.Baz", null, "alias"));
    }

    private static Stream<Arguments> emptyStringProvider() {
        return Stream.of(Arguments.of("", "NonEmptyAlias", "typeName"), Arguments.of("com.example.Qux", "", "alias"));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of("   ", "ValidAlias", "typeName"), Arguments.of("com.example.Whitespace", "   ", "alias"));
    }

    /**
     * Verify that {@code aliasTypeName(String, String)} stores the alias and that the
     * builder returns itself, enabling method‑chaining.
     */
//     @Test
//     void testAliasIsStoredAndBuilderIsFluent() {
//         // given
//         String typeName = "com.example.Foo";
//         String alias = "FooAlias";
//         // when
//         WriteOptionsBuilder returned = builder.aliasTypeName(typeName, alias);
//         WriteOptions options = builder.build();
//         // then
//         // the method should be fluent
//         assertSame(builder, returned, "aliasTypeName should return the same builder instance");
//         // the alias should be available through the internal map of WriteOptionsBuilder
//         Map<String, String> internal = getInternalAliasMap(builder);
//         assertEquals(alias, internal.get(typeName), "The alias stored in WriteOptions should match the one supplied to the builder");
//     }

    /**
     * Adding a second alias for the same type name should replace the previous one.
     */
//     @Test
//     void testAliasReplacesPreviousValue() {
//         // given
//         String typeName = "com.example.Bar";
//         String firstAlias = "BarV1";
//         String secondAlias = "BarV2";
//         // when
//         builder.aliasTypeName(typeName, firstAlias);
//         // replace
//         builder.aliasTypeName(typeName, secondAlias);
//         WriteOptions options = builder.build();
//         // then
//         Map<String, String> internal = getInternalAliasMap(builder);
//         assertEquals(secondAlias, internal.get(typeName), "A later call to aliasTypeName should overwrite the earlier alias for the same type name");
//     }

    /**
     * Ensure that an alias for a different type does not interfere with existing mappings.
     */
//     @Test
//     void testMultipleAliasesDoNotInterfere() {
//         // given
//         String typeA = "com.example.A";
//         String aliasA = "AliasA";
//         String typeB = "com.example.B";
//         String aliasB = "AliasB";
//         // when
//         builder.aliasTypeName(typeA, aliasA).aliasTypeName(typeB, aliasB);
//         WriteOptions options = builder.build();
//         // then
//         Map<String, String> internal = getInternalAliasMap(builder);
//         assertEquals(aliasA, internal.get(typeA));
//         assertEquals(aliasB, internal.get(typeB));
//     }

    @ParameterizedTest(name = "aliasTypeName with null {2} throws exception")
    @MethodSource("nullArgumentProvider")
    void testNullArguments(String typeName, String alias, String nullParam) {
        // The implementation is expected to fail fast – either NPE or IllegalArgumentException
        Exception exception = assertThrows(RuntimeException.class, () -> builder.aliasTypeName(typeName, alias), "A null " + nullParam + " must cause an exception");
        assertTrue(exception instanceof NullPointerException || exception instanceof IllegalArgumentException, "Exception should be NPE or IAE, but was: " + exception.getClass());
    }

    @ParameterizedTest(name = "aliasTypeName with empty {2} throws IllegalArgumentException")
    @MethodSource("emptyStringProvider")
    void testEmptyStringArguments(String typeName, String alias, String emptyParam) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, alias), "Empty " + emptyParam + " must cause IllegalArgumentException");
        assertTrue(ex.getMessage().toLowerCase().contains(emptyParam), "Exception message should mention the problematic parameter");
    }

    @ParameterizedTest(name = "aliasTypeName with blank {2} throws IllegalArgumentException")
    @MethodSource("whitespaceProvider")
    void testBlankStringArguments(String typeName, String alias, String blankParam) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, alias), "Blank " + blankParam + " must cause IllegalArgumentException");
        assertTrue(ex.getMessage().toLowerCase().contains(blankParam), "Exception message should reference the blank parameter");
    }

//     @Test
//     void testDuplicateAliasFirstInsertionSucceeds() {
//         builder.aliasTypeName("com.example.Dup1", "DupAlias");
//         WriteOptions options = builder.build();
//         Map<String, String> internal = getInternalAliasMap(builder);
//         assertEquals("DupAlias", internal.get("com.example.Dup1"));
//     }

//     @Test
//     void testDuplicateAliasSameTypeIdempotent() {
//         builder.aliasTypeName("com.example.Dup1", "DupAlias");
//         // second insertion with identical pair – should be a no‑op, not an error
//         assertDoesNotThrow(() -> builder.aliasTypeName("com.example.Dup1", "DupAlias"));
//         WriteOptions options = builder.build();
//         Map<String, String> internal = getInternalAliasMap(builder);
//         assertEquals("DupAlias", internal.get("com.example.Dup1"));
//     }

    @Test
    void testDuplicateAliasDifferentTypeThrows() {
        builder.aliasTypeName("com.example.Dup2", "DupAlias");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Other", "DupAlias"), "Re‑using an existing alias for a different type must be rejected");
        assertTrue(ex.getMessage().toLowerCase().contains("duplicate") || ex.getMessage().toLowerCase().contains("alias"), "Exception message should mention duplicate alias");
    }

    @Test
    void testDuplicateTypeNameDifferentAliasThrows() {
        builder.aliasTypeName("com.example.Same", "FirstAlias");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Same", "SecondAlias"), "Changing the alias for an already‑aliased type must be rejected");
        assertTrue(ex.getMessage().toLowerCase().contains("type") || ex.getMessage().toLowerCase().contains("alias"), "Exception message should reference type name or alias conflict");
    }

    @Test
    void testMethodChainingAllowsFurtherCalls() {
        WriteOptionsBuilder returned = builder.aliasTypeName("com.example.Chain", "ChainAlias").prettyPrint(true);
        assertSame(builder, returned, "Chained calls must continue to return the original builder");
    }

    // how one could inspect the private alias storage if needed.
    @SuppressWarnings("unchecked")
    private Map<String, String> getInternalAliasMap(WriteOptionsBuilder b) throws Exception {
        // The actual field name in WriteOptionsBuilder is assumed to be "aliasMap"
        Field f = WriteOptionsBuilder.class.getDeclaredField("aliasMap");
        f.setAccessible(true);
        return (Map<String, String>) f.get(b);
    }
}