package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_aliasTypeName_2_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private WriteOptionsBuilder builder;

    //     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a brand‑new builder so that state does not leak between tests.
        builder = new WriteOptionsBuilder();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the garbage collector in long test suites.
        builder = null;
    }

    /* --------------------------------------------------------------------- *
     *  Successful input cases                                               *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> successfulCases() {
        return Stream.of(// whitespace handling – type name kept as‑is
        Arguments.of("  com.example.Whitespace  ", "AliasTrim"), // very long type name (10 000 characters)
        Arguments.of("com.example." + "A".repeat(10_000), "LongAlias"), // Unicode characters in alias
        Arguments.of("com.example.Unicode", "ÆØÅ_ß_µ"), // Array‑type syntax
        Arguments.of("com.example.Foo[]", "ArrayAlias"), // Alias equal to type name (allowed)
        Arguments.of("com.example.Same", "com.example.Same"), // Bulk addition – a few representative entries
        Arguments.of("com.example.Bulk0", "BulkAlias0"), Arguments.of("com.example.Bulk1", "BulkAlias1"), Arguments.of("com.example.Bulk99", "BulkAlias99"));
    }

    /* --------------------------------------------------------------------- *
     *  Failure input cases                                                  *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> failureCases() {
        return Stream.of(// Null typeName
        Arguments.of(null, "BarAlias", "typeName is null"), // Null alias
        Arguments.of("com.example.Bar", null, "alias is null"), // Empty typeName
        Arguments.of("", "EmptyTypeName", "typeName is empty"), // Whitespace‑only alias (after trimming becomes empty)
        Arguments.of("com.example.EmptyAlias", "", "alias is empty"), // Type name whitespace‑only
        Arguments.of("   ", "ValidAlias", "typeName is whitespace only"), // Control character in type name
        Arguments.of("com.example.Control\u0001", "ValidAlias", "typeName contains control char"), // Control character in alias
        Arguments.of("com.example.Valid", "Bad\u0001Alias", "alias contains control char"), // Alias with dot (disallowed)
        Arguments.of("com.example.DotTest", "Alias.With.Dot", "alias contains dot"), // Null character in alias
        Arguments.of("com.example.NullCharAlias", "Bad\u0000Alias", "alias contains null char"));
    }

    @Test
    void aliasTypeNameReturnsSameBuilderInstance() {
        // GIVEN
        String typeName = "com.example.Foo";
        String alias = "FooAlias";
        // WHEN
        WriteOptionsBuilder result = builder.aliasTypeName(typeName, alias);
        // THEN
        assertSame(builder, result, "aliasTypeName should return the same builder instance to allow fluent chaining");
    }

    @Test
    void aliasTypeNameCanBeChainedMultipleTimes() {
        // GIVEN
        String type1 = "com.example.Foo";
        String alias1 = "FooAlias";
        String type2 = "com.example.Bar";
        String alias2 = "BarAlias";
        // WHEN
        WriteOptionsBuilder afterFirst = builder.aliasTypeName(type1, alias1);
        WriteOptionsBuilder afterSecond = afterFirst.aliasTypeName(type2, alias2);
        // THEN
        assertSame(builder, afterFirst, "First call should return the original builder");
        assertSame(builder, afterSecond, "Second call should also return the original builder, enabling chaining");
    }

    @Test
    void aliasTypeNameAcceptsNullValuesWithoutThrowing() {
        // The method should tolerate null arguments without throwing an unchecked exception.
        assertDoesNotThrow(() -> builder.aliasTypeName((String) null, (String) null), "aliasTypeName should tolerate null arguments without throwing an exception");
    }

    /**
     * Helper that uses reflection to locate the first {@code Map<String,String>}
     * field inside {@link WriteOptionsBuilder} and returns it.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getInternalAliasMap(WriteOptionsBuilder b) throws Exception {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object val = f.get(b);
                if (val instanceof Map) {
                    return (Map<String, String>) val;
                }
            }
        }
        // defensive – should never happen with current implementation
        return null;
    }

    @Test
    void aliasTypeNameReturnsSameBuilderInstance_andStoresAlias() throws Exception {
        // GIVEN
        String typeName = "com.example.Foo";
        String alias = "FooAlias";
        // WHEN
        WriteOptionsBuilder result = builder.aliasTypeName(typeName, alias);
        // THEN – fluent API
        assertSame(builder, result, "aliasTypeName should return the same builder instance");
        // AND – internal map contains the mapping
        Map<String, String> map = getInternalAliasMap(builder);
        assertNotNull(map, "Internal alias map should be present");
        assertEquals(alias, map.get(typeName), "Alias should be stored for the given type name");
    }

    @ParameterizedTest(name = "[{index}] type=\"{0}\", alias=\"{1}\"")
    @MethodSource("successfulCases")
    void aliasTypeNameAcceptsValidInputs(String typeName, String alias) {
        assertDoesNotThrow(() -> builder.aliasTypeName(typeName, alias), () -> "aliasTypeName should accept typeName=\"" + typeName + "\" and alias=\"" + alias + "\" without throwing");
        // Verify fluent return
        assertSame(builder, builder.aliasTypeName(typeName, alias));
    }

    @ParameterizedTest(name = "[{index}] type=\"{0}\", alias=\"{1}\" – {2}")
    @MethodSource("failureCases")
    void aliasTypeNameRejectsInvalidInputs(String typeName, String alias, String description) {
        // The implementation may throw IllegalArgumentException or IllegalStateException.
        // Both extend RuntimeException, so we assert that a RuntimeException is thrown.
        assertThrows(RuntimeException.class, () -> builder.aliasTypeName(typeName, alias), () -> "Expected exception for invalid input: " + description);
    }

    @Test
    void aliasTypeNameIdempotentWhenSameMappingRepeated() {
        String type = "com.example.Duplicate";
        String alias = "DupAlias";
        // first insertion – should succeed
        assertDoesNotThrow(() -> builder.aliasTypeName(type, alias));
        // second insertion with identical mapping – should also succeed and be a no‑op
        assertDoesNotThrow(() -> builder.aliasTypeName(type, alias));
    }

    @Test
    void aliasTypeNameRejectsDifferentAliasForSameType() {
        String type = "com.example.Duplicate";
        String firstAlias = "DupAlias";
        String secondAlias = "OtherAlias";
        // add first mapping
        assertDoesNotThrow(() -> builder.aliasTypeName(type, firstAlias));
        // attempt to add a different alias for the same type – expect conflict
        assertThrows(RuntimeException.class, () -> builder.aliasTypeName(type, secondAlias), "Assigning a different alias to an already‑aliased type should fail");
    }

    @Test
    void aliasTypeNameRejectsAliasAlreadyUsedForAnotherType() {
        String type1 = "com.example.AliasCollision";
        String type2 = "com.example.OtherType";
        String sharedAlias = "ExistingAlias";
        // first mapping succeeds
        assertDoesNotThrow(() -> builder.aliasTypeName(type1, sharedAlias));
        // second mapping with a different type but same alias should fail
        assertThrows(RuntimeException.class, () -> builder.aliasTypeName(type2, sharedAlias), "Re‑using an existing alias for a different type should be rejected");
    }

    @Test
    void aliasTypeNameRejectsDuplicateAliasAfterTrimmingWhitespace() {
        String type1 = "com.example.First";
        String alias = "TrimAlias";
        String type2 = "com.example.Second";
        String aliasWithSpace = "TrimAlias ";
        // store first alias
        assertDoesNotThrow(() -> builder.aliasTypeName(type1, alias));
        // second insertion – after trimming the alias collides with the first one
        assertThrows(RuntimeException.class, () -> builder.aliasTypeName(type2, aliasWithSpace), "Alias that matches an existing one after trimming should be rejected");
    }

    @Test
    void aliasTypeNameDoesNotThrowWhenBothArgumentsAreNullIfImplementationAllows() {
        // Some implementations may accept nulls silently; we only assert that no
        // unchecked exception (e.g., NullPointerException) propagates.
        assertDoesNotThrow(() -> builder.aliasTypeName((String) null, (String) null), "Method should tolerate null arguments without throwing an unchecked exception");
    }
}
