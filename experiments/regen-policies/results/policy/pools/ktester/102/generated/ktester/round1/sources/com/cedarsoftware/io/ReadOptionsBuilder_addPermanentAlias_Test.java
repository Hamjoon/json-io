package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentAlias_Test {

    /**
     * Holds a reference to the private static map so we can inspect it.
     */
    private static Map<String, String> baseAliasMap;

    private static final class Bar {
    }

    /**
     * Simple dummy classes used as keys for the alias map.
     */
    private static final class Foo {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test suite.
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) f.get(null);
        baseAliasMap = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseAliasMap.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        baseAliasMap.clear();
    }

    /**
     * Parameter source for normal‑behaviour scenarios.
     */
    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(// Adding a first alias for String
        Arguments.of(String.class, "Str", "BASE_ALIAS_MAPPINGS contains key \"java.lang.String\" with value \"Str\""), // Adding a distinct alias for Integer
        Arguments.of(Integer.class, "Int", "BASE_ALIAS_MAPPINGS contains key \"java.lang.Integer\" with value \"Int\""), // Overwriting an existing alias for String
        Arguments.of(String.class, "StringAlias", "BASE_ALIAS_MAPPINGS contains key \"java.lang.String\" with value \"StringAlias\" (previous value overwritten)"));
    }

    @Test
    void addPermanentAlias_InsertsMapping() {
        // GIVEN – a clean alias map (handled by @BeforeEach)
        // WHEN
        ReadOptionsBuilder.addPermanentAlias(Foo.class, "FooAlias");
        // THEN
        assertEquals(1, baseAliasMap.size(), "BASE_ALIAS_MAPPINGS should contain exactly one entry after adding an alias");
        assertEquals("FooAlias", baseAliasMap.get(Foo.class.getName()), "The alias stored for Foo should match the supplied value");
    }

    @Test
    void addPermanentAlias_OverridesExistingMappingForSameClass() {
        // GIVEN – an existing mapping
        ReadOptionsBuilder.addPermanentAlias(Foo.class, "FirstAlias");
        assertEquals("FirstAlias", baseAliasMap.get(Foo.class.getName()));
        // WHEN – add a second alias for the same class
        ReadOptionsBuilder.addPermanentAlias(Foo.class, "SecondAlias");
        // THEN
        assertEquals(1, baseAliasMap.size(), "Map size should remain one when the same class is aliased twice");
        assertEquals("SecondAlias", baseAliasMap.get(Foo.class.getName()), "The second alias should replace the first one");
    }

    @Test
    void addPermanentAlias_MultipleDistinctClasses() {
        // GIVEN – empty map
        // WHEN
        ReadOptionsBuilder.addPermanentAlias(Foo.class, "FooAlias");
        ReadOptionsBuilder.addPermanentAlias(Bar.class, "BarAlias");
        // THEN
        assertEquals(2, baseAliasMap.size(), "Two distinct classes should result in two map entries");
        assertEquals("FooAlias", baseAliasMap.get(Foo.class.getName()));
        assertEquals("BarAlias", baseAliasMap.get(Bar.class.getName()));
    }

    @Test
    void addPermanentAlias_NullAliasThrowsNPE() {
        // GIVEN – a valid class but a null alias
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentAlias(Foo.class, null), "Providing a null alias should result in NullPointerException");
    }

    @Test
    void addPermanentAlias_NullClassThrowsNPE() {
        // GIVEN – a valid alias but a null class reference
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentAlias(null, "Anything"), "Providing a null class should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalBehaviourProvider")
    void addPermanentAlias_NormalBehaviour(Class<?> sourceClass, String alias, String _description) {
        // GIVEN – map is empty (handled by @BeforeEach)
        // WHEN
        ReadOptionsBuilder.addPermanentAlias(sourceClass, alias);
        // THEN
        assertEquals(1, baseAliasMap.size(), "Map should contain exactly one entry after adding a single alias");
        assertEquals(alias, baseAliasMap.get(sourceClass.getName()), "Stored alias must match the supplied value");
    }
}
