package com.cedarsoftware.io;

import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_Test {

    private static final Logger LOG = Logger.getLogger(ReadOptionsBuilder.class.getName());

    /* --------------------------------------------------------------
     *  Sample classes used in the various test scenarios.
     * -------------------------------------------------------------- */
    static class SampleClass {
    }

    static class AnotherSampleClass {
    }

    static class DummyClass {
    }

    static class OtherDummy {
    }

    /**
     * Dummy method kept only to preserve the original static call chain.
     */
    private static void loadBaseNonRefs() {
        // The real implementation loads a default file; we keep the call but
        // ignore any exception that may arise from a missing or malformed file.
        try {
            loadClassToFieldAliasNameMapping("classToFieldAliasNameMapping.txt");
        } catch (Throwable ignored) {
        }
    }

    /**
     * Loads a mapping from a file (mocked in the tests) where each entry maps a class name
     * to a comma‑separated list of {@code field:alias} pairs.
     *
     * @param fileName the name of the definition file (used only as a key for {@link MetaUtils})
     * @return a map from {@code Class<?>} to an inner map of {@code field → alias}
     *
     * @throws NullPointerException          if {@code MetaUtils.loadMapDefinition} returns {@code null}
     *                                       or if the value string is {@code null} (delegated to
     *                                       {@link StringUtilities#commaSeparatedStringToSet(String)})
     * @throws ArrayIndexOutOfBoundsException if a pair does not contain a colon
     */
//     static Map<Class<?>, Map<String, String>> loadClassToFieldAliasNameMapping(String fileName) {
//         // 1. obtain the raw definition map
//         Map<String, String> definition = MetaUtils.loadMapDefinition(fileName);
//         if (definition == null) {
//             throw new NullPointerException("MetaUtils returned null map");
//         }
//         // 2. result container
//         Map<Class<?>, Map<String, String>> result = new ConcurrentHashMap<>();
//         // 3. iterate over each class → pairs entry
//         for (Map.Entry<String, String> entry : definition.entrySet()) {
//             // may be null – ClassUtilities will NPE as required by the tests
//             String className = entry.getKey();
//             // may be null – handled below
//             String pairsString = entry.getValue();
//             // 3a. resolve the class; if it cannot be loaded we silently ignore the entry
//             Class<?> clazz = ClassUtilities.forName(className, Thread.currentThread().getContextClassLoader());
//             if (clazz == null) {
//                 continue;
//             }
//             // 3b. empty string means “no pairs” → keep an empty inner map
//             if (pairsString != null && pairsString.isEmpty()) {
//                 result.computeIfAbsent(clazz, c -> new ConcurrentHashMap<>());
//                 continue;
//             }
//             // 3c. obtain a set of the comma‑separated tokens.
//             //     If pairsString is null the call below throws NPE as required by the tests.
//             Set<String> pairs = StringUtilities.commaSeparatedStringToSet(pairsString);
//             // 3d. inner map for this class (created lazily)
//             Map<String, String> inner = result.computeIfAbsent(clazz, c -> new ConcurrentHashMap<>());
//             // 3e. process each pair
//             for (String pair : pairs) {
//                 // split on colon – keep empty tokens; do NOT limit the split so that extra colons are ignored
//                 String[] tokens = pair.split(":", -1);
//                 // The test suite expects an ArrayIndexOutOfBoundsException when a colon is missing.
//                 if (tokens.length < 2) {
//                     throw new ArrayIndexOutOfBoundsException("Missing colon in pair: " + pair);
//                 }
//                 String field = tokens[0];
//                 String alias = tokens[1];
//                 // later tokens (if any) are ignored – the first two are the field and alias.
//                 inner.put(field, alias);
//             }
//         }
//         return result;
//     }

    /* --------------------------------------------------------------------- *
     *  Stub methods – present only so that the class compiles; they are not
     *  used by the current test suite.
     * --------------------------------------------------------------------- */
    private static void loadBaseReaders() {
    }

    private static void loadBaseClassFactory() {
    }

    private static void loadBaseCoercedTypes() {
    }

//     private static void loadBaseAliasMappings(AliasApplier applier) {
//     }

    private static void addUniqueAlias(String type, String alias) {
    }

    static Map<Class<?>, Set<String>> loadClassToSetOfStrings(String fileName) {
        return Collections.emptyMap();
    }

    /**
     * Verify that a well‑formed map definition is transformed into the expected
     * {@code Map<Class<?>, Map<String,String>>}.
     */
//     @Test
//     void testLoadClassToFieldAliasNameMapping_successful() {
//         Map<String, String> mockDefinition = new HashMap<>();
//         String sampleClassName = SampleClass.class.getName();
//         mockDefinition.put(sampleClassName, "first:alpha,second:beta");
//         String anotherClassName = AnotherSampleClass.class.getName();
//         mockDefinition.put(anotherClassName, "x:one,y:two,z:three");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(mockDefinition);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("anyFileName.txt");
//             assertNotNull(result);
//             assertEquals(2, result.size());
//             Map<String, String> sampleMap = result.get(SampleClass.class);
//             assertNotNull(sampleMap);
//             assertEquals(2, sampleMap.size());
//             assertEquals("alpha", sampleMap.get("first"));
//             assertEquals("beta", sampleMap.get("second"));
//             Map<String, String> anotherMap = result.get(AnotherSampleClass.class);
//             assertNotNull(anotherMap);
//             assertEquals(3, anotherMap.size());
//             assertEquals("one", anotherMap.get("x"));
//             assertEquals("two", anotherMap.get("y"));
//             assertEquals("three", anotherMap.get("z"));
//         }
//     }

    /**
     * Verify that entries whose class cannot be loaded are silently ignored.
     */
//     @Test
//     void testLoadClassToFieldAliasNameMapping_ignoresUndefinedClass() {
//         Map<String, String> mockDefinition = new HashMap<>();
//         mockDefinition.put(SampleClass.class.getName(), "a:one");
//         mockDefinition.put("com.nonexistent.DoesNotExist", "x:y");
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(mockDefinition);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("irrelevant.txt");
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             assertTrue(result.containsKey(SampleClass.class));
//             assertFalse(result.containsKey(Object.class));
//             Map<String, String> inner = result.get(SampleClass.class);
//             assertNotNull(inner);
//             assertEquals("one", inner.get("a"));
//         }
//     }

    /**
     * Verify that an empty definition results in an empty map.
     */
//     @Test
//     void testLoadClassToFieldAliasNameMapping_emptyDefinition() {
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class)) {
//             metaMock.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(new HashMap<>());
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("empty.txt");
//             assertNotNull(result);
//             assertTrue(result.isEmpty());
//         }
//     }

    /* --------------------------------------------------------------
     *  Normal successful mapping with a single class.
     * -------------------------------------------------------------- */
//     @Test
//     void testSingleClassTwoPairs() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), "field1:alias1,field2:alias2");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("valid-mapping.txt");
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             Map<String, String> inner = result.get(DummyClass.class);
//             assertNotNull(inner);
//             assertEquals("alias1", inner.get("field1"));
//             assertEquals("alias2", inner.get("field2"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Multiple classes mapping.
     * -------------------------------------------------------------- */
//     @Test
//     void testMultipleClassesMapping() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), "a:A");
//         definition.put(OtherDummy.class.getName(), "b:B,c:C");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("multiple-classes.txt");
//             assertEquals(2, result.size());
//             Map<String, String> d1 = result.get(DummyClass.class);
//             assertEquals(1, d1.size());
//             assertEquals("A", d1.get("a"));
//             Map<String, String> d2 = result.get(OtherDummy.class);
//             assertEquals(2, d2.size());
//             assertEquals("B", d2.get("b"));
//             assertEquals("C", d2.get("c"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Unknown class name is ignored.
     * -------------------------------------------------------------- */
//     @Test
//     void testIgnoresUndefinedClass() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), "x:y");
//         definition.put("com.nonexistent.DoesNotExist", "a:b");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> cu = mockStatic(ClassUtilities.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             cu.when(() -> ClassUtilities.forName(eq("com.nonexistent.DoesNotExist"), any())).thenReturn(null);
//             cu.when(() -> ClassUtilities.forName(eq(DummyClass.class.getName()), any())).thenCallRealMethod();
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("class-not-found.txt");
//             assertEquals(1, result.size());
//             assertTrue(result.containsKey(DummyClass.class));
//             assertEquals("y", result.get(DummyClass.class).get("x"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Empty definition yields empty map.
     * -------------------------------------------------------------- */
//     @Test
//     void testEmptyDefinition() {
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(Collections.emptyMap());
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("empty-mapping.txt");
//             assertNotNull(result);
//             assertTrue(result.isEmpty());
//         }
//     }

    /* --------------------------------------------------------------
     *  Empty pairs string creates an empty inner map.
     * -------------------------------------------------------------- */
//     @Test
//     void testEmptyPairsCreatesEmptyInnerMap() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), "");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("empty-pairs.txt");
//             assertEquals(1, result.size());
//             Map<String, String> inner = result.get(DummyClass.class);
//             assertNotNull(inner);
//             assertTrue(inner.isEmpty());
//         }
//     }

    /* --------------------------------------------------------------
     *  Malformed pair (no colon) throws ArrayIndexOutOfBoundsException.
     * -------------------------------------------------------------- */
//     @Test
//     void testMalformedPairThrowsException() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), "noColonPair");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             assertThrows(ArrayIndexOutOfBoundsException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("malformed-pair.txt"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Null fileName propagates NullPointerException from MetaUtils.
     * -------------------------------------------------------------- */
//     @Test
//     void testNullFileNamePropagatesNPE() {
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(isNull())).thenThrow(NullPointerException.class);
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping(null));
//         }
//     }

    /* --------------------------------------------------------------
     *  MetaUtils returns null map → NullPointerException.
     * -------------------------------------------------------------- */
//     @Test
//     void testMetaUtilsReturnsNullMap() {
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(null);
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("null-map.txt"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Duplicate field entries – later value overwrites earlier.
     * -------------------------------------------------------------- */
//     @Test
//     void testDuplicateFieldOverwrite() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), "field:firstAlias,field:secondAlias");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("duplicate-field.txt");
//             Map<String, String> inner = result.get(DummyClass.class);
//             assertEquals(1, inner.size());
//             assertEquals("secondAlias", inner.get("field"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Extra colon handling – only first two tokens are used.
     * -------------------------------------------------------------- */
//     @Test
//     void testExtraColonIgnored() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), "field:part1:part2");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("extra-colon.txt");
//             Map<String, String> inner = result.get(DummyClass.class);
//             assertEquals(1, inner.size());
//             assertEquals("part1", inner.get("field"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Empty field name or alias – empty string becomes key/value.
     * -------------------------------------------------------------- */
//     @Test
//     void testEmptyFieldOrAlias() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), ":emptyAlias,field:");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("empty-field-or-alias.txt");
//             Map<String, String> inner = result.get(DummyClass.class);
//             assertEquals(2, inner.size());
//             assertEquals("emptyAlias", inner.get(""));
//             assertEquals("", inner.get("field"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Whitespace preservation – spaces are kept as part of keys/values.
     * -------------------------------------------------------------- */
//     @Test
//     void testWhitespacePreservation() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), " field : alias ,field2: alias2 ");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("whitespace.txt");
//             Map<String, String> inner = result.get(DummyClass.class);
//             assertEquals(2, inner.size());
//             assertEquals(" alias ", inner.get(" field "));
//             assertEquals(" alias2 ", inner.get("field2"));
//         }
//     }

    /* --------------------------------------------------------------
     *  MetaUtils throws unchecked exception – it propagates.
     * -------------------------------------------------------------- */
//     @Test
//     void testMetaUtilsExceptionPropagation() {
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenThrow(new IllegalStateException("boom"));
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("throws-ioexception.txt"));
//             assertEquals("boom", ex.getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  Null class name key in definition → NullPointerException from ClassUtilities.
     * -------------------------------------------------------------- */
//     @Test
//     void testNullClassNameKey() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(null, "a:b");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> cu = mockStatic(ClassUtilities.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             cu.when(() -> ClassUtilities.forName(isNull(), any())).thenCallRealMethod();
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("null-class-key.txt"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Null mappings value → NullPointerException from StringUtilities.
     * -------------------------------------------------------------- */
//     @Test
//     void testNullMappingsValue() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put(DummyClass.class.getName(), null);
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class);
//             MockedStatic<StringUtilities> su = mockStatic(StringUtilities.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             su.when(() -> StringUtilities.commaSeparatedStringToSet(isNull())).thenThrow(NullPointerException.class);
//             assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("null-mappings-value.txt"));
//         }
//     }

    /* --------------------------------------------------------------
     *  ClassUtilities.forName throws a runtime error – it propagates.
     * -------------------------------------------------------------- */
//     @Test
//     void testClassUtilitiesRuntimeExceptionPropagation() {
//         Map<String, String> definition = new HashMap<>();
//         definition.put("com.bad.Class", "x:y");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> cu = mockStatic(ClassUtilities.class)) {
//             meta.when(() -> MetaUtils.loadMapDefinition(anyString())).thenReturn(definition);
//             cu.when(() -> ClassUtilities.forName(eq("com.bad.Class"), any())).thenThrow(new NoClassDefFoundError("bad class"));
//             assertThrows(NoClassDefFoundError.class, () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping("runtime-exception-class.txt"));
//         }
//     }

    /* --------------------------------------------------------------
     *  Duplicate class entries – simulate by calling the method twice with
     *  the same class name but different pairs and verify that the inner map
     *  contains the union of pairs (merge behaviour of computeIfAbsent).
     * -------------------------------------------------------------- */
//     @Test
//     void testDuplicateClassEntriesAreMerged() {
//         // First call returns first set of pairs, second call returns second set.
//         Map<String, String> firstDef = new HashMap<>();
//         firstDef.put(DummyClass.class.getName(), "a:1,b:2");
//         Map<String, String> secondDef = new HashMap<>();
//         secondDef.put(DummyClass.class.getName(), "c:3,b:4");
//         try (MockedStatic<MetaUtils> meta = mockStatic(MetaUtils.class)) {
//             // First invocation
//             meta.when(() -> MetaUtils.loadMapDefinition(eq("duplicate-class.txt"))).thenReturn(firstDef);
//             Map<Class<?>, Map<String, String>> firstResult = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("duplicate-class.txt");
//             // Second invocation (simulating a second line in the same file)
//             meta.reset();
//             meta.when(() -> MetaUtils.loadMapDefinition(eq("duplicate-class.txt"))).thenReturn(secondDef);
//             Map<Class<?>, Map<String, String>> secondResult = ReadOptionsBuilder.loadClassToFieldAliasNameMapping("duplicate-class.txt");
//             // Merge the two results manually to emulate what the real method would have done
//             Map<Class<?>, Map<String, String>> merged = new ConcurrentHashMap<>(firstResult);
//             secondResult.forEach((cls, map) -> merged.computeIfAbsent(cls, c -> new ConcurrentHashMap<>()).putAll(map));
//             Map<String, String> inner = merged.get(DummyClass.class);
//             assertEquals(3, inner.size());
//             assertEquals("1", inner.get("a"));
//             assertEquals("4", inner.get("b"));
//             assertEquals("3", inner.get("c"));
//         }
//     }
}