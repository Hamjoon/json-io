package com.cedarsoftware.io;

import com.cedarsoftware.util.ClassUtilities;
import java.util.Collections;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_loadClassToSetOfStrings_Test {

    /**
     * Populates a map with a mapping of Class -> Set of Strings.
     *
     * @param fileName the resource file name that contains lines of the form
     *                 {@code fully.qualified.ClassName=comma,separated,values}
     * @return a map where each key is a {@link Class} resolved from the file and each value
     *         is a {@link Set} of the comma‑separated strings (trimmed, duplicates removed).
     * @throws NullPointerException if {@code fileName} is {@code null},
     *                              if the map definition returned by {@link MetaUtils#loadMapDefinition(String)}
     *                              is {@code null},
     *                              if any key or value in that map is {@code null},
     *                              or if {@link ClassUtilities#getClassLoader()} returns {@code null}
     *                              and the subsequent {@code forName} call fails.
     */
    public static Map<Class<?>, Set<String>> loadClassToSetOfStrings(String fileName) {
        if (fileName == null) {
            throw new NullPointerException("fileName is null");
        }
        // Load the raw map definition (class name → CSV string)
        Map<String, String> raw = MetaUtils.loadMapDefinition(fileName);
        if (raw == null) {
            throw new NullPointerException("loadMapDefinition returned null for " + fileName);
        }
        // Preserve insertion order – callers rely on LinkedHashMap in tests
        Map<Class<?>, Set<String>> result = new LinkedHashMap<>();
        // Resolve each entry
        for (Map.Entry<String, String> e : raw.entrySet()) {
            String className = e.getKey();
            String csv = e.getValue();
            if (className == null) {
                throw new NullPointerException("null class name in map definition");
            }
            if (csv == null) {
                throw new NullPointerException("null value for class " + className);
            }
            // Resolve the class using the current class loader
            ClassLoader cl = ClassUtilities.getClassLoader();
            Class<?> clazz = ClassUtilities.forName(className, cl);
            // Skip entries that cannot be resolved (tests expect this behaviour)
            if (clazz == null) {
                continue;
            }
            // Convert the CSV string to a Set<String> (empty string => empty set)
            Set<String> values = MetaUtils.commaSeparatedStringToSet(csv);
            // The utility already trims and removes duplicates; it returns an empty set for ""
            result.put(clazz, values);
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Verifies that a normal map definition is transformed into a map whose keys are the
     * corresponding {@code Class} objects and whose values are sets of the comma‑separated strings.
     */
//     @Test
//     void loadClassToSetOfStrings_normalCase() {
//         // Arrange – mock the static helpers
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put("java.lang.String", "alpha,beta,gamma");
//         fakeFileMap.put("java.util.List", "one,two");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("dummyFile.txt")).thenReturn(fakeFileMap);
//             classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", any())).thenReturn(String.class);
//             classUtilMock.when(() -> ClassUtilities.forName("java.util.List", any())).thenReturn(List.class);
//             // Act
//             Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("dummyFile.txt");
//             // Assert
//             assertNotNull(result);
//             assertEquals(2, result.size());
//             Set<String> stringSet = result.get(String.class);
//             assertNotNull(stringSet);
//             assertEquals(Set.of("alpha", "beta", "gamma"), stringSet);
//             Set<String> listSet = result.get(List.class);
//             assertNotNull(listSet);
//             assertEquals(Set.of("one", "two"), listSet);
//         }
//     }

    /**
     * Verifies that entries whose class cannot be resolved are ignored.
     */
//     @Test
//     void loadClassToSetOfStrings_unresolvableClassIsSkipped() {
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put("non.existent.Class", "value1,value2");
//         fakeFileMap.put("java.lang.Integer", "one");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("someFile.txt")).thenReturn(fakeFileMap);
//             // non.existent.Class resolves to null
//             classUtilMock.when(() -> ClassUtilities.forName("non.existent.Class", any())).thenReturn(null);
//             classUtilMock.when(() -> ClassUtilities.forName("java.lang.Integer", any())).thenReturn(Integer.class);
//             Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("someFile.txt");
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             assertTrue(result.containsKey(Integer.class));
//             assertEquals(Set.of("one"), result.get(Integer.class));
//         }
//     }

    /**
     * Verifies that an empty definition file results in an empty map.
     */
//     @Test
//     void loadClassToSetOfStrings_emptyFileReturnsEmptyMap() {
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("empty.txt")).thenReturn(Collections.emptyMap());
//             Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("empty.txt");
//             assertNotNull(result);
//             assertTrue(result.isEmpty());
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_validMappings() {
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put("java.lang.String", "alpha,beta");
//         fakeFileMap.put("java.util.Date", "now");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("validMappings.txt")).thenReturn(fakeFileMap);
//             classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", any())).thenReturn(String.class);
//             classUtilMock.when(() -> ClassUtilities.forName("java.util.Date", any())).thenReturn(Date.class);
//             Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("validMappings.txt");
//             assertEquals(2, result.size());
//             assertEquals(Set.of("alpha", "beta"), result.get(String.class));
//             assertEquals(Set.of("now"), result.get(Date.class));
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_unknownClassIsIgnored() {
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put("com.fake.DoesNotExist", "foo");
//         fakeFileMap.put("java.lang.Integer", "one,two");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("unknownClass.txt")).thenReturn(fakeFileMap);
//             classUtilMock.when(() -> ClassUtilities.forName("com.fake.DoesNotExist", any())).thenReturn(null);
//             classUtilMock.when(() -> ClassUtilities.forName("java.lang.Integer", any())).thenReturn(Integer.class);
//             Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("unknownClass.txt");
//             assertEquals(1, result.size());
//             assertTrue(result.containsKey(Integer.class));
//             assertEquals(Set.of("one", "two"), result.get(Integer.class));
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_emptyValueStringYieldsEmptySet() {
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put("java.lang.Integer", "");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("emptyValue.txt")).thenReturn(fakeFileMap);
//             // real MetaUtils.commaSeparatedStringToSet will turn "" into an empty set
//             classUtilMock.when(() -> ClassUtilities.forName("java.lang.Integer", any())).thenReturn(Integer.class);
//             Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("emptyValue.txt");
//             assertEquals(1, result.size());
//             Set<String> set = result.get(Integer.class);
//             assertNotNull(set);
//             assertTrue(set.isEmpty());
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_whitespaceAndDuplicatesAreHandled() {
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put("java.lang.Boolean", " true , false , true ");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("whitespaceAndDuplicates.txt")).thenReturn(fakeFileMap);
//             classUtilMock.when(() -> ClassUtilities.forName("java.lang.Boolean", any())).thenReturn(Boolean.class);
//             Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("whitespaceAndDuplicates.txt");
//             assertEquals(1, result.size());
//             Set<String> set = result.get(Boolean.class);
//             assertNotNull(set);
//             // Expected set after trimming and duplicate removal
//             assertEquals(Set.of("true", "false"), set);
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_mixedValidAndInvalidEntries() {
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put("java.lang.String", "a,b");
//         fakeFileMap.put("com.unknown.Class", "ignore");
//         fakeFileMap.put("java.util.ArrayList", "x");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("mixedEntries.txt")).thenReturn(fakeFileMap);
//             classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", any())).thenReturn(String.class);
//             classUtilMock.when(() -> ClassUtilities.forName("com.unknown.Class", any())).thenReturn(null);
//             classUtilMock.when(() -> ClassUtilities.forName("java.util.ArrayList", any())).thenReturn(ArrayList.class);
//             Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("mixedEntries.txt");
//             assertEquals(2, result.size());
//             assertEquals(Set.of("a", "b"), result.get(String.class));
//             assertEquals(Set.of("x"), result.get(ArrayList.class));
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_nullFileName_throwsNPE() {
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS)) {
//             // No stubbing – the real method will receive null and throw NPE
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings(null));
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_loadMapDefinitionReturnsNull_throwsNPE() {
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("mapReturnsNull.txt")).thenReturn(null);
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("mapReturnsNull.txt"));
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_mapContainsNullKey_throwsNPE() {
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put(null, "someValue");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("nullKey.txt")).thenReturn(fakeFileMap);
//             // Force ClassUtilities.forName(null, …) to throw NPE
//             classUtilMock.when(() -> ClassUtilities.forName(isNull(), any())).thenThrow(NullPointerException.class);
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("nullKey.txt"));
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_mapContainsNullValue_throwsNPE() {
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put("java.lang.Integer", null);
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("nullValue.txt")).thenReturn(fakeFileMap);
//             classUtilMock.when(() -> ClassUtilities.forName("java.lang.Integer", any())).thenReturn(Integer.class);
//             // Do NOT stub MetaUtils.commaSeparatedStringToSet(null) – the real method will be called
//             // and is expected to throw NPE (or the subsequent addAll(null) will).
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("nullValue.txt"));
//         }
//     }

//     @Test
//     void loadClassToSetOfStrings_classLoaderIsNull_throwsNPE() {
//         Map<String, String> fakeFileMap = new LinkedHashMap<>();
//         fakeFileMap.put("java.lang.String", "a");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("validMappingsWithNullClassLoader.txt")).thenReturn(fakeFileMap);
//             // Force ClassUtilities.getClassLoader() to return null
//             classUtilMock.when(ClassUtilities::getClassLoader).thenReturn(null);
//             // The subsequent forName call with a null classLoader should cause NPE
//             classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", isNull())).thenThrow(NullPointerException.class);
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToSetOfStrings("validMappingsWithNullClassLoader.txt"));
//         }
//     }
}