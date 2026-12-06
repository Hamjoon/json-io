package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import java.util.Date;

class ReadOptionsBuilder_aliasTypeName_Test {

    private ReadOptionsBuilder builder;

    /* --------------------------------------------------------------
     *  Helper POJO for tests
     * -------------------------------------------------------------- */
    static class SampleClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test to avoid cross‑test contamination
        builder = new ReadOptionsBuilder();
    }

    private static Stream<Arguments> provideSuccessfulAliasRegistrations() {
        return Stream.of(// simple valid aliases
        Arguments.of(String.class, "StrAlias"), Arguments.of(Integer.class, "IntAlias"), // special characters are allowed
        Arguments.of(Character.class, "Char@#$_Alias!"), // alias identical to fully‑qualified class name is allowed
        Arguments.of(String.class, "java.lang.String"), // case‑sensitive distinct alias
        Arguments.of(Double.class, "MyAlias"), Arguments.of(Short.class, "myalias"));
    }

    @Test
    void aliasTypeName_WithClassAndAlias_ReturnsSameBuilderInstance() {
        // GIVEN
        ReadOptionsBuilder same = builder.aliasTypeName(SampleClass.class, "sampleAlias");
        // THEN
        assertSame(builder, same, "aliasTypeName should return the same builder instance for fluent usage");
    }

//     @Test
//     void aliasTypeName_WithClassAndAlias_StoresMappingInResultingReadOptions() {
//         // GIVEN
//         builder.aliasTypeName(SampleClass.class, "sampleAlias");
//         // WHEN
//         ReadOptions readOptions = builder.build();
//         // THEN
//         assertNotNull(readOptions.aliasTypeNames, "aliasTypeNames map must be initialized");
//         assertEquals(SampleClass.class.getName(), readOptions.aliasTypeNames.get("sampleAlias"), "The alias should map to the fully‑qualified class name");
//     }

    @Test
    void aliasTypeName_NullClass_ThrowsNullPointerException() {
        // GIVEN / WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.aliasTypeName((Class<?>) null, "nullAlias"), "Calling aliasTypeName with a null Class should throw NPE");
    }

//     @Test
//     void aliasTypeName_NullAlias_AllowsNullKeyInMap() {
//         // The implementation of addUniqueAlias does not guard against a null alias,
//         // so the map will contain a null key. This behaviour is verified here.
//         // GIVEN
//         builder.aliasTypeName(SampleClass.class, null);
//         // WHEN
//         ReadOptions readOptions = builder.build();
//         // THEN
//         assertTrue(readOptions.aliasTypeNames.containsKey(null), "The alias map should contain a null key when a null alias is supplied");
//         assertEquals(SampleClass.class.getName(), readOptions.aliasTypeNames.get(null), "The null alias should map to the class name");
//     }

//     @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
//     @MethodSource("provideSuccessfulAliasRegistrations")
//     void aliasTypeName_SuccessfulRegistrations(Class<?> type, String alias) {
//         // WHEN
//         ReadOptionsBuilder returned = builder.aliasTypeName(type, alias);
//         ReadOptions options = builder.build();
//         // THEN
//         assertSame(builder, returned, "Method should return the same builder for chaining");
//         assertEquals(type.getName(), options.aliasTypeNames.get(alias), "Alias map must contain the correct class name");
//     }

    @Test
    void aliasTypeName_NullAlias_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Boolean.class, null), "Null alias should be rejected with IllegalArgumentException");
    }

    @Test
    void aliasTypeName_EmptyAlias_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Date.class, ""), "Empty alias should be rejected with IllegalArgumentException");
    }

    @Test
    void aliasTypeName_WhitespaceAlias_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Byte.class, "   "), "Whitespace‑only alias should be rejected with IllegalArgumentException");
    }

    @Test
    void aliasTypeName_PrimitiveClass_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(int.class, "intAlias"), "Primitive types cannot be aliased and should cause IllegalArgumentException");
    }

    @Test
    void aliasTypeName_DuplicateAlias_ThrowsIllegalArgumentException() {
        // first registration succeeds
        builder.aliasTypeName(Long.class, "DupAlias");
        // second registration with a different class but same alias must fail
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Short.class, "DupAlias"), "Registering a duplicate alias for a different class should fail");
        assertTrue(ex.getMessage().toLowerCase().contains("duplicate"), "Exception message should indicate a duplicate alias problem");
    }

    @Test
    void aliasTypeName_DuplicateClass_ThrowsIllegalArgumentException() {
        // first registration succeeds
        builder.aliasTypeName(Float.class, "FloatAlias");
        // second registration with same class but different alias must fail
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Float.class, "AnotherAlias"), "Registering a second alias for the same class should fail");
        assertTrue(ex.getMessage().toLowerCase().contains("already"), "Exception message should indicate the class already has an alias");
    }
}