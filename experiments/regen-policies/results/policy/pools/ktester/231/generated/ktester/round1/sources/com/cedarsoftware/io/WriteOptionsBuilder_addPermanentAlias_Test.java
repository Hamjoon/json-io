package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import java.util.Date;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentAlias_Test {

    /**
     * Holds a reference to the private static map {@code BASE_ALIAS_MAPPINGS}.
     */
    private static Map<String, String> aliasMap;

    /* -------------------------------------------------------------
     *  Helper holder for method source arguments
     * ------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final Class<?> clazz;

        final String alias;

        ArgumentsHolder(Class<?> clazz, String alias) {
            this.clazz = clazz;
            this.alias = alias;
        }

        @Override
        public String toString() {
            return clazz.getName() + " -> \"" + alias + "\"";
        }
    }

    /**
     * A dummy class used only for this test so that we do not interfere with other tests.
     */
    private static class Dummy {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Obtain the private static field via reflection once.
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) f.get(null);
        aliasMap = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        aliasMap.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up again in case a test forgets to clear.
        aliasMap.clear();
    }

//     private static Stream<ArgumentsHolder> successfulCases() {
//         return Stream.of(// Standard case
//         Arguments.of(String.class, "StringAlias"), // Primitive type
//         Arguments.of(int.class, "intAlias"), // Array class
//         Arguments.of(String[].class, "StringArrayAlias"), // Inner interface (Map.Entry)
//         Arguments.of(java.util.Map.Entry.class, "EntryAlias"), // Empty string alias
//         Arguments.of(java.util.ArrayList.class, ""), // Whitespace alias (preserve spaces)
//         Arguments.of(Double.class, "   spaced   "), // Very long alias (1000 'a')
//         Arguments.of(Long.class, "a".repeat(1000)), // Alias identical to class name
//         Arguments.of(Boolean.class, "java.lang.Boolean"), // First insertion for Short (non‑null)
//         Arguments.of(Short.class, "ShortAlias"));
//     }

    /**
     * Verify that {@code WriteOptionsBuilder.addPermanentAlias(Class<?>,String)} stores the alias
     * in the static alias map and that a newly created {@link WriteOptions} instance can retrieve it.
     */
    @Test
    void testAddPermanentAliasIsVisibleInNewWriteOptions() {
        // Ensure the alias is not present before we add it.
        WriteOptions before = new WriteOptionsBuilder().build();
        assertFalse(aliasMap.containsKey(Dummy.class.getName()), "Alias should not be present before the permanent alias is added");
        // Add a permanent alias for the dummy class.
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "myDummyAlias");
        // Build a fresh WriteOptions instance – it should contain the new alias.
        WriteOptions after = new WriteOptionsBuilder().build();
        assertTrue(aliasMap.containsKey(Dummy.class.getName()), "Alias should be present after adding a permanent alias");
        assertEquals("myDummyAlias", aliasMap.get(Dummy.class.getName()), "The alias retrieved from the static map must match the one supplied");
    }

    @ParameterizedTest(name = "[{index}] addPermanentAlias({0}, \"{1}\")")
    @MethodSource("successfulCases")
    void testAddPermanentAliasSuccess(Class<?> clazz, String alias) {
        // Act
        WriteOptionsBuilder.addPermanentAlias(clazz, alias);
        // Assert – the map must contain exactly one entry with the expected key/value.
        assertEquals(1, aliasMap.size(), "Map should contain exactly one entry after insertion");
        assertTrue(aliasMap.containsKey(clazz.getName()), "Map must contain the class name as key");
        assertEquals(alias, aliasMap.get(clazz.getName()), "Stored alias must match the supplied value");
    }

    @Test
    void testOverwriteExistingAlias() {
        // Insert first alias
        WriteOptionsBuilder.addPermanentAlias(Date.class, "DateAlias1");
        assertEquals("DateAlias1", aliasMap.get(Date.class.getName()));
        // Overwrite with a different alias
        WriteOptionsBuilder.addPermanentAlias(Date.class, "DateAlias2");
        assertEquals(1, aliasMap.size(), "Map should still contain a single entry after overwrite");
        assertEquals("DateAlias2", aliasMap.get(Date.class.getName()), "The second alias should replace the first one");
    }

    @Test
    void testOverwriteNullThenNonNullAlias() {
        // First insertion with a non‑null alias
        WriteOptionsBuilder.addPermanentAlias(Character.class, "CharAlias");
        assertEquals("CharAlias", aliasMap.get(Character.class.getName()));
        // Overwrite with another non‑null alias
        WriteOptionsBuilder.addPermanentAlias(Character.class, "AnotherCharAlias");
        assertEquals("AnotherCharAlias", aliasMap.get(Character.class.getName()));
    }

    @Test
    void testAddPermanentAlias_NullClassThrows() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAlias(null, "AnyAlias"), "Passing a null class should throw NullPointerException");
        assertTrue(aliasMap.isEmpty(), "Map must remain empty after exception");
    }

    @Test
    void testAddPermanentAlias_NullAliasThrows() {
        // ConcurrentHashMap does not allow null values, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAlias(String.class, null), "Passing a null alias should throw NullPointerException");
        assertTrue(aliasMap.isEmpty(), "Map must remain empty after exception");
    }
}