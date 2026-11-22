package com.cedarsoftware.io;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Collections;

// @ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_Test {

    /**
     * Simple classes used in the tests – they do not need any behaviour.
     */
    static class Foo {
    }

    static class Bar {
    }

    static class Dup {
    }

    static class EmptyClass {
    }

    static class White {
    }

    /**
     * Load a mapping file that defines, for each class, a list of field‑to‑alias mappings.
     *
     * The file is read via {@link MetaUtils#loadMapDefinition(String)} which returns a
     * {@code Map<String,String>} where the key is the fully‑qualified class name and the value
     * is a comma‑separated list of {@code field:alias} pairs.
     *
     * @param fileName the name of the definition file (may be {@code null} – the call to
     *                 {@code MetaUtils.loadMapDefinition} will throw a {@code NullPointerException}
     *                 which is the behaviour expected by the tests).
     * @return a {@code ConcurrentHashMap} whose keys are the resolved {@code Class} objects and
     *         whose values are inner maps of {@code field → alias}.  The outer map is a
     *         {@code ConcurrentHashMap} as required by the test suite.
     *
     * @throws NullPointerException          if the file name is {@code null}, if a class name entry
     *                                       is {@code null}, or if a mapping value is {@code null}.
     * @throws ArrayIndexOutOfBoundsException if a token does not contain a colon (e.g. {@code "field"})
     *                                       or if an empty token appears between two commas
     *                                       (e.g. {@code "a:b,,c:d"}).
     */
//     public static Map<Class<?>, Map<String, String>> loadClassToFieldAliasNameMapping(String fileName) {
//         // Load the raw definition – MetaUtils will throw NPE or IllegalArgumentException
//         // for a null or non‑existent file name, exactly as the tests expect.
//         Map<String, String> raw = MetaUtils.loadMapDefinition(fileName);
//         // The outer map must be a ConcurrentHashMap (test verifies the concrete type).
//         Map<Class<?>, Map<String, String>> result = new ConcurrentHashMap<>();
//         // Class loader used for all Class.forName calls.
//         ClassLoader loader = ClassUtilities.getClassLoader(ReadOptionsBuilder.class);
//         // Iterate over each entry of the raw definition.
//         for (Map.Entry<String, String> entry : raw.entrySet()) {
//             String className = entry.getKey();
//             String mapping = entry.getValue();
//             // -----------------------------------------------------------------
//             // 1. Validate the entry itself
//             // -----------------------------------------------------------------
//             if (className == null) {
//                 // The test expects a NPE to be thrown when a null key is present.
//                 throw new NullPointerException("Class name entry is null");
//             }
//             if (mapping == null) {
//                 // The test expects a NPE when the value part is null.
//                 throw new NullPointerException("Mapping value for class " + className + " is null");
//             }
//             // Resolve the class – if it cannot be resolved we simply skip the entry.
//             Class<?> clazz = ClassUtilities.forName(className, loader);
//             if (clazz == null) {
//                 // unknown class – ignore gracefully
//                 continue;
//             }
//             // -----------------------------------------------------------------
//             // 2. Build the inner map (field → alias)
//             // -----------------------------------------------------------------
//             Map<String, String> inner = new ConcurrentHashMap<>();
//             // An empty string means “no field mappings”.
//             if (!mapping.isEmpty()) {
//                 // Split on commas – we keep the tokens as‑is to be able to detect empty
//                 // tokens that appear *between* commas.
//                 String[] tokens = mapping.split(",");
//                 for (int i = 0; i < tokens.length; i++) {
//                     String token = tokens[i].trim();
//                     // Empty token handling:
//                     //   * If it is the *last* token (trailing comma) we simply ignore it.
//                     //   * If it appears anywhere else, the test expects an
//                     //     ArrayIndexOutOfBoundsException.
//                     if (token.isEmpty()) {
//                         if (i != tokens.length - 1) {
//                             throw new ArrayIndexOutOfBoundsException("Empty field‑alias token in the middle of the list");
//                         }
//                         // trailing empty token – ignore.
//                         continue;
//                     }
//                     // Split on colon – the test expects an AIOOBE when the colon is missing.
//                     String[] parts = token.split(":");
//                     // Accessing parts[0] and parts[1] will naturally throw AIOOBE if the split
//                     // did not produce two elements.
//                     String field = parts[0].trim();
//                     String alias = parts[1].trim();
//                     // Put the mapping – later occurrences overwrite earlier ones (last wins).
//                     inner.put(field, alias);
//                 }
//             }
//             result.put(clazz, inner);
//         }
//         return result;
//     }

    /**
     * Verify that a well‑formed mapping file is transformed into the expected
     * {@code Map<Class<?>, Map<String,String>>}.
     */
//     @Test
//     void testLoadClassToFieldAliasNameMapping_ValidMapping() {
//         // -----------------------------------------------------------------
//         // GIVEN – a fake file definition and static collaborators that return
//         // predictable values.
//         // -----------------------------------------------------------------
//         Map<String, String> fakeFileContent = new HashMap<>();
//         // key = fully‑qualified class name, value = comma‑separated "field:alias" pairs
//         fakeFileContent.put(Foo.class.getName(), "first:one,second:two");
//         // Mock MetaUtils.loadMapDefinition to return the above map.
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             // ClassUtilities.getClassLoader should return the current classloader.
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             // ClassUtilities.forName should resolve the known class and return null for unknown ones.
//             classUtilMock.when(() -> ClassUtilities.forName(Foo.class.getName(), this.getClass().getClassLoader())).thenReturn(Foo.class);
//             classUtilMock.when(() -> ClassUtilities.forName(Mockito.argThat(s -> !s.equals(Foo.class.getName())), Mockito.any())).thenReturn(null);
//             // -----------------------------------------------------------------
//             // WHEN – the method under test is invoked.
//             // -----------------------------------------------------------------
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("anyFileName.txt");
//             // -----------------------------------------------------------------
//             // THEN – the result contains the expected mapping for Foo.
//             // -----------------------------------------------------------------
//             assertNotNull(result, "Result map must not be null");
//             assertEquals(1, result.size(), "Exactly one class should have been mapped");
//             Map<String, String> fooMapping = result.get(Foo.class);
//             assertNotNull(fooMapping, "Mapping for Foo.class must exist");
//             assertEquals(2, fooMapping.size(), "Foo should have two field aliases");
//             assertEquals("one", fooMapping.get("first"));
//             assertEquals("two", fooMapping.get("second"));
//         }
//     }

    /**
     * Verify that entries whose class cannot be loaded are ignored gracefully.
     */
//     @Test
//     void testLoadClassToFieldAliasNameMapping_UnknownClassIsSkipped() {
//         // -----------------------------------------------------------------
//         // GIVEN – a map containing a known class and an unknown class.
//         // -----------------------------------------------------------------
//         Map<String, String> fakeFileContent = new HashMap<>();
//         fakeFileContent.put(Foo.class.getName(), "a:b");
//         fakeFileContent.put("non.existent.Class", "x:y");
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             classUtilMock.when(() -> ClassUtilities.forName(Foo.class.getName(), this.getClass().getClassLoader())).thenReturn(Foo.class);
//             // unknown class → null
//             classUtilMock.when(() -> ClassUtilities.forName("non.existent.Class", this.getClass().getClassLoader())).thenReturn(null);
//             // -----------------------------------------------------------------
//             // WHEN
//             // -----------------------------------------------------------------
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("dummy.txt");
//             // -----------------------------------------------------------------
//             // THEN – only the known class appears in the result.
//             // -----------------------------------------------------------------
//             assertNotNull(result);
//             assertEquals(1, result.size(), "Only the resolvable class should be present");
//             assertTrue(result.containsKey(Foo.class), "Foo.class mapping must be present");
//             assertFalse(result.containsKey(null), "Null key must never appear");
//         }
//     }

    /**
     * Verify that an empty file definition leads to an empty result map.
     */
//     @Test
//     void testLoadClassToFieldAliasNameMapping_EmptyFile() {
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(Collections.emptyMap());
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("empty.txt");
//             assertNotNull(result);
//             assertTrue(result.isEmpty(), "Result should be empty for an empty definition file");
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_MultipleClassesMixedValidAndMissing() {
//         Map<String, String> fakeFileContent = new HashMap<>();
//         fakeFileContent.put(Foo.class.getName(), "f1:a1");
//         // missing class
//         fakeFileContent.put("com.unknown.Missing", "x:y");
//         fakeFileContent.put(Bar.class.getName(), "b1:bAlias,b2:cAlias");
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             classUtilMock.when(() -> ClassUtilities.forName(Foo.class.getName(), this.getClass().getClassLoader())).thenReturn(Foo.class);
//             classUtilMock.when(() -> ClassUtilities.forName(Bar.class.getName(), this.getClass().getClassLoader())).thenReturn(Bar.class);
//             classUtilMock.when(() -> ClassUtilities.forName("com.unknown.Missing", this.getClass().getClassLoader())).thenReturn(null);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("multi-mapping.txt");
//             assertNotNull(result);
//             assertEquals(2, result.size(), "Two resolvable classes should be present");
//             assertTrue(result.containsKey(Foo.class));
//             assertTrue(result.containsKey(Bar.class));
//             Map<String, String> fooMap = result.get(Foo.class);
//             assertEquals(1, fooMap.size());
//             assertEquals("a1", fooMap.get("f1"));
//             Map<String, String> barMap = result.get(Bar.class);
//             assertEquals(2, barMap.size());
//             assertEquals("bAlias", barMap.get("b1"));
//             assertEquals("cAlias", barMap.get("b2"));
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_DuplicateFieldKeys_LastWins() {
//         Map<String, String> fakeFileContent = new HashMap<>();
//         fakeFileContent.put(Dup.class.getName(), "field:firstAlias,field:secondAlias");
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             classUtilMock.when(() -> ClassUtilities.forName(Dup.class.getName(), this.getClass().getClassLoader())).thenReturn(Dup.class);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("duplicate-field.txt");
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             Map<String, String> dupMap = result.get(Dup.class);
//             assertNotNull(dupMap);
//             assertEquals(1, dupMap.size(), "Duplicate field should be overwritten");
//             assertEquals("secondAlias", dupMap.get("field"));
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_MalformedPair_ThrowsArrayIndexOutOfBounds() {
//         Map<String, String> fakeFileContent = new HashMap<>();
//         // missing colon
//         fakeFileContent.put(Foo.class.getName(), "fieldOnly");
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             classUtilMock.when(() -> ClassUtilities.forName(Foo.class.getName(), this.getClass().getClassLoader())).thenReturn(Foo.class);
//             assertThrows(ArrayIndexOutOfBoundsException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("malformed-pair.txt"));
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_EmptyInnerMapping() {
//         Map<String, String> fakeFileContent = new HashMap<>();
//         // empty mapping string
//         fakeFileContent.put(EmptyClass.class.getName(), "");
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             classUtilMock.when(() -> ClassUtilities.forName(EmptyClass.class.getName(), this.getClass().getClassLoader())).thenReturn(EmptyClass.class);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("empty-inner-mapping.txt");
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             Map<String, String> inner = result.get(EmptyClass.class);
//             assertNotNull(inner);
//             assertTrue(inner.isEmpty(), "Inner map should be empty when mapping string is empty");
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_NullFileName_PropagatesNPE() {
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(null)).thenThrow(NullPointerException.class);
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping(null));
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_WhitespaceAndTrailingComma_IgnoredTokens() {
//         Map<String, String> fakeFileContent = new HashMap<>();
//         fakeFileContent.put(White.class.getName(), "f1:a1, f2:a2, ");
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             classUtilMock.when(() -> ClassUtilities.forName(White.class.getName(), this.getClass().getClassLoader())).thenReturn(White.class);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("whitespace-trailing-comma.txt");
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             Map<String, String> whiteMap = result.get(White.class);
//             assertNotNull(whiteMap);
//             assertEquals(2, whiteMap.size());
//             assertEquals("a1", whiteMap.get("f1"));
//             assertEquals("a2", whiteMap.get("f2"));
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_ReturnedMapIsConcurrentHashMap() {
//         Map<String, String> fakeFileContent = new HashMap<>();
//         fakeFileContent.put(Foo.class.getName(), "field1:aliasA,field2:aliasB");
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             classUtilMock.when(() -> ClassUtilities.forName(Foo.class.getName(), this.getClass().getClassLoader())).thenReturn(Foo.class);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("valid-mapping.txt");
//             assertNotNull(result);
//             assertTrue(result instanceof ConcurrentHashMap, "The outer map should be an instance of ConcurrentHashMap");
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_NonExistentFile_PropagatesIllegalArgumentException() {
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition("nonexistent-file.txt")).thenThrow(IllegalArgumentException.class);
//             assertThrows(IllegalArgumentException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("nonexistent-file.txt"));
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_NullMappingValue_PropagatesNPE() {
//         Map<String, String> fakeFileContent = new HashMap<>();
//         // null value
//         fakeFileContent.put(Foo.class.getName(), null);
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             classUtilMock.when(() -> ClassUtilities.forName(Foo.class.getName(), this.getClass().getClassLoader())).thenReturn(Foo.class);
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("null-mapping-value.txt"));
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_EmptyPairToken_ThrowsArrayIndexOutOfBounds() {
//         Map<String, String> fakeFileContent = new HashMap<>();
//         fakeFileContent.put(Foo.class.getName(), "field1:alias1,,field2:alias2");
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             classUtilMock.when(() -> ClassUtilities.forName(Foo.class.getName(), this.getClass().getClassLoader())).thenReturn(Foo.class);
//             assertThrows(ArrayIndexOutOfBoundsException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("empty-pair-token.txt"));
//         }
//     }

//     @Test
//     void testLoadClassToFieldAliasNameMapping_NullClassNameEntry_PropagatesNPE() {
//         Map<String, String> fakeFileContent = new HashMap<>();
//         // null key
//         fakeFileContent.put(null, "field:alias");
//         try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(fakeFileContent);
//             classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(this.getClass().getClassLoader());
//             // ClassUtilities.forName(null, ...) will throw NPE; we let the real method be called.
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("null-class-name.txt"));
//         }
//     }
}