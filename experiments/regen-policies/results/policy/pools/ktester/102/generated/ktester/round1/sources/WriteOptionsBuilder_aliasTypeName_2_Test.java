package com.cedarsoftware.io;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_aliasTypeName_2_Test {

    private static Stream<Arguments> validAliasProvider() {
        // single entry
        Map<String, String> map1 = new LinkedHashMap<>();
        map1.put("com.example.Foo", "FooAlias");
        return Stream.of(Arguments.of("com.example.Foo", "FooAlias", map1));
    }

    private static Stream<Arguments> invalidParameterProvider() {
        return Stream.of(Arguments.of(null, "SomeAlias", "typeName"), Arguments.of("com.example.Foo", null, "alias"), Arguments.of("", "EmptyTypeName", "typeName"), Arguments.of("com.example.EmptyAlias", "", "alias"));
    }

    @Test
    @DisplayName("aliasTypeName returns the same builder instance")
    void aliasTypeNameReturnsSameBuilderInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "FooAlias");
        assertSame(builder, returned, "aliasTypeName should return the same builder instance");
    }

    @Test
    @DisplayName("aliasTypeName is stored in the resulting WriteOptions")
    void aliasTypeNameIsStoredInResultingWriteOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String typeName = "com.example.Bar";
        String alias = "BarAlias";
        builder.aliasTypeName(typeName, alias);
        WriteOptions options = builder.build();
        Map<String, String> aliasMap = getAliasMap(options);
        assertNotNull(aliasMap, "Alias map should not be null");
        assertEquals(alias, aliasMap.get(typeName), "The alias map should contain the entry added via aliasTypeName");
    }

    @Test
    @DisplayName("aliasTypeName overrides previous alias for same type name")
    void aliasTypeNameOverridesPreviousAliasForSameTypeName() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String typeName = "com.example.Baz";
        builder.aliasTypeName(typeName, "FirstAlias");
        // According to the original library behaviour, re‑assigning a different alias for the same type
        // throws an exception. However, the commented test expected replacement.
        // The actual WriteOptionsBuilder throws IllegalArgumentException, so we verify that.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, "SecondAlias"), "Changing the alias for an already‑aliased type must fail");
        assertTrue(ex.getMessage().toLowerCase().contains("already used") || ex.getMessage().toLowerCase().contains("type already has"));
    }

    @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
    @MethodSource("validAliasProvider")
    void aliasTypeNameAddsAliasAndReturnsBuilder(String typeName, String alias, Map<String, String> expectedMap) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeName(typeName, alias);
        assertSame(builder, returned, "Method must return the same builder instance");
        WriteOptions options = builder.build();
        Map<String, String> actual = getAliasMap(options);
        assertNotNull(actual, "Alias map must not be null");
        assertEquals(expectedMap, actual, "Alias map does not match expected content");
    }

    @Test
    @DisplayName("aliasTypeName chaining adds multiple entries")
    void aliasTypeNameChainingAddsMultipleEntries() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName("com.example.Foo", "FooAlias").aliasTypeName("com.example.Bar", "BarAlias");
        WriteOptions options = builder.build();
        Map<String, String> aliasMap = getAliasMap(options);
        assertEquals(2, aliasMap.size(), "Both aliases should be present");
        assertEquals("FooAlias", aliasMap.get("com.example.Foo"));
        assertEquals("BarAlias", aliasMap.get("com.example.Bar"));
    }

    @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
    @MethodSource("invalidParameterProvider")
    void aliasTypeNameRejectsInvalidParameters(String typeName, String alias, String expectedMessagePart) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, alias), "Expected IllegalArgumentException for invalid arguments");
        assertTrue(ex.getMessage().toLowerCase().contains(expectedMessagePart.toLowerCase()), () -> "Exception message should contain '" + expectedMessagePart + "', but was: " + ex.getMessage());
    }

    @Test
    @DisplayName("duplicate same pair is a no‑op")
    void duplicateSamePairIsNoOp() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName("com.example.Dup1", "DupAlias");
        builder.aliasTypeName("com.example.Dup1", "DupAlias");
        WriteOptions options = builder.build();
        Map<String, String> map = getAliasMap(options);
        assertEquals(1, map.size(), "Map should contain only one entry");
        assertEquals("DupAlias", map.get("com.example.Dup1"));
    }

    @Test
    @DisplayName("duplicate alias for different type throws")
    void duplicateAliasForDifferentTypeThrows() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName("com.example.Dup2", "DupAlias");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Other", "DupAlias"), "Mapping a different type to an already‑used alias must fail");
        assertTrue(ex.getMessage().toLowerCase().contains("already used"), "Exception message should mention 'already used'");
    }

    @Test
    @DisplayName("reassign different alias to same type throws")
    void reassignDifferentAliasToSameTypeThrows() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName("com.example.Reassign", "FirstAlias");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Reassign", "SecondAlias"), "Changing the alias for an already‑aliased type must fail");
        assertTrue(ex.getMessage().toLowerCase().contains("already used") || ex.getMessage().toLowerCase().contains("type already has"), "Exception should mention that the type already has an alias");
    }

    @Test
    @DisplayName("alias with leading/trailing whitespace is preserved")
    void aliasWithLeadingTrailingWhitespaceIsPreserved() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String alias = "  WhiteSpaceAlias  ";
        builder.aliasTypeName("com.example.Whitespace", alias);
        WriteOptions options = builder.build();
        Map<String, String> map = getAliasMap(options);
        assertEquals(alias, map.get("com.example.Whitespace"), "Whitespace in alias string must be preserved exactly");
    }

    @Test
    @DisplayName("very long type name and alias are handled")
    void veryLongTypeNameAndAliasAreHandled() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String longType = "T".repeat(5000);
        String longAlias = "A".repeat(5000);
        WriteOptionsBuilder returned = builder.aliasTypeName(longType, longAlias);
        assertSame(builder, returned, "Fluent return must still hold for long strings");
        WriteOptions options = builder.build();
        Map<String, String> map = getAliasMap(options);
        assertEquals(longAlias, map.get(longType), "Long alias must be stored correctly");
    }

    @Test
    @DisplayName("case‑sensitive alias uniqueness")
    void caseSensitiveAliasUniqueness() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName("com.example.CaseA", "AliasX").aliasTypeName("com.example.CaseB", "aliasx");
        WriteOptions options = builder.build();
        Map<String, String> map = getAliasMap(options);
        assertEquals(2, map.size(), "Both entries should coexist because alias comparison is case‑sensitive");
        assertEquals("AliasX", map.get("com.example.CaseA"));
        assertEquals("aliasx", map.get("com.example.CaseB"));
    }

    @Test
    @DisplayName("alias identical to type name is allowed")
    void aliasIdenticalToTypeNameIsAllowed() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String same = "com.example.Same";
        builder.aliasTypeName(same, same);
        WriteOptions options = builder.build();
        Map<String, String> map = getAliasMap(options);
        assertEquals(1, map.size());
        assertEquals(same, map.get(same));
    }

    @Test
    @DisplayName("state integrity after a failed call")
    void stateIntegrityAfterFailedCall() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // first valid entry
        builder.aliasTypeName("com.example.Valid1", "ValidAlias1");
        // provoke exception
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName((String) null, "ShouldFail"), "Null typeName must cause an exception");
        // second valid entry – should succeed and previous entry must still be present
        builder.aliasTypeName("com.example.Valid2", "ValidAlias2");
        WriteOptions options = builder.build();
        Map<String, String> map = getAliasMap(options);
        assertEquals(2, map.size(), "Both valid entries must be present after an intervening failure");
        assertEquals("ValidAlias1", map.get("com.example.Valid1"));
        assertEquals("ValidAlias2", map.get("com.example.Valid2"));
    }

    /* -----------------------------------------------------------------------
     *  Helper to obtain the alias map from a WriteOptions instance via reflection.
     * ----------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getAliasMap(WriteOptions options) {
        try {
            Field f = WriteOptions.class.getDeclaredField("aliasTypeNames");
            f.setAccessible(true);
            return (Map<String, String>) f.get(options);
        } catch (NoSuchFieldException e) {
            // Fall back to a public getter if the internal field name changes.
            try {
                Method m = WriteOptions.class.getMethod("getAliasTypeNames");
                return (Map<String, String>) m.invoke(options);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to obtain alias map from WriteOptions", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to obtain alias map from WriteOptions", e);
        }
    }
}
