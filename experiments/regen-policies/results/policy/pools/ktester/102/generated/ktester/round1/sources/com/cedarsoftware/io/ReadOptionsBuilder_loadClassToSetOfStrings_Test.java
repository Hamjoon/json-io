package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_loadClassToSetOfStrings_Test {

    /* --------------------------------------------------------------------- */
    private MockedStatic<MetaUtils> metaUtilsMock;

    private MockedStatic<ClassUtilities> classUtilitiesMock;

    private MockedStatic<StringUtilities> stringUtilitiesMock;

    /* --------------------------------------------------------------------- */
    static class Foo {
    }

    static class Bar {
    }

    /* --------------------------------------------------------------------- */
    static class MyClass {
    }

    static class FirstClass {
    }

    static class SecondClass {
    }

    static class TrimClass {
    }

    static class DuplicateClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        metaUtilsMock = mockStatic(MetaUtils.class);
        classUtilitiesMock = mockStatic(ClassUtilities.class);
        stringUtilitiesMock = mockStatic(StringUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close all static mocks to avoid leakage between tests.
        if (metaUtilsMock != null)
            metaUtilsMock.close();
        if (classUtilitiesMock != null)
            classUtilitiesMock.close();
        if (stringUtilitiesMock != null)
            stringUtilitiesMock.close();
    }

    /* --------------------------------------------------------------------- */
    private static ClassLoader dummyClassLoader() {
        return Thread.currentThread().getContextClassLoader();
    }

    private static Stream<Arguments> validClassEntriesProvider() {
        return Stream.of(// case 1 – single entry with three values
        Arguments.of("src/test/resources/map1.txt", Map.of(MyClass.class, Set.of("alpha", "beta", "gamma"))), // case 2 – two entries
        Arguments.of("src/test/resources/map2.txt", Map.of(FirstClass.class, Set.of("one"), SecondClass.class, Set.of("x", "y"))), // case 3 – empty value string
        Arguments.of("src/test/resources/map3.txt", Map.of(TrimClass.class, Collections.emptySet())), // case 4 – duplicate tokens with whitespace
        Arguments.of("src/test/resources/map4.txt", Map.of(DuplicateClass.class, Set.of("dup"))));
    }

    @Test
    void loadClassToSetOfStrings_normalCase() {
        // -------------------------------------------------------------
        // GIVEN – a map definition file that contains two class entries
        // -------------------------------------------------------------
        Map<String, String> fakeFileMap = new LinkedHashMap<>();
        fakeFileMap.put(Foo.class.getName(), "alpha,beta");
        fakeFileMap.put(Bar.class.getName(), "gamma");
        // Mock the static utilities
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("dummyFile.txt")).thenReturn(fakeFileMap);
        ClassLoader dummyLoader = Thread.currentThread().getContextClassLoader();
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyLoader);
        classUtilitiesMock.when(() -> ClassUtilities.forName(Foo.class.getName(), dummyLoader)).thenReturn(Foo.class);
        classUtilitiesMock.when(() -> ClassUtilities.forName(Bar.class.getName(), dummyLoader)).thenReturn(Bar.class);
        stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet("alpha,beta")).thenReturn(new HashSet<>(Arrays.asList("alpha", "beta")));
        stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet("gamma")).thenReturn(Collections.singleton("gamma"));
        // -------------------------------------------------------------
        // WHEN – the method under test is invoked
        // -------------------------------------------------------------
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("dummyFile.txt");
        // -------------------------------------------------------------
        // THEN – the map contains the expected entries
        // -------------------------------------------------------------
        assertNotNull(result, "Result map must not be null");
        assertEquals(2, result.size(), "Result map should contain two class entries");
        Set<String> fooSet = result.get(Foo.class);
        assertNotNull(fooSet, "Foo entry must be present");
        assertEquals(Set.of("alpha", "beta"), fooSet, "Foo's string set is incorrect");
        Set<String> barSet = result.get(Bar.class);
        assertNotNull(barSet, "Bar entry must be present");
        assertEquals(Set.of("gamma"), barSet, "Bar's string set is incorrect");
    }

    @Test
    void loadClassToSetOfStrings_skipsMissingClass() {
        // -------------------------------------------------------------
        // GIVEN – a map where the class cannot be resolved
        // -------------------------------------------------------------
        Map<String, String> fakeFileMap = new LinkedHashMap<>();
        fakeFileMap.put("com.example.DoesNotExist", "one,two");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("missingClass.txt")).thenReturn(fakeFileMap);
        ClassLoader dummyLoader = Thread.currentThread().getContextClassLoader();
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyLoader);
        // Simulate ClassUtilities.forName returning null for the unknown class
        classUtilitiesMock.when(() -> ClassUtilities.forName("com.example.DoesNotExist", dummyLoader)).thenReturn(null);
        // -------------------------------------------------------------
        // WHEN – the method under test is invoked
        // -------------------------------------------------------------
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("missingClass.txt");
        // -------------------------------------------------------------
        // THEN – the result map is empty because the class could not be loaded
        // -------------------------------------------------------------
        assertNotNull(result, "Result map must not be null");
        assertTrue(result.isEmpty(), "Result map should be empty when class cannot be resolved");
    }

    @Test
    void loadClassToSetOfStrings_emptyFileReturnsEmptyMap() {
        // -------------------------------------------------------------
        // GIVEN – an empty map definition (file exists but contains nothing)
        // -------------------------------------------------------------
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("empty.txt")).thenReturn(Collections.emptyMap());
        // The method will still ask for a class loader, mock it anyway.
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(Thread.currentThread().getContextClassLoader());
        // -------------------------------------------------------------
        // WHEN
        // -------------------------------------------------------------
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("empty.txt");
        // -------------------------------------------------------------
        // THEN
        // -------------------------------------------------------------
        assertNotNull(result, "Result map must not be null");
        assertTrue(result.isEmpty(), "Result map should be empty for an empty definition file");
    }

    @Test
    void loadClassToSetOfStrings_normalCase_singleEntry() {
        // GIVEN – a file with a single valid entry
        Map<String, String> fileMap = new LinkedHashMap<>();
        fileMap.put(MyClass.class.getName(), "alpha,beta,gamma");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("src/test/resources/map1.txt")).thenReturn(fileMap);
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyClassLoader());
        classUtilitiesMock.when(() -> ClassUtilities.forName(MyClass.class.getName(), dummyClassLoader())).thenReturn(MyClass.class);
        stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet("alpha,beta,gamma")).thenReturn(Set.of("alpha", "beta", "gamma"));
        // WHEN
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("src/test/resources/map1.txt");
        // THEN
        assertEquals(1, result.size());
        assertEquals(Set.of("alpha", "beta", "gamma"), result.get(MyClass.class));
    }

    @Test
    void loadClassToSetOfStrings_normalCase_multipleEntries() {
        // GIVEN – two distinct entries
        Map<String, String> fileMap = new LinkedHashMap<>();
        fileMap.put(FirstClass.class.getName(), "one");
        fileMap.put(SecondClass.class.getName(), "x,y");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("src/test/resources/map2.txt")).thenReturn(fileMap);
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyClassLoader());
        classUtilitiesMock.when(() -> ClassUtilities.forName(FirstClass.class.getName(), dummyClassLoader())).thenReturn(FirstClass.class);
        classUtilitiesMock.when(() -> ClassUtilities.forName(SecondClass.class.getName(), dummyClassLoader())).thenReturn(SecondClass.class);
        stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet("one")).thenReturn(Set.of("one"));
        stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet("x,y")).thenReturn(Set.of("x", "y"));
        // WHEN
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("src/test/resources/map2.txt");
        // THEN
        assertEquals(2, result.size());
        assertEquals(Set.of("one"), result.get(FirstClass.class));
        assertEquals(Set.of("x", "y"), result.get(SecondClass.class));
    }

    @Test
    void loadClassToSetOfStrings_emptyValueStringProducesEmptySet() {
        // GIVEN – entry with empty value
        Map<String, String> fileMap = new LinkedHashMap<>();
        fileMap.put(TrimClass.class.getName(), "");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("src/test/resources/map3.txt")).thenReturn(fileMap);
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyClassLoader());
        classUtilitiesMock.when(() -> ClassUtilities.forName(TrimClass.class.getName(), dummyClassLoader())).thenReturn(TrimClass.class);
        stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet("")).thenReturn(Collections.emptySet());
        // WHEN
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("src/test/resources/map3.txt");
        // THEN
        assertEquals(1, result.size());
        assertTrue(result.get(TrimClass.class).isEmpty(), "Expected empty Set for empty value string");
    }

    @Test
    void loadClassToSetOfStrings_duplicateTokensAndWhitespaceAreNormalized() {
        // GIVEN – value string with duplicates and surrounding spaces
        Map<String, String> fileMap = new LinkedHashMap<>();
        fileMap.put(DuplicateClass.class.getName(), " dup , dup ");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("src/test/resources/map4.txt")).thenReturn(fileMap);
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyClassLoader());
        classUtilitiesMock.when(() -> ClassUtilities.forName(DuplicateClass.class.getName(), dummyClassLoader())).thenReturn(DuplicateClass.class);
        // The utility is expected to trim and deduplicate; we mock the final Set.
        stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet(" dup , dup ")).thenReturn(Set.of("dup"));
        // WHEN
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("src/test/resources/map4.txt");
        // THEN
        assertEquals(1, result.size());
        assertEquals(Set.of("dup"), result.get(DuplicateClass.class));
    }

    @Test
    void loadClassToSetOfStrings_nullFileName_throwsNPE() {
        // GIVEN – null argument; MetaUtils will throw NPE
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(null)).thenThrow(NullPointerException.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings(null), "Calling with null fileName should propagate NullPointerException");
    }

    @Test
    void loadClassToSetOfStrings_mapContainsNullKey_throwsNPE() {
        // GIVEN – map with a null key
        Map<String, String> fileMap = new LinkedHashMap<>();
        fileMap.put(null, "value");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("src/test/resources/mapWithNullKey.txt")).thenReturn(fileMap);
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyClassLoader());
        // forName(null, ...) will throw NPE
        classUtilitiesMock.when(() -> ClassUtilities.forName(null, dummyClassLoader())).thenThrow(NullPointerException.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("src/test/resources/mapWithNullKey.txt"));
    }

    @Test
    void loadClassToSetOfStrings_mapContainsNullValue_throwsNPE() {
        // GIVEN – map with a null value
        Map<String, String> fileMap = new LinkedHashMap<>();
        fileMap.put(MyClass.class.getName(), null);
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("src/test/resources/mapWithNullValue.txt")).thenReturn(fileMap);
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyClassLoader());
        classUtilitiesMock.when(() -> ClassUtilities.forName(MyClass.class.getName(), dummyClassLoader())).thenReturn(MyClass.class);
        // StringUtilities will throw NPE when passed null
        stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet(null)).thenThrow(NullPointerException.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("src/test/resources/mapWithNullValue.txt"));
    }

    @Test
    void loadClassToSetOfStrings_classNameCannotBeResolved_throwsClassNotFoundException() {
        // GIVEN – forName throws ClassNotFoundException
        Map<String, String> fileMap = new LinkedHashMap<>();
        fileMap.put("com.example.DoesNotExist", "a,b");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("src/test/resources/mapWithBadClass.txt")).thenReturn(fileMap);
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyClassLoader());
        classUtilitiesMock.when(() -> ClassUtilities.forName("com.example.DoesNotExist", dummyClassLoader())).thenThrow(ClassNotFoundException.class);
        // WHEN / THEN
        assertThrows(ClassNotFoundException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("src/test/resources/mapWithBadClass.txt"));
    }

    @Test
    void loadClassToSetOfStrings_valueStringParsingError_throwsIllegalArgumentException() {
        // GIVEN – StringUtilities throws IllegalArgumentException for malformed value
        Map<String, String> fileMap = new LinkedHashMap<>();
        fileMap.put(MyClass.class.getName(), "bad,value,");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("src/test/resources/mapWithInvalidValue.txt")).thenReturn(fileMap);
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyClassLoader());
        classUtilitiesMock.when(() -> ClassUtilities.forName(MyClass.class.getName(), dummyClassLoader())).thenReturn(MyClass.class);
        stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet("bad,value,")).thenThrow(IllegalArgumentException.class);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("src/test/resources/mapWithInvalidValue.txt"));
    }

    @ParameterizedTest(name = "loadClassToSetOfStrings valid case [{index}]")
    @MethodSource("validClassEntriesProvider")
    void loadClassToSetOfStrings_validCases(String fileName, Map<Class<?>, Set<String>> expected) {
        // -------------------------------------------------------------
        // GIVEN – build a fake file map based on the expected map
        // -------------------------------------------------------------
        Map<String, String> fakeFileMap = new LinkedHashMap<>();
        expected.forEach((clazz, set) -> {
            // reverse‑engineer a comma‑separated string (order does not matter)
            String csv = String.join(",", set);
            fakeFileMap.put(clazz.getName(), csv);
        });
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(fileName)).thenReturn(fakeFileMap);
        classUtilitiesMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(dummyClassLoader());
        // Mock ClassUtilities.forName for each class name
        expected.keySet().forEach(c -> classUtilitiesMock.when(() -> ClassUtilities.forName(c.getName(), dummyClassLoader())).thenReturn(c));
        // Mock StringUtilities for each CSV value
        expected.forEach((c, set) -> {
            String csv = String.join(",", set);
            // For the empty set case we need to pass the empty string
            stringUtilitiesMock.when(() -> StringUtilities.commaSeparatedStringToSet(csv)).thenReturn(set);
        });
        // -------------------------------------------------------------
        // WHEN
        // -------------------------------------------------------------
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(fileName);
        // -------------------------------------------------------------
        // THEN
        // -------------------------------------------------------------
        assertEquals(expected.size(), result.size(), "Result map size mismatch");
        expected.forEach((clazz, set) -> assertEquals(set, result.get(clazz), "Mismatch for class " + clazz.getSimpleName()));
    }
}