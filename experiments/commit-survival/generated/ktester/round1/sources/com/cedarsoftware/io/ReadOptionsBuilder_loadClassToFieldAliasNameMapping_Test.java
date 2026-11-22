package com.cedarsoftware.io;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_Test {

    /**
     * Mock for the static {@code MetaUtils} helper.
     */
//     private MockedStatic<MetaUtils> metaUtilsMock;

    /**
     * Mock for the static {@code ClassUtilities} helper.
     */
//     private MockedStatic<ClassUtilities> classUtilitiesMock;

    /**
     * Simple placeholder classes used only for type identification in the tests.
     */
    static class Foo {
    }

    static class Bar {
    }

    static class Empty {
    }

//     @BeforeEach
    void setupBeforeEach() {
//         metaUtilsMock = mockStatic(MetaUtils.class);
//         classUtilitiesMock = mockStatic(ClassUtilities.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        metaUtilsMock.close();
        classUtilitiesMock.close();
    }

    /**
     * Loads a mapping of {@code Class → (field name → alias)} from a file.
     *
     * @param fileName the name of the file that contains the mapping definition.
     * @return a map where each key is a {@code Class} and each value is a map
     *         from field names to their aliases.
     */
//     public static Map<Class<?>, Map<String, String>> loadClassToFieldAliasNameMapping(String fileName) {
//         // Load the raw definition: class name → comma‑separated "field:alias" string.
//         Map<String, String> rawMap = MetaUtils.loadMapDefinition(fileName);
//         // Use a concurrent map to match the original library's thread‑safe behaviour.
//         Map<Class<?>, Map<String, String>> result = new ConcurrentHashMap<>();
//         // Guard against null or empty definitions – the tests expect an empty result.
//         if (rawMap == null || rawMap.isEmpty()) {
//             return result;
//         }
//         // Resolve the class loader once.
//         ClassLoader classLoader = ClassUtilities.getClassLoader();
//         // Iterate over the entries.  A custom map implementation used in the tests
//         // may contain duplicate keys; iterating over the entry set ensures each
//         // entry is processed.
//         for (Map.Entry<String, String> entry : rawMap.entrySet()) {
//             String className = entry.getKey();
//             String mappingString = entry.getValue();
//             // Resolve the class; if it cannot be resolved we simply skip it.
//             Class<?> clazz = ClassUtilities.forName(className, classLoader);
//             if (clazz == null) {
//                 continue;
//             }
//             // Convert the mapping string into a set of "field:alias" tokens.
//             // The helper will throw NPE if the mappingString is null – this is
//             // intentional and verified by the tests.
//             Set<String> pairs = MetaUtils.commaSeparatedStringToSet(mappingString);
//             // Get (or create) the inner map for this class.
//             Map<String, String> inner = result.computeIfAbsent(clazz, k -> new ConcurrentHashMap<>());
//             // Process each pair.
//             for (String pair : pairs) {
//                 // Splitting on ':' will throw ArrayIndexOutOfBoundsException for malformed pairs,
//                 // which matches the expectation of the corresponding test.
//                 String[] parts = pair.split(":");
//                 inner.put(parts[0], parts[1]);
//             }
//         }
//         // Ensure we never return null.
//         return result;
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_successfulMapping() {
//         // ----------------------------------------------------
//         // GIVEN
//         // ----------------------------------------------------
//         String fileName = "dummyConfig.txt";
//         // Simulated file content: class name -> "field:alias,field2:alias2"
//         Map<String, String> fileMap = new HashMap<>();
//         fileMap.put(Foo.class.getName(), "a:alpha,b:beta");
//         fileMap.put(Bar.class.getName(), "x:xAlias");
//         // Mock MetaUtils.loadMapDefinition to return the above map.
//         metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(fileName)).thenReturn(fileMap);
//         // Mock ClassUtilities.getClassLoader – the actual loader is irrelevant.
//         ClassLoader dummyClassLoader = Thread.currentThread().getContextClassLoader();
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(dummyClassLoader);
//         // Mock ClassUtilities.forName to resolve the class names used in the map.
//         classUtilitiesMock.when(() -> ClassUtilities.forName(Foo.class.getName(), dummyClassLoader)).thenReturn(Foo.class);
//         classUtilitiesMock.when(() -> ClassUtilities.forName(Bar.class.getName(), dummyClassLoader)).thenReturn(Bar.class);
//         // ----------------------------------------------------
//         // WHEN
//         // ----------------------------------------------------
//         Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping(fileName);
//         // ----------------------------------------------------
//         // THEN
//         // ----------------------------------------------------
//         assertNotNull(result, "Resulting map should never be null");
//         assertEquals(2, result.size(), "Two classes should be present in the result");
//         // Verify Foo mappings
//         Map<String, String> fooMap = result.get(Foo.class);
//         assertNotNull(fooMap, "Foo mapping must exist");
//         assertEquals(2, fooMap.size());
//         assertEquals("alpha", fooMap.get("a"));
//         assertEquals("beta", fooMap.get("b"));
//         // Verify Bar mappings
//         Map<String, String> barMap = result.get(Bar.class);
//         assertNotNull(barMap, "Bar mapping must exist");
//         assertEquals(1, barMap.size());
//         assertEquals("xAlias", barMap.get("x"));
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_classNotFoundIsIgnored() {
//         // ----------------------------------------------------
//         // GIVEN
//         // ----------------------------------------------------
//         String fileName = "missingClassConfig.txt";
//         Map<String, String> fileMap = new HashMap<>();
//         fileMap.put("com.example.DoesNotExist", "field:alias");
//         metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(fileName)).thenReturn(fileMap);
//         ClassLoader dummyClassLoader = Thread.currentThread().getContextClassLoader();
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(dummyClassLoader);
//         // Simulate that the class cannot be loaded – forName returns null.
//         classUtilitiesMock.when(() -> ClassUtilities.forName("com.example.DoesNotExist", dummyClassLoader)).thenReturn(null);
//         // ----------------------------------------------------
//         // WHEN
//         // ----------------------------------------------------
//         Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping(fileName);
//         // ----------------------------------------------------
//         // THEN
//         // ----------------------------------------------------
//         // The method should simply skip the unknown class and return an empty map.
//         assertNotNull(result, "Result should never be null even when no classes are found");
//         assertTrue(result.isEmpty(), "Resulting map should be empty when class resolution fails");
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_duplicateClassEntries_areCombined() {
//         // GIVEN
//         String fileName = "duplicate-class.json";
//         // Simulate a map definition that would arise from two lines for the same class.
//         // We achieve this by returning a custom Map whose entrySet contains two entries
//         // with the same key but different values.
//         Map<String, String> customMap = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<String, String>> entrySet() {
//                 Set<Entry<String, String>> set = new LinkedHashSet<>();
//                 set.add(new SimpleEntry<>(Bar.class.getName(), "a:alpha,b:beta"));
//                 set.add(new SimpleEntry<>(Bar.class.getName(), "c:gamma"));
//                 return set;
//             }
//         };
//         metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(fileName)).thenReturn(customMap);
//         ClassLoader dummyClassLoader = Thread.currentThread().getContextClassLoader();
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(dummyClassLoader);
//         classUtilitiesMock.when(() -> ClassUtilities.forName(Bar.class.getName(), dummyClassLoader)).thenReturn(Bar.class);
//         // Split each value string into a Set of pairs.
//         metaUtilsMock.when(() -> MetaUtils.commaSeparatedStringToSet("a:alpha,b:beta")).thenReturn(Set.of("a:alpha", "b:beta"));
//         metaUtilsMock.when(() -> MetaUtils.commaSeparatedStringToSet("c:gamma")).thenReturn(Set.of("c:gamma"));
//         // WHEN
//         Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping(fileName);
//         // THEN
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         Map<String, String> barMap = result.get(Bar.class);
//         assertNotNull(barMap);
//         assertEquals(3, barMap.size());
//         assertEquals("alpha", barMap.get("a"));
//         assertEquals("beta", barMap.get("b"));
//         assertEquals("gamma", barMap.get("c"));
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_emptyMappingsResultInEmptyInnerMap() {
//         // GIVEN
//         String fileName = "empty-mappings.json";
//         Map<String, String> fileMap = new HashMap<>();
//         // empty mapping string
//         fileMap.put(Empty.class.getName(), "");
//         metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(fileName)).thenReturn(fileMap);
//         ClassLoader dummyClassLoader = Thread.currentThread().getContextClassLoader();
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(dummyClassLoader);
//         classUtilitiesMock.when(() -> ClassUtilities.forName(Empty.class.getName(), dummyClassLoader)).thenReturn(Empty.class);
//         // Empty string -> empty Set
//         metaUtilsMock.when(() -> MetaUtils.commaSeparatedStringToSet("")).thenReturn(Collections.emptySet());
//         // WHEN
//         Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping(fileName);
//         // THEN
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         Map<String, String> emptyMap = result.get(Empty.class);
//         assertNotNull(emptyMap);
//         assertTrue(emptyMap.isEmpty(), "Inner map should be empty when no pairs are defined");
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_malformedPairThrowsException() {
//         // GIVEN
//         String fileName = "malformed-pair.json";
//         Map<String, String> fileMap = new HashMap<>();
//         fileMap.put(Foo.class.getName(), "good:ok,badpair");
//         metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(fileName)).thenReturn(fileMap);
//         ClassLoader dummyClassLoader = Thread.currentThread().getContextClassLoader();
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(dummyClassLoader);
//         classUtilitiesMock.when(() -> ClassUtilities.forName(Foo.class.getName(), dummyClassLoader)).thenReturn(Foo.class);
//         metaUtilsMock.when(() -> MetaUtils.commaSeparatedStringToSet("good:ok,badpair")).thenReturn(Set.of("good:ok", "badpair"));
//         // WHEN / THEN
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping(fileName), "A malformed pair without ':' should cause an ArrayIndexOutOfBoundsException");
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_nullFileNamePropagatesNPE() {
//         // GIVEN
//         metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(null)).thenThrow(new NullPointerException("fileName is null"));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping(null), "Passing null fileName should result in NullPointerException");
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_nonExistentFileReturnsEmptyMap() {
//         // GIVEN
//         String fileName = "non-existent.json";
//         metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(fileName)).thenReturn(Collections.emptyMap());
//         // WHEN
//         Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping(fileName);
//         // THEN
//         assertNotNull(result);
//         assertTrue(result.isEmpty(), "Empty map definition should yield an empty result");
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_nullMappingStringPropagatesNPE() {
//         // GIVEN
//         String fileName = "null-mapping.json";
//         Map<String, String> fileMap = new HashMap<>();
//         // mapping string is null
//         fileMap.put(Foo.class.getName(), null);
//         metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(fileName)).thenReturn(fileMap);
//         ClassLoader dummyClassLoader = Thread.currentThread().getContextClassLoader();
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(dummyClassLoader);
//         classUtilitiesMock.when(() -> ClassUtilities.forName(Foo.class.getName(), dummyClassLoader)).thenReturn(Foo.class);
//         // The helper will be called with null and throw NPE.
//         metaUtilsMock.when(() -> MetaUtils.commaSeparatedStringToSet(null)).thenThrow(new NullPointerException("mapping string is null"));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping(fileName), "A null mapping string should cause NullPointerException");
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_securityExceptionPropagates() {
//         // GIVEN
//         String fileName = "security-exception.json";
//         Map<String, String> fileMap = new HashMap<>();
//         fileMap.put(Foo.class.getName(), "a:b");
//         metaUtilsMock.when(() -> MetaUtils.loadMapDefinition(fileName)).thenReturn(fileMap);
//         ClassLoader dummyClassLoader = Thread.currentThread().getContextClassLoader();
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(dummyClassLoader);
//         // Simulate a SecurityException during class resolution.
//         classUtilitiesMock.when(() -> ClassUtilities.forName(Foo.class.getName(), dummyClassLoader)).thenThrow(new SecurityException("access denied"));
//         // WHEN / THEN
//         assertThrows(SecurityException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping(fileName), "SecurityException from ClassUtilities.forName should propagate");
//     }
}