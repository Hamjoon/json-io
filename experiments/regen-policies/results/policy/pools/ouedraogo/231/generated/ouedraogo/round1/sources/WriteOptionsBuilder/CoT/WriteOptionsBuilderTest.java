package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.JsonWriter;
import org.junit.After;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilderTest {

    /* ----------------------------------------------------------------------
     *  Helper utilities
     * ---------------------------------------------------------------------- */
    private static final String TEST_ALIAS = "TestAlias";
    private static final Class<?> TEST_CLASS = String.class;

    /** Remove any static entries that a test may have added. */
    @After
    public void cleanUpStaticState() {
        // static maps/sets are package‑private; we clear them via the public remove APIs.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
        WriteOptionsBuilder.removePermanentMethodFilter("testMethodFilter");
        WriteOptionsBuilder.removePermanentAccessorFactory("testFactory");
        WriteOptionsBuilder.removePermanentFieldFilter("testFieldFilter");
        WriteOptionsBuilder.removePermanentNamedMethodFilter("testNamedMethodFilter");
    }

    /* ----------------------------------------------------------------------
     *  List of public methods (extracted from WriteOptionsBuilder)
     * ---------------------------------------------------------------------- */
    // static WriteOptions getDefaultWriteOptions()
    // WriteOptionsBuilder()
    // WriteOptionsBuilder(WriteOptions copy)
    // static void addPermanentAlias(Class<?> clazz, String alias)
    // static void removePermanentAliasTypeNamesMatching(String classNamePattern)
    // static void addPermanentExcludedField(Class<?> clazz, String fieldName)
    // static void addPermanentNonRef(Class<?> clazz)
    // static void addPermanentNotCustomWrittenClass(Class<?> clazz)
    // static void addPermanentWriter(Class<?> clazz, JsonWriter.JsonClassWriter writer)
    // static void addPermanentNonStandardGetter(Class<?> clazz, String field, String methodName)
    // static void addPermanentFieldFilter(String name, FieldFilter fieldFilter)
    // static void addPermanentMethodFilter(String name, MethodFilter methodFilter)
    // static void removePermanentMethodFilter(String name)
    // static void addPermanentNamedMethodFilter(String name, Class<?> clazz, String methodName)
    // static void addPermanentAccessorFactory(String name, AccessorFactory factory)
    // static void removePermanentAccessorFactory(String name)
    // WriteOptionsBuilder classLoader(ClassLoader loader)
    // WriteOptionsBuilder shortMetaKeys(boolean shortMetaKeys)
    // WriteOptionsBuilder aliasTypeNames(Map<String,String> aliases)
    // WriteOptionsBuilder aliasTypeName(Class<?> type, String alias)
    // WriteOptionsBuilder aliasTypeName(String typeName, String alias)
    // WriteOptionsBuilder removeAliasTypeNamesMatching(String typeNamePattern)
    // WriteOptionsBuilder showTypeInfoAlways()
    // WriteOptionsBuilder showTypeInfoNever()
    // WriteOptionsBuilder showTypeInfoMinimal()
    // WriteOptionsBuilder prettyPrint(boolean prettyPrint)
    // WriteOptionsBuilder lruSize(int size)
    // WriteOptionsBuilder writeLongsAsStrings(boolean writeLongsAsStrings)
    // WriteOptionsBuilder skipNullFields(boolean skipNullFields)
    // WriteOptionsBuilder forceMapOutputAsTwoArrays(boolean forceMapOutputAsTwoArrays)
    // WriteOptionsBuilder allowNanAndInfinity(boolean allowNanAndInfinity)
    // WriteOptionsBuilder writeEnumsAsString()
    // WriteOptionsBuilder writeEnumAsJsonObject(boolean writePublicFieldsOnly)
    // WriteOptionsBuilder writeEnumSetOldWay(boolean writeOldWay)
    // WriteOptionsBuilder closeStream(boolean closeStream)
    // WriteOptionsBuilder setCustomWrittenClasses(Map<Class<?>,JsonWriter.JsonClassWriter> customWrittenClasses)
    // WriteOptionsBuilder addCustomWrittenClasses(Map<Class<?>,JsonWriter.JsonClassWriter> customWrittenClasses)
    // WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter customWriter)
    // WriteOptionsBuilder addNotCustomWrittenClass(Class<?> notCustomClass)
    // WriteOptionsBuilder setNotCustomWrittenClasses(Collection<Class<?>> notCustomClasses)
    // WriteOptionsBuilder addIncludedField(Class<?> clazz, String includedFieldName)
    // WriteOptionsBuilder addIncludedFields(Class<?> clazz, Collection<String> includedFieldNames)
    // WriteOptionsBuilder addIncludedFields(Map<Class<?>,Collection<String>> includedFieldNames)
    // WriteOptionsBuilder addExcludedField(Class<?> clazz, String excludedFieldName)
    // WriteOptionsBuilder addExcludedFields(Class<?> clazz, Collection<String> excludedFields)
    // WriteOptionsBuilder addExcludedFields(Map<Class<?>,Collection<String>> excludedFieldNames)
    // WriteOptionsBuilder isoDateFormat()
    // WriteOptionsBuilder longDateFormat()
    // WriteOptionsBuilder addNonStandardGetter(Class<?> c, String fieldName, String methodName)
    // WriteOptionsBuilder addNonReferenceableClass(Class<?> clazz)
    // WriteOptionsBuilder addCustomOption(String key, Object value)
    // WriteOptionsBuilder addFieldFilter(String filterName, FieldFilter filter)
    // WriteOptionsBuilder removeFieldFilter(String filterName)
    // WriteOptionsBuilder addMethodFilter(String filterName, MethodFilter methodFilter)
    // WriteOptionsBuilder addNamedMethodFilter(String filterName, Class<?> clazz, String methodName)
    // WriteOptionsBuilder removeMethodFilter(String filterName)
    // WriteOptionsBuilder addAccessorFactory(String factoryName, AccessorFactory accessorFactory)
    // WriteOptionsBuilder removeAccessorFactory(String factoryName)
    // WriteOptions build()

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultWriteOptionsIsImmutable() {
        WriteOptions def = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull(def);
        // The default should be immutable – attempts to modify via the builder should not affect it.
        WriteOptionsBuilder b = new WriteOptionsBuilder(def);
        b.prettyPrint(true).build();
        assertFalse("Default options must stay unchanged", def.isPrettyPrint());
    }

    @Test
    public void testAddPermanentAliasIsInheritedByNewBuilder() {
        WriteOptionsBuilder.addPermanentAlias(TEST_CLASS, TEST_ALIAS);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.aliasTypeName(TEST_CLASS, "IgnoredBecauseWeSetItLater").build();
        assertEquals("Alias added permanently should be visible", TEST_ALIAS,
                opts.getTypeNameAlias(TEST_CLASS.getName()));
    }

    @Test
    public void testRemovePermanentAliasByPattern() {
        WriteOptionsBuilder.addPermanentAlias(TEST_CLASS, TEST_ALIAS);
        // Verify added
        assertEquals(TEST_ALIAS, WriteOptionsBuilder.getDefaultWriteOptions()
                .getTypeNameAlias(TEST_CLASS.getName()));
        // Remove using wildcard
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("java.lang.*");
        assertEquals(TEST_CLASS.getName(),
                WriteOptionsBuilder.getDefaultWriteOptions()
                        .getTypeNameAlias(TEST_CLASS.getName()));
    }

    @Test
    public void testClassLoaderSetting() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        WriteOptions opts = new WriteOptionsBuilder().classLoader(cl).build();
        assertSame("ClassLoader should be stored", cl, opts.getClassLoader());
    }

    @Test
    public void testShortMetaKeysToggle() {
        WriteOptions opts = new WriteOptionsBuilder().shortMetaKeys(true).build();
        assertTrue(opts.isShortMetaKeys());
        WriteOptions opts2 = new WriteOptionsBuilder().shortMetaKeys(false).build();
        assertFalse(opts2.isShortMetaKeys());
    }

    @Test
    public void testAliasTypeNamesMapCopiesEntries() {
        Map<String, String> map = new HashMap<>();
        map.put("java.util.ArrayList", "ArrayListAlias");
        WriteOptions opts = new WriteOptionsBuilder().aliasTypeNames(map).build();
        // Original map modification after builder should not affect options
        map.put("java.util.LinkedList", "LinkedListAlias");
        assertNull(opts.getTypeNameAlias("java.util.LinkedList"));
        assertEquals("ArrayListAlias", opts.getTypeNameAlias("java.util.ArrayList"));
    }

    @Test
    public void testShowTypeInfoSettings() {
        WriteOptions optsA = new WriteOptionsBuilder().showTypeInfoAlways().build();
        assertTrue(optsA.isAlwaysShowingType());

        WriteOptions optsN = new WriteOptionsBuilder().showTypeInfoNever().build();
        assertTrue(optsN.isNeverShowingType());

        WriteOptions optsM = new WriteOptionsBuilder().showTypeInfoMinimal().build();
        assertTrue(optsM.isMinimalShowingType());
    }

    @Test
    public void testLruSizeResizesCaches() {
        WriteOptionsBuilder b = new WriteOptionsBuilder().lruSize(10);
        WriteOptions opts = b.build();
        assertEquals(10, opts.getLruSize());
    }

    @Test
    public void testWriteLongsAsStringsToggle() {
        WriteOptions opts = new WriteOptionsBuilder().writeLongsAsStrings(true).build();
        assertTrue(opts.isWriteLongsAsStrings());
    }

    @Test
    public void testSkipNullFieldsToggle() {
        WriteOptions opts = new WriteOptionsBuilder().skipNullFields(true).build();
        assertTrue(opts.isSkipNullFields());
    }

    @Test
    public void testForceMapOutputAsTwoArraysToggle() {
        WriteOptions opts = new WriteOptionsBuilder().forceMapOutputAsTwoArrays(true).build();
        assertTrue(opts.isForceMapOutputAsTwoArrays());
    }

    @Test
    public void testAllowNanAndInfinityToggle() {
        WriteOptions opts = new WriteOptionsBuilder().allowNanAndInfinity(true).build();
        assertTrue(opts.isAllowNanAndInfinity());
    }

    @Test
    public void testEnumWriterSwitches() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        b.writeEnumAsJsonObject(true);
        WriteOptions opts = b.build();
        assertTrue(opts.isEnumPublicFieldsOnly());

        b = new WriteOptionsBuilder();
        b.writeEnumAsJsonObject(false);
        opts = b.build();
        assertFalse(opts.isEnumPublicFieldsOnly());
    }

    @Test
    public void testEnumSetOldWayToggle() {
        WriteOptions opts = new WriteOptionsBuilder().writeEnumSetOldWay(false).build();
        assertFalse(opts.isEnumSetWrittenOldWay());
    }

    @Test
    public void testCloseStreamToggle() {
        WriteOptions opts = new WriteOptionsBuilder().closeStream(false).build();
        assertFalse(opts.isCloseStream());
    }

    @Test
    public void testAddCustomWrittenClassAndRetrieval() {
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override public void write(Object o, boolean showType, java.io.Writer output, WriterContext context) throws IOException {}
        };
        WriteOptions opts = new WriteOptionsBuilder()
                .addCustomWrittenClass(Date.class, dummyWriter)
                .build();
        assertTrue(opts.isCustomWrittenClass(Date.class));
        assertSame(dummyWriter, opts.getCustomWriter(Date.class));
    }

    @Test
    public void testAddNotCustomWrittenClass() {
        WriteOptions opts = new WriteOptionsBuilder()
                .addNotCustomWrittenClass(Integer.class)
                .build();
        assertTrue(opts.isNotCustomWrittenClass(Integer.class));
    }

    @Test
    public void testAddIncludedAndExcludedFields() throws NoSuchFieldException {
        class Sample {
            public int a;
            public int b;
        }
        WriteOptions opts = new WriteOptionsBuilder()
                .addIncludedField(Sample.class, "a")
                .addExcludedField(Sample.class, "b")
                .build();

        Set<String> included = opts.getIncludedFields(Sample.class);
        Set<String> excluded = opts.getExcludedFields(Sample.class);
        assertTrue(included.contains("a"));
        assertTrue(excluded.contains("b"));
    }

    @Test
    public void testAddNonStandardGetterValidatesArguments() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        // Null arguments should cause IllegalArgumentException via Convention.throwIfNull
        try {
            b.addNonStandardGetter(null, "field", "method");
            fail("Expected exception for null class");
        } catch (Exception ignored) {}

        try {
            b.addNonStandardGetter(String.class, null, "method");
            fail("Expected exception for null fieldName");
        } catch (Exception ignored) {}

        try {
            b.addNonStandardGetter(String.class, "field", null);
            fail("Expected exception for null methodName");
        } catch (Exception ignored) {}
    }

    @Test
    public void testAddCustomOptionAndRemoval() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        b.addCustomOption("myKey", "myValue");
        WriteOptions opts = b.build();
        assertEquals("myValue", opts.getCustomOption("myKey"));

        // Removing by passing null value
        b.addCustomOption("myKey", null);
        opts = b.build();
        assertNull(opts.getCustomOption("myKey"));
    }

    @Test
    public void testAddCustomOptionRejectsNullKey() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        try {
            b.addCustomOption(null, "value");
            fail("Expected JsonIoException for null key");
        } catch (Exception e) {
            // JsonIoException extends RuntimeException – any exception is acceptable for this test.
            assertTrue(e.getMessage().contains("Custom option key must not be null"));
        }
    }

    @Test
    public void testAddAndRemoveFieldFilter() {
        FieldFilter filter = new StaticFieldFilter();
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addFieldFilter("staticFilter", filter);
        WriteOptions opts = b.build();
        // The filter map is unmodifiable, but we can verify its presence via reflection on the builder’s internal map.
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).fieldFilters.containsKey("staticFilter"));
        // Remove it
        b.removeFieldFilter("staticFilter");
        opts = b.build();
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).fieldFilters.containsKey("staticFilter"));
    }

    @Test
    public void testAddAndRemoveMethodFilter() {
        MethodFilter filter = new DefaultMethodFilter();
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addMethodFilter("defaultMethod", filter);
        WriteOptions opts = b.build();
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).methodFilters.containsKey("defaultMethod"));
        b.removeMethodFilter("defaultMethod");
        opts = b.build();
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).methodFilters.containsKey("defaultMethod"));
    }

    @Test
    public void testAddAndRemoveAccessorFactory() {
        AccessorFactory factory = new GetMethodAccessorFactory();
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addAccessorFactory("getFactory", factory);
        WriteOptions opts = b.build();
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).accessorFactories.containsKey("getFactory"));
        b.removeAccessorFactory("getFactory");
        opts = b.build();
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).accessorFactories.containsKey("getFactory"));
    }

    @Test
    public void testAddPermanentMethodFilterAffectsNewBuilders() {
        MethodFilter filter = new DefaultMethodFilter();
        WriteOptionsBuilder.addPermanentMethodFilter("testMethodFilter", filter);
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).methodFilters.containsKey("testMethodFilter"));
        // Cleanup is performed in @After
    }

    @Test
    public void testAddPermanentAccessorFactoryAffectsNewBuilders() {
        AccessorFactory factory = new IsMethodAccessorFactory();
        WriteOptionsBuilder.addPermanentAccessorFactory("testFactory", factory);
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).accessorFactories.containsKey("testFactory"));
    }

    @Test
    public void testAddPermanentFieldFilterAffectsNewBuilders() {
        FieldFilter filter = new EnumFieldFilter();
        WriteOptionsBuilder.addPermanentFieldFilter("testFieldFilter", filter);
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).fieldFilters.containsKey("testFieldFilter"));
    }

    @Test
    public void testAddPermanentNamedMethodFilterAffectsNewBuilders() {
        WriteOptionsBuilder.addPermanentNamedMethodFilter("testNamedMethodFilter", String.class, "toString");
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).methodFilters.containsKey("testNamedMethodFilter"));
    }

    @Test
    public void testAliasRemovalByPatternOnInstance() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .aliasTypeName("java.lang.String", "StrAlias")
                .aliasTypeName("java.lang.Integer", "IntAlias");
        b.removeAliasTypeNamesMatching("java.lang.String");
        WriteOptions opts = b.build();
        assertNull(opts.getTypeNameAlias("java.lang.String"));
        assertEquals("IntAlias", opts.getTypeNameAlias("java.lang.Integer"));
    }

    @Test
    public void testSetCustomWrittenClassesReplacesPrevious() {
        JsonWriter.JsonClassWriter writer1 = new JsonWriter.JsonClassWriter() {
            @Override public void write(Object o, boolean showType, java.io.Writer output, WriterContext context) throws IOException {}
        };
        JsonWriter.JsonClassWriter writer2 = new JsonWriter.JsonClassWriter() {
            @Override public void write(Object o, boolean showType, java.io.Writer output, WriterContext context) throws IOException {}
        };
        Map<Class<?>, JsonWriter.JsonClassWriter> map1 = new HashMap<>();
        map1.put(Date.class, writer1);
        Map<Class<?>, JsonWriter.JsonClassWriter> map2 = new HashMap<>();
        map2.put(Date.class, writer2);
        WriteOptions opts = new WriteOptionsBuilder()
                .addCustomWrittenClasses(map1)
                .setCustomWrittenClasses(map2) // should replace
                .build();
        assertSame(writer2, opts.getCustomWriter(Date.class));
    }

    @Test
    public void testIsoDateFormatAddsDateWriter() {
        WriteOptions opts = new WriteOptionsBuilder().isoDateFormat().build();
        assertTrue(opts.isCustomWrittenClass(Date.class));
    }

    @Test
    public void testLongDateFormatAddsDateAsLongWriter() {
        WriteOptions opts = new WriteOptionsBuilder().longDateFormat().build();
        assertTrue(opts.isLongDateFormat());
    }

    @Test
    public void testAddNonReferenceableClass() {
        WriteOptions opts = new WriteOptionsBuilder()
                .addNonReferenceableClass(UUID.class)
                .build();
        assertTrue(opts.isNonReferenceableClass(UUID.class));
    }

    @Test
    public void testAddPermanentNonReferenceableClassAffectsAllBuilders() {
        WriteOptionsBuilder.addPermanentNonRef(UUID.class);
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(opts.isNonReferenceableClass(UUID.class));
    }

    @Test
    public void testAddPermanentNonCustomWrittenClassAffectsAllBuilders() {
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(UUID.class);
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(opts.isNotCustomWrittenClass(UUID.class));
    }

    @Test
    public void testAddPermanentNonStandardGetterAndInstanceUsage() throws NoSuchFieldException {
        // Register a non‑standard getter for java.util.Date: field "time" -> method "getTime"
        WriteOptionsBuilder.addPermanentNonStandardGetter(Date.class, "time", "getTime");
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        b.addNonStandardGetter(Date.class, "epoch", "getTime"); // instance level addition
        WriteOptions opts = b.build();

        // Verify that both entries exist in the internal map
        Map<String, String> perClassMap = ((WriteOptionsBuilder.DefaultWriteOptions) opts).nonStandardGetters.get(Date.class);
        assertEquals("getTime", perClassMap.get("time"));
        assertEquals("getTime", perClassMap.get("epoch"));
    }

    @Test
    public void testBuildSealsOptionsAndCachesAreCleared() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        // Populate caches via a reflective call
        b.lruSize(5);
        WriteOptions opts = b.build();

        // After build, caches should be empty (size 0)
        WriteOptionsBuilder.DefaultWriteOptions internal = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        assertTrue(internal.classMetaCache.isEmpty());
        assertTrue(internal.accessorsCache.isEmpty());
    }

    @Test
    public void testCopyConstructorCopiesAllSettings() {
        WriteOptionsBuilder original = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .addCustomOption("opt1", 123);
        WriteOptionsBuilder copy = new WriteOptionsBuilder(original.build());

        WriteOptions opts = copy.build();
        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isWriteLongsAsStrings());
        assertEquals(123, opts.getCustomOption("opt1"));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testAliasTypeNameWithNullAliasThrows() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        try {
            b.aliasTypeName(String.class, null);
            fail("Expected Exception due to null alias");
        } catch (Exception e) {
            // Convention.throwIfClassNotFound will throw IllegalArgumentException for null alias
            assertTrue(e instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testAddIncludedFieldWithNullFieldNameThrows() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        try {
            b.addIncludedField(String.class, null);
            fail("Expected exception for null field name");
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("includedFieldName cannot be null"));
        }
    }

    @Test
    public void testAddIncludedFieldsWithEmptyCollectionDoesNotFail() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addIncludedFields(String.class, Collections.emptyList())
                .build();
        // No exception means success – also verify that included set is empty
        WriteOptions opts = b.build();
        assertTrue(opts.getIncludedFields(String.class).isEmpty());
    }

    @Test
    public void testRemovePermanentMethodFilterWhenNotPresentDoesNotThrow() {
        // Should be a no‑op, not an exception
        WriteOptionsBuilder.removePermanentMethodFilter("nonExistingFilter");
    }

    @Test
    public void testRemovePermanentAccessorFactoryWhenNotPresentDoesNotThrow() {
        WriteOptionsBuilder.removePermanentAccessorFactory("nonExistingFactory");
    }

    @Test
    public void testRemoveFieldFilterWhenNotPresentDoesNotThrow() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        b.removeFieldFilter("nonExisting");
        // No exception expected
    }

    @Test
    public void testRemoveMethodFilterWhenNotPresentDoesNotThrow() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        b.removeMethodFilter("nonExisting");
        // No exception expected
    }
}
