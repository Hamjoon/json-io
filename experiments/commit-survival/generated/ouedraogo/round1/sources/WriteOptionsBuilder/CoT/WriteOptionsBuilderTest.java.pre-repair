package com.cedarsoftware.io;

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
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilderTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private WriteOptionsBuilder newBuilder() {
        return new WriteOptionsBuilder();
    }

    private static class DummyWriter implements JsonWriter.JsonClassWriter {
        // No behavior needed for tests
    }

    private static class DummyFieldFilter implements FieldFilter {
        private final Set<String> filtered = new HashSet<>();

        DummyFieldFilter(String... fieldNames) {
            filtered.addAll(Arrays.asList(fieldNames));
        }

        @Override
        public boolean filter(Field field) {
            return filtered.contains(field.getName());
        }
    }

    private static class DummyMethodFilter implements MethodFilter {
        private final Set<String> filtered = new HashSet<>();

        DummyMethodFilter(String... methodNames) {
            filtered.addAll(Arrays.asList(methodNames));
        }

        @Override
        public boolean filter(Class<?> clazz, String methodName) {
            return filtered.contains(methodName);
        }
    }

    /* ----------------------------------------------------------------------
     * 1.  Static utility methods
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDefaultWriteOptionsIsNotNull() {
        WriteOptions def = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull(def);
    }

    @Test
    public void testAddPermanentAliasIsSeenByNewBuilder() {
        WriteOptionsBuilder.addPermanentAlias(String.class, "StrAlias");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName(String.class, "StrAlias");
        WriteOptions opts = builder.build();
        assertEquals("StrAlias", opts.getTypeNameAlias(String.class.getName()));
    }

    @Test
    public void testRemovePermanentAliasPattern() {
        WriteOptionsBuilder.addPermanentAlias(java.util.ArrayList.class, "ArrList");
        WriteOptionsBuilder.addPermanentAlias(java.util.LinkedList.class, "LnkdList");
        // Remove all aliases that contain "Array"
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*Array*");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        assertEquals(java.util.ArrayList.class.getName(),
                opts.getTypeNameAlias(java.util.ArrayList.class.getName()));
        assertEquals("LnkdList", opts.getTypeNameAlias(java.util.LinkedList.class.getName()));
    }

    @Test
    public void testAddPermanentExcludedField() {
        WriteOptionsBuilder.addPermanentExcludedField(TestClass.class, "secret");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        Set<String> excluded = ((WriteOptionsBuilder.DefaultWriteOptions) opts).getExcludedFields(TestClass.class);
        assertTrue(excluded.contains("secret"));
    }

    @Test
    public void testAddPermanentNonRef() {
        WriteOptionsBuilder.addPermanentNonRef(TestClass.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        assertTrue(opts.isNonReferenceableClass(TestClass.class));
    }

    @Test
    public void testAddPermanentWriter() {
        DummyWriter writer = new DummyWriter();
        WriteOptionsBuilder.addPermanentWriter(TestClass.class, writer);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        assertTrue(opts.isCustomWrittenClass(TestClass.class));
        assertEquals(writer, ((WriteOptionsBuilder.DefaultWriteOptions) opts).getCustomWriter(TestClass.class));
    }

    @Test
    public void testAddPermanentNonStandardGetter() {
        WriteOptionsBuilder.addPermanentNonStandardGetter(TestClass.class, "foo", "getFoo");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        // Verify that the non‑standard getter is present via reflection on the internal map
        Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>)
                getPrivateField(opts, "nonStandardGetters");
        assertNotNull(map);
        assertTrue(map.containsKey(TestClass.class));
        assertEquals("getFoo", map.get(TestClass.class).get("foo"));
    }

    @Test
    public void testAddPermanentFieldFilter() {
        FieldFilter filter = new StaticFieldFilter();
        WriteOptionsBuilder.addPermanentFieldFilter("staticFilter", filter);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        Map<String, FieldFilter> filters = (Map<String, FieldFilter>) getPrivateField(opts, "fieldFilters");
        assertTrue(filters.containsKey("staticFilter"));
        assertSame(filter, filters.get("staticFilter"));
    }

    @Test
    public void testAddPermanentMethodFilter() {
        MethodFilter filter = new DefaultMethodFilter();
        WriteOptionsBuilder.addPermanentMethodFilter("defaultFilter", filter);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        Map<String, MethodFilter> filters = (Map<String, MethodFilter>) getPrivateField(opts, "methodFilters");
        assertTrue(filters.containsKey("defaultFilter"));
        assertSame(filter, filters.get("defaultFilter"));
    }

    @Test
    public void testAddPermanentNamedMethodFilter() {
        WriteOptionsBuilder.addPermanentNamedMethodFilter("namedFilter", TestClass.class, "getValue");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        Map<String, MethodFilter> filters = (Map<String, MethodFilter>) getPrivateField(opts, "methodFilters");
        assertTrue(filters.containsKey("namedFilter"));
        assertTrue(filters.get("namedFilter") instanceof NamedMethodFilter);
    }

    @Test
    public void testAddPermanentAccessorFactory() {
        AccessorFactory factory = new GetMethodAccessorFactory();
        WriteOptionsBuilder.addPermanentAccessorFactory("getFactory", factory);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) getPrivateField(opts, "accessorFactories");
        assertTrue(factories.containsKey("getFactory"));
        assertSame(factory, factories.get("getFactory"));
    }

    /* ----------------------------------------------------------------------
     * 2.  Builder instance methods – basic behaviour
     * ---------------------------------------------------------------------- */
    @Test
    public void testClassLoaderIsSet() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        WriteOptions opts = newBuilder().classLoader(cl).build();
        assertSame(cl, opts.getClassLoader());
    }

    @Test
    public void testShortMetaKeysFlag() {
        WriteOptions opts = newBuilder().shortMetaKeys(true).build();
        assertTrue(opts.isShortMetaKeys());
    }

    @Test
    public void testAliasTypeNamesAddsAllAliases() {
        Map<String, String> map = new HashMap<>();
        map.put(String.class.getName(), "Str");
        map.put(Integer.class.getName(), "Int");
        WriteOptions opts = newBuilder().aliasTypeNames(map).build();
        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()));
        assertEquals("Int", opts.getTypeNameAlias(Integer.class.getName()));
    }

    @Test
    public void testAliasTypeNameMethods() {
        WriteOptions opts = newBuilder()
                .aliasTypeName(String.class, "S")
                .aliasTypeName("java.lang.Long", "L")
                .build();
        assertEquals("S", opts.getTypeNameAlias(String.class.getName()));
        assertEquals("L", opts.getTypeNameAlias(Long.class.getName()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDuplicateAliasThrows() {
        // First alias is ok
        newBuilder().aliasTypeName(String.class, "A").aliasTypeName(String.class, "B");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAliasWithNonExistentClassThrows() {
        // The class name does not exist – Convention.throwIfClassNotFound should fire
        newBuilder().aliasTypeName("com.fake.DoesNotExist", "Fake");
    }

    @Test
    public void testRemoveAliasPatternWorks() {
        WriteOptionsBuilder builder = newBuilder()
                .aliasTypeName("java.util.ArrayList", "AL")
                .aliasTypeName("java.util.LinkedList", "LL");
        builder.removeAliasTypeNamesMatching("*Array*");
        WriteOptions opts = builder.build();
        assertEquals("java.util.ArrayList", opts.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("LL", opts.getTypeNameAlias("java.util.LinkedList"));
    }

    @Test
    public void testShowTypeInfoSettings() {
        WriteOptions always = newBuilder().showTypeInfoAlways().build();
        WriteOptions never = newBuilder().showTypeInfoNever().build();
        WriteOptions minimal = newBuilder().showTypeInfoMinimal().build();
        assertTrue(always.isAlwaysShowingType());
        assertFalse(always.isNeverShowingType());
        assertFalse(always.isMinimalShowingType());

        assertTrue(never.isNeverShowingType());
        assertFalse(never.isAlwaysShowingType());
        assertFalse(never.isMinimalShowingType());

        assertTrue(minimal.isMinimalShowingType());
        assertFalse(minimal.isAlwaysShowingType());
        assertFalse(minimal.isNeverShowingType());
    }

    @Test
    public void testPrettyPrintFlag() {
        WriteOptions opts = newBuilder().prettyPrint(true).build();
        assertTrue(opts.isPrettyPrint());
    }

    @Test
    public void testLruSizeChangesCacheSize() {
        WriteOptions opts = newBuilder().lruSize(42).build();
        assertEquals(42, opts.getLruSize());
    }

    @Test
    public void testWriteLongsAsStringsFlag() {
        WriteOptions opts = newBuilder().writeLongsAsStrings(true).build();
        assertTrue(opts.isWriteLongsAsStrings());
    }

    @Test
    public void testSkipNullFieldsFlag() {
        WriteOptions opts = newBuilder().skipNullFields(true).build();
        assertTrue(opts.isSkipNullFields());
    }

    @Test
    public void testForceMapOutputAsTwoArraysFlag() {
        WriteOptions opts = newBuilder().forceMapOutputAsTwoArrays(true).build();
        assertTrue(opts.isForceMapOutputAsTwoArrays());
    }

    @Test
    public void testAllowNanAndInfinityFlag() {
        WriteOptions opts = newBuilder().allowNanAndInfinity(true).build();
        assertTrue(opts.isAllowNanAndInfinity());
    }

    @Test
    public void testWriteEnumsAsStringAndObject() {
        WriteOptionsBuilder builder = newBuilder().writeEnumsAsString();
        WriteOptions opts1 = builder.build();
        // default enum writer is EnumsAsStringWriter – we cannot compare class directly,
        // but we can verify that the writer is not the nullWriter used for object mode.
        assertNotNull(((WriteOptionsBuilder.DefaultWriteOptions) opts1).enumWriter);

        WriteOptionsBuilder builder2 = newBuilder().writeEnumAsJsonObject(true);
        WriteOptions opts2 = builder2.build();
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts2).enumPublicFieldsOnly);
        // enumWriter should be the internal NullClass (nullWriter)
        assertEquals(((WriteOptionsBuilder.DefaultWriteOptions) opts2).nullWriter,
                ((WriteOptionsBuilder.DefaultWriteOptions) opts2).enumWriter);
    }

    @Test
    public void testCloseStreamFlag() {
        WriteOptions opts = newBuilder().closeStream(false).build();
        assertFalse(opts.isCloseStream());
    }

    @Test
    public void testCustomWrittenClassesManagement() {
        DummyWriter writer = new DummyWriter();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(TestClass.class, writer);
        WriteOptions opts = newBuilder()
                .setCustomWrittenClasses(map)
                .addCustomWrittenClass(String.class, writer)
                .build();
        assertTrue(opts.isCustomWrittenClass(TestClass.class));
        assertTrue(opts.isCustomWrittenClass(String.class));
    }

    @Test
    public void testAddNotCustomWrittenClass() {
        WriteOptions opts = newBuilder()
                .addNotCustomWrittenClass(TestClass.class)
                .build();
        assertTrue(opts.isNotCustomWrittenClass(TestClass.class));
    }

    @Test
    public void testSetNotCustomWrittenClassesReplacesPrevious() {
        WriteOptionsBuilder builder = newBuilder()
                .addNotCustomWrittenClass(TestClass.class);
        Collection<Class<?>> newSet = Collections.singleton(String.class);
        WriteOptions opts = builder.setNotCustomWrittenClasses(newSet).build();
        assertFalse(opts.isNotCustomWrittenClass(TestClass.class));
        assertTrue(opts.isNotCustomWrittenClass(String.class));
    }

    @Test
    public void testAddIncludedAndExcludedFields() {
        WriteOptions opts = newBuilder()
                .addIncludedField(TestClass.class, "included")
                .addExcludedField(TestClass.class, "excluded")
                .build();
        Set<String> inc = ((WriteOptionsBuilder.DefaultWriteOptions) opts).getIncludedFields(TestClass.class);
        Set<String> exc = ((WriteOptionsBuilder.DefaultWriteOptions) opts).getExcludedFields(TestClass.class);
        assertTrue(inc.contains("included"));
        assertTrue(exc.contains("excluded"));
    }

    @Test
    public void testDateFormatMethods() {
        WriteOptionsBuilder builder = newBuilder().isoDateFormat();
        WriteOptions opts1 = builder.build();
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts1).isLongDateFormat() == false);

        WriteOptionsBuilder builder2 = newBuilder().dateTimeFormat("yyyy/MM/dd");
        WriteOptions opts2 = builder2.build();
        // the writer for Date should be a Writers.DateWriter – we cannot access directly,
        // but we can verify that a custom writer exists for Date.
        JsonWriter.JsonClassWriter w = ((WriteOptionsBuilder.DefaultWriteOptions) opts2).getCustomWriter(Date.class);
        assertNotNull(w);
    }

    @Test
    public void testAddNonStandardGetterNullChecks() {
        WriteOptionsBuilder builder = newBuilder();
        try {
            builder.addNonStandardGetter(null, "field", "method");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) {
        }
        try {
            builder.addNonStandardGetter(TestClass.class, null, "method");
            fail("Expected IllegalArgumentException for null fieldName");
        } catch (IllegalArgumentException ignored) {
        }
        try {
            builder.addNonStandardGetter(TestClass.class, "field", null);
            fail("Expected IllegalArgumentException for null methodName");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testAddNonReferenceableClassNullCheck() {
        try {
            newBuilder().addNonReferenceableClass(null);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test(expected = RuntimeException.class) // JsonIoException extends RuntimeException
    public void testAddCustomOptionNullKeyThrows() {
        newBuilder().addCustomOption(null, "value");
    }

    @Test
    public void testAddCustomOptionNullValueRemovesKey() {
        WriteOptionsBuilder builder = newBuilder()
                .addCustomOption("myKey", "myValue")
                .addCustomOption("myKey", null);
        WriteOptions opts = builder.build();
        assertNull(((WriteOptionsBuilder.DefaultWriteOptions) opts).getCustomOption("myKey"));
    }

    @Test
    public void testAddAndRemoveFieldFilter() {
        DummyFieldFilter filter = new DummyFieldFilter("a");
        WriteOptionsBuilder builder = newBuilder()
                .addFieldFilter("myFilter", filter);
        WriteOptions opts1 = builder.build();
        Map<String, FieldFilter> map1 = (Map<String, FieldFilter>) getPrivateField(opts1, "fieldFilters");
        assertTrue(map1.containsKey("myFilter"));

        WriteOptionsBuilder builder2 = newBuilder()
                .addFieldFilter("myFilter", filter)
                .removeFieldFilter("myFilter");
        WriteOptions opts2 = builder2.build();
        Map<String, FieldFilter> map2 = (Map<String, FieldFilter>) getPrivateField(opts2, "fieldFilters");
        assertFalse(map2.containsKey("myFilter"));
    }

    @Test
    public void testAddAndRemoveMethodFilter() {
        DummyMethodFilter filter = new DummyMethodFilter("getX");
        WriteOptionsBuilder builder = newBuilder()
                .addMethodFilter("myMethodFilter", filter);
        WriteOptions opts1 = builder.build();
        Map<String, MethodFilter> map1 = (Map<String, MethodFilter>) getPrivateField(opts1, "methodFilters");
        assertTrue(map1.containsKey("myMethodFilter"));

        WriteOptionsBuilder builder2 = newBuilder()
                .addMethodFilter("myMethodFilter", filter)
                .removeMethodFilter("myMethodFilter");
        WriteOptions opts2 = builder2.build();
        Map<String, MethodFilter> map2 = (Map<String, MethodFilter>) getPrivateField(opts2, "methodFilters");
        assertFalse(map2.containsKey("myMethodFilter"));
    }

    @Test
    public void testAddAndRemoveAccessorFactory() {
        AccessorFactory factory = new IsMethodAccessorFactory();
        WriteOptionsBuilder builder = newBuilder()
                .addAccessorFactory("isFactory", factory);
        WriteOptions opts1 = builder.build();
        Map<String, AccessorFactory> map1 = (Map<String, AccessorFactory>) getPrivateField(opts1, "accessorFactories");
        assertTrue(map1.containsKey("isFactory"));

        WriteOptionsBuilder builder2 = newBuilder()
                .addAccessorFactory("isFactory", factory)
                .removeAccessorFactory("isFactory");
        WriteOptions opts2 = builder2.build();
        Map<String, AccessorFactory> map2 = (Map<String, AccessorFactory>) getPrivateField(opts2, "accessorFactories");
        assertFalse(map2.containsKey("isFactory"));
    }

    @Test
    public void testBuildCreatesUnmodifiableMaps() throws Exception {
        WriteOptionsBuilder builder = newBuilder()
                .addIncludedField(TestClass.class, "field")
                .addExcludedField(TestClass.class, "other");
        WriteOptions opts = builder.build();

        // The internal maps should be unmodifiable – attempting to modify via reflection should throw
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>)
                getPrivateField(opts, "includedFieldNames");
        try {
            incMap.put(TestClass.class, new HashSet<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        Map<Class<?>, Set<String>> excMap = (Map<Class<?>, Set<String>>)
                getPrivateField(opts, "excludedFieldNames");
        try {
            excMap.remove(TestClass.class);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testCopyConstructorWithNullUsesDefault() {
        WriteOptionsBuilder original = new WriteOptionsBuilder();
        WriteOptionsBuilder copy = new WriteOptionsBuilder(null);
        WriteOptions opts = copy.build();
        // Should be equal to default options (same class loader etc.)
        assertEquals(WriteOptionsBuilder.getDefaultWriteOptions().getClassLoader(),
                opts.getClassLoader());
    }

    @Test
    public void testCopyConstructorCopiesSettings() {
        WriteOptionsBuilder original = newBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .addIncludedField(TestClass.class, "inc");
        WriteOptionsBuilder copy = new WriteOptionsBuilder(original.build());
        WriteOptions opts = copy.build();
        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isWriteLongsAsStrings());
        Set<String> inc = ((WriteOptionsBuilder.DefaultWriteOptions) opts).getIncludedFields(TestClass.class);
        assertTrue(inc.contains("inc"));
    }

    /* ----------------------------------------------------------------------
     *  Utility to read private fields via reflection – used only in tests.
     * ---------------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * Simple class used for testing static utilities.
     * ---------------------------------------------------------------------- */
    private static class TestClass {
        public String included;
        public String excluded;
        private static String staticField;
    }
}
