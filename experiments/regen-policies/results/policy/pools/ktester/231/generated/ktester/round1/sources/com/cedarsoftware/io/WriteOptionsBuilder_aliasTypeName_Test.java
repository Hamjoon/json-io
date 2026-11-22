package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_aliasTypeName_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    private static Stream<Arguments> provideMultipleAliasScenarios() {
        return Stream.of(Arguments.of(ArrayList.class, "ArrayListAlias"), Arguments.of(HashMap.class, "MapAlias"), Arguments.of(LinkedHashMap.class, "LinkedMapAlias"));
    }

    @Test
    void testAliasTypeName_WithClassParameter() {
        // Arrange
        Class<?> type = String.class;
        String alias = "StrAlias";
        // Act
        builder.aliasTypeName(type, alias);
        WriteOptions opts = builder.build();
        // Assert
        assertEquals(alias, opts.getTypeNameAlias(type.getName()), "Alias retrieved via getTypeNameAlias should match the one set");
        assertTrue(opts.aliases().containsKey(type.getName()), "The internal alias map should contain the type name as a key");
        assertEquals(alias, opts.aliases().get(type.getName()), "The internal alias map should store the correct alias value");
    }

    @Test
    void testAliasTypeName_WithStringParameter() {
        // Arrange
        String typeName = "java.util.Map";
        String alias = "MapAlias";
        // Act
        builder.aliasTypeName(typeName, alias);
        WriteOptions opts = builder.build();
        // Assert
        assertEquals(alias, opts.getTypeNameAlias(typeName), "Alias retrieved via getTypeNameAlias should match the one set for a string type name");
        assertTrue(opts.aliases().containsKey(typeName), "The internal alias map should contain the string type name as a key");
        assertEquals(alias, opts.aliases().get(typeName), "The internal alias map should store the correct alias value for the string key");
    }

    @Test
    void testAliasTypeName_OverridesPreviousAlias() {
        // Arrange
        Class<?> type = Integer.class;
        String firstAlias = "IntAlias1";
        String secondAlias = "IntAlias2";
        // Act
        builder.aliasTypeName(type, firstAlias);
        // override
        builder.aliasTypeName(type, secondAlias);
        WriteOptions opts = builder.build();
        // Assert
        assertEquals(secondAlias, opts.getTypeNameAlias(type.getName()), "The later alias should overwrite the earlier one");
        assertEquals(1, opts.aliases().size(), "Only one entry should exist for the given type after overriding");
        assertEquals(secondAlias, opts.aliases().get(type.getName()), "The stored alias should be the most recent one");
    }

    @Test
    void testAliasTypeName_NullClassThrowsNPE() {
        // Arrange
        String alias = "NullTypeAlias";
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.aliasTypeName((Class<?>) null, alias), "Passing a null Class should result in NullPointerException");
    }

    @Test
    void testAliasTypeName_NullAliasIsStoredAndFallbackWorks() {
        // Arrange
        // java.lang.Integer
        Class<?> type = Integer.class;
        // alias is null
        // Act
        builder.aliasTypeName(type, null);
        WriteOptions opts = builder.build();
        // Assert
        // The map should contain the key with a null value
        assertTrue(opts.aliases().containsKey(type.getName()), "Alias map must contain the type name even when alias is null");
        assertNull(opts.aliases().get(type.getName()), "Stored alias value should be null");
        // getTypeNameAlias should fall back to the original type name
        assertEquals(type.getName(), opts.getTypeNameAlias(type.getName()), "When alias is null, getTypeNameAlias should return the original type name");
    }

    @Test
    void testAliasTypeName_FluentChaining() {
        // Arrange
        Class<?> type = HashMap.class;
        String alias = "MapAlias";
        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(type, alias);
        // Assert
        assertSame(builder, returned, "aliasTypeName must return the same builder instance to allow method chaining");
    }

    @Test
    void testAliasesMap_IsUnmodifiable() {
        // Arrange
        builder.aliasTypeName(LinkedList.class, "LinkedAlias");
        WriteOptions opts = builder.build();
        // Act & Assert
        Map<String, String> aliasMap = opts.aliases();
        assertThrows(UnsupportedOperationException.class, () -> aliasMap.put("foo", "bar"), "The map returned by aliases() must be unmodifiable");
    }

    @Test
    void testAliasTypeName_InterfaceAlias() {
        // Arrange
        Class<?> iface = List.class;
        String alias = "ListAlias";
        // Act
        builder.aliasTypeName(iface, alias);
        WriteOptions opts = builder.build();
        // Assert
        assertEquals(alias, opts.getTypeNameAlias(iface.getName()), "Interface types should be aliasable just like concrete classes");
        assertTrue(opts.aliases().containsKey(iface.getName()), "Alias map must contain the interface's fully qualified name");
    }

    @Test
    void testAliasTypeName_ArrayClassAlias() {
        // Arrange
        // JVM name "[I"
        Class<?> arrayClass = int[].class;
        String alias = "IntArrayAlias";
        // Act
        builder.aliasTypeName(arrayClass, alias);
        WriteOptions opts = builder.build();
        // Assert
        // "[I"
        String expectedName = arrayClass.getName();
        assertEquals(alias, opts.getTypeNameAlias(expectedName), "Array class alias should be stored under its internal JVM name");
        assertTrue(opts.aliases().containsKey(expectedName), "Alias map must contain the array class name");
    }

    @ParameterizedTest(name = "{index}: alias {1} for {0}")
    @MethodSource("provideMultipleAliasScenarios")
    void testAliasTypeName_MultipleDistinctAliases(Class<?> type, String alias) {
        // Act
        builder.aliasTypeName(type, alias);
        WriteOptions opts = builder.build();
        // Assert
        assertEquals(alias, opts.getTypeNameAlias(type.getName()), () -> "Alias for " + type.getName() + " should be retrievable");
        assertTrue(opts.aliases().containsKey(type.getName()), () -> "Alias map must contain entry for " + type.getName());
    }
}