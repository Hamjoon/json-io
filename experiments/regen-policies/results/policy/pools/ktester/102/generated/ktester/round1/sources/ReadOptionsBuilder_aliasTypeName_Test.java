package com.cedarsoftware.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.time.ZoneId;
import java.math.BigDecimal;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_aliasTypeName_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new ReadOptionsBuilder();
    }

    /* ----------------------------------------------------------------------
     *  Data providers
     * ---------------------------------------------------------------------- */
    static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(
                Arguments.of(String.class, "Str"),
                Arguments.of(ArrayList.class, "ArrayListAlias")
        );
    }

    static Stream<Arguments> invalidArgumentProvider() {
        return Stream.of(
                // null class
                Arguments.of(null, "NullType"),
                // null alias
                Arguments.of(Integer.class, null),
                // empty alias
                Arguments.of(Boolean.class, ""),
                // primitive types
                Arguments.of(int.class, "intAlias"),
                Arguments.of(boolean.class, "boolAlias"),
                // void type (treated as illegal for this builder)
                Arguments.of(void.class, "voidAlias"),
                // control characters (newline, tab)
                Arguments.of(String.class, "Line\nBreak"),
                Arguments.of(String.class, "Tab\tChar"),
                // alias that becomes empty after trimming (only whitespace and control chars)
                Arguments.of(Integer.class, "   \t   ")
        );
    }

    static Stream<Arguments> unicodeSpecialAliasProvider() {
        return Stream.of(
                Arguments.of(ZoneId.class, "ゾーン"),
                Arguments.of(Pattern.class, "regex\\u0021@#")
        );
    }

    /* ----------------------------------------------------------------------
     *  Tests
     * ---------------------------------------------------------------------- */
    @Test
    void aliasTypeNameAddsMappingAndReturnsBuilder() {
        // GIVEN
        Class<?> targetClass = String.class;
        String alias = "myString";
        // WHEN
        ReadOptionsBuilder returned = builder.aliasTypeName(targetClass, alias);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "aliasTypeName should return the same builder instance for chaining");
        Map<String, String> aliasMap = getAliasMap(options);
        assertNotNull(aliasMap, "Alias map must not be null");
        assertEquals(targetClass.getName(), aliasMap.get(alias), "Alias map should contain the class name keyed by the provided alias");
    }

    @Test
    void aliasTypeNameThrowsNPEWhenClassIsNull() {
        // GIVEN
        String alias = "nullClassAlias";
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> builder.aliasTypeName((Class<?>) null, alias),
                "Providing a null class should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
    @MethodSource("invalidArgumentProvider")
    void aliasTypeNameRejectsInvalidArguments(Class<?> type, String alias) {
        assertThrows(IllegalArgumentException.class,
                () -> builder.aliasTypeName(type, alias),
                "Invalid arguments should cause IllegalArgumentException");
    }

    @Test
    void duplicateAliasForDifferentTypesThrows() {
        // First registration succeeds
        builder.aliasTypeName(Double.class, "NumberAlias");
        // Second registration with a different class should fail
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> builder.aliasTypeName(Float.class, "NumberAlias"),
                "Registering the same alias for a different class must fail");
        assertTrue(ex.getMessage().contains("NumberAlias"));
    }

    @Test
    void sameTypeMultipleDistinctAliasesAreAccepted() {
        builder.aliasTypeName(String.class, "FirstAlias");
        builder.aliasTypeName(String.class, "SecondAlias");
        com.cedarsoftware.io.ReadOptions options = builder.build();
        Map<String, String> aliasMap = getAliasMap(options);
        assertEquals(String.class.getName(), aliasMap.get("FirstAlias"));
        assertEquals(String.class.getName(), aliasMap.get("SecondAlias"));
        assertEquals(2, aliasMap.size(), "Both distinct aliases should be present");
    }

    @Test
    void duplicateAliasForSameTypeIsIdempotent() {
        builder.aliasTypeName(HashMap.class, "MapAlias");
        // second registration of identical alias for the same class – should not throw
        assertDoesNotThrow(() -> builder.aliasTypeName(HashMap.class, "MapAlias"));
        com.cedarsoftware.io.ReadOptions options = builder.build();
        Map<String, String> aliasMap = getAliasMap(options);
        assertEquals(1, aliasMap.size(), "Duplicate registration should not create a second entry");
        assertEquals(HashMap.class.getName(), aliasMap.get("MapAlias"));
    }

    @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
    @MethodSource("unicodeSpecialAliasProvider")
    void unicodeAndSpecialCharacterAliasesAreAccepted(Class<?> type, String alias) {
        builder.aliasTypeName(type, alias);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        assertEquals(type.getName(), getAliasMap(options).get(alias));
    }

    @Test
    void arrayTypeAliasIsHandledCorrectly() {
        builder.aliasTypeName(String[].class, "StringArrayAlias");
        com.cedarsoftware.io.ReadOptions options = builder.build();
        assertEquals(String[].class.getName(), getAliasMap(options).get("StringArrayAlias"));
    }

    @Test
    void veryLongAliasIsAccepted() {
        String longAlias = "A".repeat(500);
        builder.aliasTypeName(BigDecimal.class, longAlias);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        assertEquals(BigDecimal.class.getName(), getAliasMap(options).get(longAlias));
    }

    @Test
    void whitespaceOnlyAliasIsAccepted() {
        String whitespaceAlias = "   ";
        builder.aliasTypeName(Character.class, whitespaceAlias);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        assertEquals(Character.class.getName(), getAliasMap(options).get(whitespaceAlias));
    }

    @Test
    void caseSensitiveAliasesDoNotConflict() {
        builder.aliasTypeName(Long.class, "CaseAlias");
        // same letters but different case – should be treated as distinct
        builder.aliasTypeName(Short.class, "casealias");
        com.cedarsoftware.io.ReadOptions options = builder.build();
        Map<String, String> map = getAliasMap(options);
        assertEquals(Long.class.getName(), map.get("CaseAlias"));
        assertEquals(Short.class.getName(), map.get("casealias"));
        assertEquals(2, map.size());
    }

//     @Test
//     void aliasCollidingWithPermanentAliasThrows() {
//         // Register a permanent alias first
//         ReadOptionsBuilder.addPermanentAlias(Date.class, "PermAlias");
//         // Attempt to register the same alias for a different class
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
//                 () -> builder.aliasTypeName(Calendar.class, "PermAlias"),
//                 "Collision with a permanent alias must raise IllegalArgumentException");
//         assertTrue(ex.getMessage().contains("PermAlias"));
//     }

    @Test
    void aliasTypeNameReturnsBuilderForFluentChaining() {
        ReadOptionsBuilder returned = builder.aliasTypeName(String.class, "Fluent");
        assertSame(builder, returned, "Method must return the same builder instance");
    }

    /* ----------------------------------------------------------------------
     *  Helper – obtain the alias map from a ReadOptions instance via reflection
     * ---------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getAliasMap(com.cedarsoftware.io.ReadOptions options) {
        // The field name has changed across versions; try the known possibilities.
        String[] possibleNames = {"aliasMap", "aliasTypeNames", "typeAliases"};
        for (String name : possibleNames) {
            try {
                Field f = ReadOptions.class.getDeclaredField(name);
                f.setAccessible(true);
                Object val = f.get(options);
                if (val instanceof Map) {
                    return (Map<String, String>) val;
                }
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Unable to access alias map field '" + name + "'", e);
            }
        }
        throw new RuntimeException("Alias map field not found in ReadOptions");
    }
}