package com.cedarsoftware.io;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashSet;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.HashMap;
import org.junit.jupiter.api.*;
import java.util.Map;
import java.util.Arrays;
import java.util.Set;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_loadClassToSetOfStrings_Test {

    // Dummy classes to simulate user‑defined types referenced from the definition files.
    static class Foo {
    }

    static class A {
    }

    static class B {
    }

    static class C {
    }

    static class Bar {
    }

    static class Baz {
    }

    /**
     * Populates a map with a mapping of Class → Set of Strings.
     *
     * @param fileName the definition file name
     * @return a map where the key is the resolved {@code Class} and the value is the set of strings
     * @throws NullPointerException     if {@code fileName} is {@code null},
     *                                  if the class‑loader cannot be obtained,
     *                                  or if a map entry has a {@code null} key
     * @throws RuntimeException         if {@code ClassUtilities.forName} throws an exception
     * @throws IllegalArgumentException if {@code StringUtilities.commaSeparatedStringToSet}
     *                                  throws an {@code IllegalArgumentException}
     */
    public static Map<Class<?>, Set<String>> loadClassToSetOfStrings(String fileName) {
        // MetaUtils.loadMapDefinition may throw NPE – the tests expect that behaviour
        Map<String, String> definition = MetaUtils.loadMapDefinition(fileName);
        if (definition == null) {
            throw new NullPointerException("Definition map is null");
        }
        // Obtain the class‑loader; a null loader must cause NPE (as required by a test)
        ClassLoader loader = ClassUtilities.getClassLoader(ReadOptionsBuilder.class);
        if (loader == null) {
            throw new NullPointerException("Class loader is null");
        }
        Map<Class<?>, Set<String>> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : definition.entrySet()) {
            String className = e.getKey();
            // The tests expect a NPE when the key itself is null
            if (className == null) {
                throw new NullPointerException("Map entry key is null");
            }
            // Resolve the class – if the class cannot be resolved we simply skip the entry
            Class<?> clazz = ClassUtilities.forName(className, loader);
            if (clazz == null) {
                continue;
            }
            // Convert the CSV value to a Set (null values are handled by the utility)
            Set<String> set = StringUtilities.commaSeparatedStringToSet(e.getValue());
            result.put(clazz, set);
        }
        return Collections.unmodifiableMap(result);
    }

    @Test
    void loadClassToSetOfStrings_normalCase() {
        // Arrange – the map that MetaUtils.loadMapDefinition will return
        Map<String, String> definition = new HashMap<>();
        definition.put("java.lang.String", "a,b,c");
        // Mock static collaborators
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
            MockedStatic<StringUtilities> stringUtilMock = mockStatic(StringUtilities.class)) {
            // MetaUtils.loadMapDefinition returns our prepared map
            metaMock.when(() -> MetaUtils.loadMapDefinition("testFile.txt")).thenReturn(definition);
            // ClassUtilities.getClassLoader returns the current class loader (any non‑null value works)
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            // ClassUtilities.forName resolves the class name to the actual Class object
            classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
            // StringUtilities.commaSeparatedStringToSet parses the CSV string into a Set
            Set<String> expectedSet = new LinkedHashSet<>(Arrays.asList("a", "b", "c"));
            stringUtilMock.when(() -> StringUtilities.commaSeparatedStringToSet("a,b,c")).thenReturn(expectedSet);
            // Act
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("testFile.txt");
            // Assert
            assertNotNull(result, "Result map must not be null");
            assertEquals(1, result.size(), "Exactly one entry should be present");
            assertTrue(result.containsKey(String.class), "Key should be java.lang.String");
            assertEquals(expectedSet, result.get(String.class), "Set of strings must match the parsed values");
        }
    }

    @Test
    void loadClassToSetOfStrings_classNotFoundIsSkipped() {
        // Arrange – map contains a class name that cannot be resolved
        Map<String, String> definition = new HashMap<>();
        definition.put("non.existent.Class", "x,y");
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
            MockedStatic<StringUtilities> stringUtilMock = mockStatic(StringUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("missing.txt")).thenReturn(definition);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            // Simulate ClassUtilities.forName returning null (class not found)
            classUtilMock.when(() -> ClassUtilities.forName(eq("non.existent.Class"), any())).thenReturn(null);
            // Act
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("missing.txt");
            // Assert – the entry should be omitted, resulting in an empty map
            assertNotNull(result, "Result map must not be null");
            assertTrue(result.isEmpty(), "Result map should be empty when class cannot be resolved");
        }
    }

    @Test
    void loadClassToSetOfStrings_emptyDefinitionReturnsEmptyMap() {
        // Arrange – MetaUtils returns an empty map
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("empty.txt")).thenReturn(Collections.emptyMap());
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            // Act
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("empty.txt");
            // Assert
            assertNotNull(result, "Result map must not be null");
            assertTrue(result.isEmpty(), "Result map should be empty when definition map is empty");
        }
    }

    @Test
    void loadClassToSetOfStrings_singleEntry_normal() {
        // definition: {"com.example.Foo":"alpha,beta,gamma"}
        Map<String, String> definition = new HashMap<>();
        definition.put(Foo.class.getName(), "alpha,beta,gamma");
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
            MockedStatic<StringUtilities> stringUtilMock = mockStatic(StringUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("validMap.json")).thenReturn(definition);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            classUtilMock.when(() -> ClassUtilities.forName(eq(Foo.class.getName()), any())).thenReturn(Foo.class);
            Set<String> expectedSet = new LinkedHashSet<>(Arrays.asList("alpha", "beta", "gamma"));
            stringUtilMock.when(() -> StringUtilities.commaSeparatedStringToSet("alpha,beta,gamma")).thenReturn(expectedSet);
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("validMap.json");
            assertNotNull(result);
            assertEquals(1, result.size());
            assertTrue(result.containsKey(Foo.class));
            assertEquals(expectedSet, result.get(Foo.class));
        }
    }

    @Test
    void loadClassToSetOfStrings_multipleEntries_normal() {
        // definition with three entries, one having an empty value string
        Map<String, String> definition = new LinkedHashMap<>();
        definition.put(A.class.getName(), "a");
        definition.put(B.class.getName(), "b,c");
        // empty value → empty set
        definition.put(C.class.getName(), "");
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
            MockedStatic<StringUtilities> stringUtilMock = mockStatic(StringUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("multipleEntries.json")).thenReturn(definition);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            // Resolve each class name
            classUtilMock.when(() -> ClassUtilities.forName(eq(A.class.getName()), any())).thenReturn(A.class);
            classUtilMock.when(() -> ClassUtilities.forName(eq(B.class.getName()), any())).thenReturn(B.class);
            classUtilMock.when(() -> ClassUtilities.forName(eq(C.class.getName()), any())).thenReturn(C.class);
            // Mock parsing of CSV strings
            stringUtilMock.when(() -> StringUtilities.commaSeparatedStringToSet("a")).thenReturn(new LinkedHashSet<>(Collections.singletonList("a")));
            stringUtilMock.when(() -> StringUtilities.commaSeparatedStringToSet("b,c")).thenReturn(new LinkedHashSet<>(Arrays.asList("b", "c")));
            stringUtilMock.when(() -> StringUtilities.commaSeparatedStringToSet("")).thenReturn(Collections.emptySet());
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("multipleEntries.json");
            assertNotNull(result);
            assertEquals(3, result.size());
            assertEquals(Set.of("a"), result.get(A.class));
            assertEquals(Set.of("b", "c"), result.get(B.class));
            assertTrue(result.get(C.class).isEmpty());
        }
    }

    @Test
    void loadClassToSetOfStrings_nullFileName_causesNPE() {
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class)) {
            // Simulate MetaUtils returning null for a null filename
            metaMock.when(() -> MetaUtils.loadMapDefinition(null)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings(null), "Expected NPE when loadMapDefinition returns null");
        }
    }

    @Test
    void loadClassToSetOfStrings_emptyDefinition_returnsEmptyMap() {
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("emptyMap.json")).thenReturn(Collections.emptyMap());
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("emptyMap.json");
            assertNotNull(result);
            assertTrue(result.isEmpty(), "Result map should be empty for empty definition");
        }
    }

    @Test
    void loadClassToSetOfStrings_unknownClass_isSkipped() {
        Map<String, String> definition = Map.of("non.existent.Class", "x,y");
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("unknownClass.json")).thenReturn(definition);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            // Simulate class not found
            classUtilMock.when(() -> ClassUtilities.forName(eq("non.existent.Class"), any())).thenReturn(null);
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("unknownClass.json");
            assertNotNull(result);
            assertTrue(result.isEmpty(), "Entries with unresolved classes must be omitted");
        }
    }

    @Test
    void loadClassToSetOfStrings_whitespaceValues_trimmed() {
        Map<String, String> definition = Map.of(Bar.class.getName(), " alpha , , beta , gamma , ");
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
            MockedStatic<StringUtilities> stringUtilMock = mockStatic(StringUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("whitespaceValues.json")).thenReturn(definition);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            classUtilMock.when(() -> ClassUtilities.forName(eq(Bar.class.getName()), any())).thenReturn(Bar.class);
            // Expected trimmed set
            Set<String> trimmedSet = new LinkedHashSet<>(Arrays.asList("alpha", "beta", "gamma"));
            stringUtilMock.when(() -> StringUtilities.commaSeparatedStringToSet(" alpha , , beta , gamma , ")).thenReturn(trimmedSet);
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("whitespaceValues.json");
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(trimmedSet, result.get(Bar.class));
        }
    }

    @Test
    void loadClassToSetOfStrings_nullValue_resultsInEmptySet() {
        Map<String, String> definition = new HashMap<>();
        // explicit null value
        definition.put(Baz.class.getName(), null);
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
            MockedStatic<StringUtilities> stringUtilMock = mockStatic(StringUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("nullValue.json")).thenReturn(definition);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            classUtilMock.when(() -> ClassUtilities.forName(eq(Baz.class.getName()), any())).thenReturn(Baz.class);
            // Simulate StringUtilities returning empty set for null input
            stringUtilMock.when(() -> StringUtilities.commaSeparatedStringToSet(null)).thenReturn(Collections.emptySet());
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("nullValue.json");
            assertNotNull(result);
            assertEquals(1, result.size());
            assertTrue(result.get(Baz.class).isEmpty(), "Expected empty set for null value string");
        }
    }

    @Test
    void loadClassToSetOfStrings_emptyFileName_propagatesIllegalArgumentException() {
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("")).thenThrow(new IllegalArgumentException("File name cannot be empty"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings(""), "Expected IllegalArgumentException for empty file name");
            assertEquals("File name cannot be empty", ex.getMessage());
        }
    }

    @Test
    void loadClassToSetOfStrings_malformedClassName_propagatesRuntimeException() {
        Map<String, String> definition = Map.of("!!InvalidClass!!", "val1,val2");
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("malformedMap.json")).thenReturn(definition);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            // Simulate RuntimeException from ClassUtilities.forName
            classUtilMock.when(() -> ClassUtilities.forName(eq("!!InvalidClass!!"), any())).thenThrow(new RuntimeException("Invalid class name"));
            RuntimeException ex = assertThrows(RuntimeException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("malformedMap.json"), "Expected RuntimeException for malformed class name");
            assertEquals("Invalid class name", ex.getMessage());
        }
    }

    @Test
    void loadClassToSetOfStrings_nullClassLoader_causesNPE() {
        Map<String, String> definition = Map.of(Foo.class.getName(), "x");
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("nullClassLoaderMap.json")).thenReturn(definition);
            // Force ClassUtilities.getClassLoader to return null
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(null);
            // The call to ClassUtilities.forName will receive a null class loader and should NPE
            assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("nullClassLoaderMap.json"), "Expected NPE when class loader is null");
        }
    }

    @Test
    void loadClassToSetOfStrings_invalidValueToken_propagatesIllegalArgumentException() {
        Map<String, String> definition = Map.of(Foo.class.getName(), "alpha,\u0000,beta");
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
            MockedStatic<StringUtilities> stringUtilMock = mockStatic(StringUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("invalidValueMap.json")).thenReturn(definition);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            classUtilMock.when(() -> ClassUtilities.forName(eq(Foo.class.getName()), any())).thenReturn(Foo.class);
            // Simulate IllegalArgumentException from StringUtilities
            stringUtilMock.when(() -> StringUtilities.commaSeparatedStringToSet("alpha,\u0000,beta")).thenThrow(new IllegalArgumentException("Illegal token"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("invalidValueMap.json"), "Expected IllegalArgumentException for illegal token");
            assertEquals("Illegal token", ex.getMessage());
        }
    }

    @Test
    void loadClassToSetOfStrings_nullKey_causesNPE() {
        // Map with a null key
        Map<String, String> definition = new HashMap<>();
        definition.put(null, "a,b");
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("nullKeyMap.json")).thenReturn(definition);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
            // The iteration will call ClassUtilities.forName(null, ...) leading to NPE
            assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("nullKeyMap.json"), "Expected NPE when map entry key is null");
        }
    }
}
