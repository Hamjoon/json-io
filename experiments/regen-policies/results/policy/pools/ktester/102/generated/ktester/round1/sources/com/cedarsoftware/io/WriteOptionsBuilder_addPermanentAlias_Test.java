package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.HashMap;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentAlias_Test {

    /**
     * Holds the original content of the static map so it can be restored after all tests.
     */
    private static Map<String, String> originalMapSnapshot;

    @BeforeAll
    static void setupBeforeAll() {
        // Take a shallow copy of the current static map state.
        originalMapSnapshot = Map.copyOf(getBaseAliasMappings());
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean slate for every test.
        clearBaseAliasMappings();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test as a safety net.
        clearBaseAliasMappings();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original map content to leave the JVM state unchanged.
        clearBaseAliasMappings();
        putAllBaseAliasMappings(originalMapSnapshot);
    }

    private static Stream<Arguments> normalBehaviorCases() {
        return Stream.of(// Regular class
        arguments(String.class, "Str", null, "Adds a mapping for a regular class (java.lang.String)."), // Collection class
        arguments(java.util.ArrayList.class, "ListAlias", null, "Adds a mapping for a collection class (java.util.ArrayList)."), // Inner (static nested) class
        arguments(java.util.Map.Entry.class, "EntryAlias", null, "Adds a mapping for an inner class (java.util.Map$Entry)."), // Overwrite existing alias
        arguments(Integer.class, "IntAlias", "OldIntAlias", "Updates an existing alias for the same class (java.lang.Integer)."), // Empty string alias – allowed because the map forbids only null values
        arguments(Boolean.class, "", null, "Adds a mapping where the alias is an empty string."));
    }

    private static Stream<Arguments> nullHandlingCases() {
        return Stream.of(// Null class
        arguments(null, "AnyAlias", "Passing a null Class should throw NullPointerException."), // Null alias
        arguments(String.class, null, "Passing a null alias should throw NullPointerException."));
    }

    /**
     * Clears the private static map via reflection.
     */
    private static void clearBaseAliasMappings() {
        getBaseAliasMappings().clear();
    }

    /**
     * Puts all entries into the private static map via reflection.
     */
    private static void putAllBaseAliasMappings(Map<String, String> src) {
        getBaseAliasMappings().putAll(src);
    }

    @Test
    void addPermanentAlias_ShouldStoreAliasForGivenClass() {
        // given
        Class<?> clazz = String.class;
        String alias = "myString";
        // when
        WriteOptionsBuilder.addPermanentAlias(clazz, alias);
        // then
        Map<String, String> map = getBaseAliasMappings();
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertEquals(alias, map.get(clazz.getName()), "Alias stored in map does not match the expected value");
    }

    @Test
    void addPermanentAlias_ShouldOverwriteExistingAlias() {
        // given
        Class<?> clazz = Integer.class;
        String firstAlias = "int";
        String secondAlias = "integer";
        // when – first insertion
        WriteOptionsBuilder.addPermanentAlias(clazz, firstAlias);
        // and – second insertion (same class, different alias)
        WriteOptionsBuilder.addPermanentAlias(clazz, secondAlias);
        // then
        Map<String, String> map = getBaseAliasMappings();
        assertEquals(1, map.size(), "Map should still contain only one entry after overwrite");
        assertEquals(secondAlias, map.get(clazz.getName()), "The second alias should have replaced the first one");
    }

    @Test
    void addPermanentAlias_NullClass_ShouldThrowNPE() {
        // given
        Class<?> nullClass = null;
        String alias = "nullClass";
        // when / then
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAlias(nullClass, alias), "Calling addPermanentAlias with a null class should throw NullPointerException");
    }

    @Test
    void addPermanentAlias_NullAlias_ShouldStoreNullValue() {
        // given
        Class<?> clazz = Double.class;
        String nullAlias = null;
        // when
        WriteOptionsBuilder.addPermanentAlias(clazz, nullAlias);
        // then
        Map<String, String> map = getBaseAliasMappings();
        assertTrue(map.containsKey(clazz.getName()), "Map should contain the key even when the alias is null");
        assertNull(map.get(clazz.getName()), "The stored alias should be null");
    }

    /* ------------------------------------------------------------
     *  Normal‑behavior test cases (parameterized)
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("normalBehaviorCases")
    void addPermanentAlias_NormalBehavior(Class<?> clazz, String alias, String preExistingAlias, String description) {
        // If the case specifies a pre‑existing entry, seed the map first.
        if (preExistingAlias != null) {
            getBaseAliasMappings().put(clazz.getName(), preExistingAlias);
        }
        // Act
        WriteOptionsBuilder.addPermanentAlias(clazz, alias);
        // Assert – map must contain exactly one entry with the new alias.
        Map<String, String> map = getBaseAliasMappings();
        assertEquals(1, map.size(), "Map should contain exactly one entry after addPermanentAlias");
        assertTrue(map.containsKey(clazz.getName()), "Map should contain the class name as key");
        assertEquals(alias, map.get(clazz.getName()), "Stored alias does not match the expected value");
    }

    /* ------------------------------------------------------------
     *  Null‑handling test cases (parameterized)
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nullHandlingCases")
    void addPermanentAlias_NullHandling(Class<?> clazz, String alias, String description) {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAlias(clazz, alias), "Expected NullPointerException for null argument(s)");
    }

    /**
     * Reflection helper – obtains the private static BASE_ALIAS_MAPPINGS field.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getBaseAliasMappings() {
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
            f.setAccessible(true);
            return (Map<String, String>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
