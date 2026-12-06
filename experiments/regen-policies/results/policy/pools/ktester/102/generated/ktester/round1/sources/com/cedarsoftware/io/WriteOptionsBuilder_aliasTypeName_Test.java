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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_aliasTypeName_Test {

    private WriteOptionsBuilder builder;

    /**
     * Global, JVM‑lifetime permanent aliases.
     */
    private static final Map<String, String> PERMANENT_ALIASES = new LinkedHashMap<>();

    // -----------------------------------------------------------------------
    static class DefaultWriteOptions {
        /**
         * Map of fully‑qualified class name → alias.  LinkedHashMap preserves order.
         */
        final Map<String, String> aliasTypeNames = new LinkedHashMap<>();
        // Other option fields from the original library are omitted.
    }

    @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC and avoid accidental reuse
        builder = null;
    }

    /**
     * Test data for normal usage (non‑null class and non‑null alias).
     */
    static Stream<Arguments> normalUsageProvider() {
        return Stream.of(
                Arguments.of("java.util.ArrayList", "ArrayList"),
                Arguments.of("java.lang.String", "Str"));
    }

    /**
     * Test data for null alias handling.
     */
    static Stream<Arguments> nullAliasProvider() {
        return Stream.of(Arguments.of("java.math.BigDecimal", null));
    }

    /**
     * Helper that extracts the internal {@code aliasTypeNames} map from the builder
     * via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getAliasMap() throws Exception {
        // Access the private field "options" inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        // Access the private field "aliasTypeNames" inside DefaultWriteOptions
        Field aliasMapField = optionsObj.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        return (Map<String, String>) aliasMapField.get(optionsObj);
    }

    @Test
    void aliasIsStoredAndMethodIsFluent() throws Exception {
        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(String.class, "StrAlias");
        // Assert fluent return
        assertSame(builder, returned, "aliasTypeName should return the same builder instance");
        // Verify internal map contains the expected entry
        Map<String, String> aliasMap = getAliasMap();
        assertEquals("StrAlias", aliasMap.get(String.class.getName()),
                "Alias should be stored under the fully‑qualified class name");
    }

    @Test
    void aliasCanBeOverwrittenForSameClass() throws Exception {
        // First alias
        builder.aliasTypeName(Integer.class, "IntAlias");
        Map<String, String> aliasMap = getAliasMap();
        assertEquals("IntAlias", aliasMap.get(Integer.class.getName()));
        // Overwrite with a new alias
        builder.aliasTypeName(Integer.class, "NewIntAlias");
        aliasMap = getAliasMap();
        assertEquals("NewIntAlias", aliasMap.get(Integer.class.getName()),
                "Subsequent call should replace the previous alias");
    }

    @Test
    void multipleAliasesAreStoredIndependently() throws Exception {
        builder.aliasTypeName(Double.class, "Dbl")
               .aliasTypeName(Float.class, "Flt");
        Map<String, String> aliasMap = getAliasMap();
        assertAll(
                () -> assertEquals("Dbl", aliasMap.get(Double.class.getName())),
                () -> assertEquals("Flt", aliasMap.get(Float.class.getName()))
        );
    }

    @ParameterizedTest(name = "[{index}] class={0}, alias={1}")
    @MethodSource("normalUsageProvider")
    void aliasTypeName_normalUsage(String className, String alias) throws Exception {
        Class<?> type = Class.forName(className);
        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(type, alias);
        // Assert fluent return
        assertSame(builder, returned, "Method should return the same builder instance");
        // Verify map entry
        Map<String, String> aliasMap = getAliasMap();
        assertEquals(alias, aliasMap.get(className),
                () -> "Alias for " + className + " should be stored as '" + alias + "'");
    }

    @ParameterizedTest(name = "[{index}] class={0}, alias=null")
    @MethodSource("nullAliasProvider")
    void aliasTypeName_nullAlias(String className, String alias) throws Exception {
        Class<?> type = Class.forName(className);
        WriteOptionsBuilder returned = builder.aliasTypeName(type, alias);
        assertSame(builder, returned, "Fluent return expected");
        Map<String, String> aliasMap = getAliasMap();
        assertTrue(aliasMap.containsKey(className), "Map must contain the key for the class");
        assertNull(aliasMap.get(className), "Stored value should be null when alias is null");
    }

    /**
     * Test that passing a null class throws NullPointerException.
     */
    @Test
    void aliasTypeName_nullClass() {
        // Cast null to Class<?> to select the correct overload
        assertThrows(NullPointerException.class,
                () -> builder.aliasTypeName((Class<?>) null, "Anything"),
                "Calling aliasTypeName with a null class should throw NullPointerException");
    }

    /**
     * Test overriding an existing alias for the same class.
     */
    @Test
    void aliasTypeName_overrideExisting() throws Exception {
        Class<?> type = Class.forName("java.util.HashMap");
        // First registration
        builder.aliasTypeName(type, "MapAlias1");
        Map<String, String> aliasMap = getAliasMap();
        assertEquals("MapAlias1", aliasMap.get(type.getName()));
        // Override with a new alias
        builder.aliasTypeName(type, "MapAlias2");
        aliasMap = getAliasMap();
        assertEquals("MapAlias2", aliasMap.get(type.getName()),
                "Second call should replace the previous alias");
    }

    /**
     * Test that insertion order of multiple distinct classes is preserved.
     */
    @Test
    void aliasTypeName_multipleClassesAndOrder() throws Exception {
        Class<?> linkedList = Class.forName("java.util.LinkedList");
        Class<?> stack = Class.forName("java.util.Stack");
        // Insert first entry
        builder.aliasTypeName(linkedList, "LList");
        // Insert second entry
        builder.aliasTypeName(stack, "StackAlias");
        Map<String, String> aliasMap = getAliasMap();
        // Verify both entries exist
        assertAll(
                () -> assertEquals("LList", aliasMap.get(linkedList.getName())),
                () -> assertEquals("StackAlias", aliasMap.get(stack.getName()))
        );
        // Verify order of keys (LinkedHashMap preserves insertion order)
        List<String> expectedOrder = List.of(linkedList.getName(), stack.getName());
        List<String> actualOrder = new ArrayList<>(aliasMap.keySet());
        assertEquals(expectedOrder, actualOrder,
                "Insertion order of alias map keys should be preserved");
    }
}