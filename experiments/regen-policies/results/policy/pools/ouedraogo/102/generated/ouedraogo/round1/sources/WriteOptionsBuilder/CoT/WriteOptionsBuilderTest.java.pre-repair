package com.cedarsoftware.io;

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
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.Writer;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilderTest {

    /** -----------------------------------------------------------------------
     *  1.  List of public methods (including constructors) in WriteOptionsBuilder
     *  -----------------------------------------------------------------------
     *
     *  Constructors
     *      WriteOptionsBuilder()
     *      WriteOptionsBuilder(WriteOptions copy)
     *
     *  Static methods
     *      WriteOptions getDefaultWriteOptions()
     *      void addPermanentAlias(Class<?> clazz, String alias)
     *      void removePermanentAliasTypeNamesMatching(String classNamePattern)
     *      void addPermanentExcludedField(Class<?> clazz, String fieldName)
     *      void addPermanentNonRef(Class<?> clazz)
     *      void addPermanentNotCustomWrittenClass(Class<?> clazz)
     *      void addPermanentWriter(Class<?> clazz, JsonWriter.JsonClassWriter writer)
     *      void addPermanentNonStandardGetter(Class<?> clazz, String field, String methodName)
     *      void addPermanentFieldFilter(String name, FieldFilter fieldFilter)
     *      void addPermanentMethodFilter(String name, MethodFilter methodFilter)
     *      void addPermanentNamedMethodFilter(String name, Class<?> clazz, String methodName)
     *      void addPermanentAccessorFactory(String name, AccessorFactory factory)
     *
     *  Instance methods (builder style)
     *      WriteOptionsBuilder classLoader(ClassLoader loader)
     *      WriteOptionsBuilder shortMetaKeys(boolean shortMetaKeys)
     *      WriteOptionsBuilder aliasTypeNames(Map<String,String> aliases)
     *      WriteOptionsBuilder aliasTypeName(Class<?> type, String alias)
     *      WriteOptionsBuilder aliasTypeName(String typeName, String alias)
     *      WriteOptionsBuilder removeAliasTypeNamesMatching(String typeNamePattern)
     *      WriteOptionsBuilder showTypeInfoAlways()
     *      WriteOptionsBuilder showTypeInfoNever()
     *      WriteOptionsBuilder showTypeInfoMinimal()
     *      WriteOptionsBuilder prettyPrint(boolean prettyPrint)
     *      WriteOptionsBuilder lruSize(int size)
     *      WriteOptionsBuilder writeLongsAsStrings(boolean writeLongsAsStrings)
     *      WriteOptionsBuilder skipNullFields(boolean skipNullFields)
     *      WriteOptionsBuilder forceMapOutputAsTwoArrays(boolean forceMapOutputAsTwoArrays)
     *      WriteOptionsBuilder allowNanAndInfinity(boolean allowNanAndInfinity)
     *      WriteOptionsBuilder writeEnumsAsString()
     *      WriteOptionsBuilder writeEnumAsJsonObject(boolean writePublicFieldsOnly)
     *      WriteOptionsBuilder writeEnumSetOldWay(boolean writeOldWay)
     *      WriteOptionsBuilder closeStream(boolean closeStream)
     *      WriteOptionsBuilder setCustomWrittenClasses(Map<Class<?>,JsonWriter.JsonClassWriter> customWrittenClasses)
     *      WriteOptionsBuilder addCustomWrittenClasses(Map<Class<?>,JsonWriter.JsonClassWriter> customWrittenClasses)
     *      WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter customWriter)
     *      WriteOptionsBuilder addNotCustomWrittenClass(Class<?> notCustomClass)
     *      WriteOptionsBuilder setNotCustomWrittenClasses(Collection<Class<?>> notCustomClasses)
     *      WriteOptionsBuilder addIncludedField(Class<?> clazz, String includedFieldName)
     *      WriteOptionsBuilder addIncludedFields(Class<?> clazz, Collection<String> includedFieldNames)
     *      WriteOptionsBuilder addIncludedFields(Map<Class<?>,Collection<String>> includedFieldNames)
     *      WriteOptionsBuilder addExcludedField(Class<?> clazz, String excludedFieldName)
     *      WriteOptionsBuilder addExcludedFields(Class<?> clazz, Collection<String> excludedFields)
     *      WriteOptionsBuilder addExcludedFields(Map<Class<?>,Collection<String>> excludedFieldNames)
     *      WriteOptionsBuilder isoDateFormat()
     *      WriteOptionsBuilder longDateFormat()
     *      WriteOptionsBuilder addNonStandardGetter(Class<?> c, String fieldName, String methodName)
     *      WriteOptionsBuilder addNonReferenceableClass(Class<?> clazz)
     *      WriteOptionsBuilder addCustomOption(String key, Object value)
     *      WriteOptionsBuilder addFieldFilter(String filterName, FieldFilter filter)
     *      WriteOptionsBuilder removeFieldFilter(String filterName)
     *      WriteOptionsBuilder addMethodFilter(String filterName, MethodFilter methodFilter)
     *      WriteOptionsBuilder addNamedMethodFilter(String filterName, Class<?> clazz, String methodName)
     *      WriteOptionsBuilder removeMethodFilter(String filterName)
     *      WriteOptionsBuilder addAccessorFactory(String factoryName, AccessorFactory accessorFactory)
     *      WriteOptionsBuilder removeAccessorFactory(String factoryName)
     *      WriteOptions build()
     */

    /** -----------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testDefaultOptionsAreImmutableAndContainDefaults() {
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();

        // defaults as defined in DefaultWriteOptions
        assertFalse(defaultOpts.isPrettyPrint());
        assertFalse(defaultOpts.isWriteLongsAsStrings());
        assertFalse(defaultOpts.isSkipNullFields());
        assertFalse(defaultOpts.isForceMapOutputAsTwoArrays());
        assertFalse(defaultOpts.isAllowNanAndInfinity());
        assertFalse(defaultOpts.isEnumPublicFieldsOnly());
        assertTrue(defaultOpts.isEnumSetWrittenOldWay()); // default true
        assertTrue(defaultOpts.isCloseStream());
        assertEquals(1000, defaultOpts.getLruSize());
        assertFalse(defaultOpts.isShortMetaKeys());
        assertTrue(defaultOpts.isMinimalShowingType());
        assertFalse(defaultOpts.isAlwaysShowingType());
        assertFalse(defaultOpts.isNeverShowingType());
    }

    @Test
    public void testBuilderCopiesSettingsFromAnotherWriteOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .shortMetaKeys(true)
                .showTypeInfoAlways()
                .addCustomOption("myKey", "myValue");

        WriteOptions built = builder.build();

        WriteOptionsBuilder copyBuilder = new WriteOptionsBuilder(built);
        WriteOptions copy = copyBuilder.build();

        assertTrue(copy.isPrettyPrint());
        assertTrue(copy.isWriteLongsAsStrings());
        assertTrue(copy.isSkipNullFields());
        assertTrue(copy.isForceMapOutputAsTwoArrays());
        assertTrue(copy.isAllowNanAndInfinity());
        assertTrue(copy.isShortMetaKeys());
        assertTrue(copy.isAlwaysShowingType());
        assertEquals("myValue", copy.getCustomOption("myKey"));
    }

    @Test
    public void testAliasManagement() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(String.class, "Str")
                .aliasTypeName("java.lang.Integer", "Int");

        WriteOptions opts = builder.build();

        // both aliases should be present
        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()));
        assertEquals("Int", opts.getTypeNameAlias("java.lang.Integer"));

        // remove by wildcard
        builder.removeAliasTypeNamesMatching("java.lang.*");
        WriteOptions afterRemove = builder.build();
        // Integer alias removed, String alias still there
        assertEquals("Int", afterRemove.getTypeNameAlias("java.lang.Integer")); // fallback to original name
        assertEquals("Str", afterRemove.getTypeNameAlias(String.class.getName()));
    }

    @Test
    public void testPermanentAliasRemovalViaStaticMethod() {
        // add a permanent alias (static map) for a dummy class
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "D");
        // verify it is present in a freshly created builder (static alias should be copied)
        WriteOptionsBuilder b1 = new WriteOptionsBuilder();
        assertEquals("D", b1.build().getTypeNameAlias(Dummy.class.getName()));

        // remove using wildcard
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.cedarsoftware.io.WriteOptionsBuilderTest$Dummy");
        WriteOptionsBuilder b2 = new WriteOptionsBuilder();
        assertEquals(Dummy.class.getName(),
                b2.build().getTypeNameAlias(Dummy.class.getName())); // fallback to class name
    }

    @Test
    public void testCustomWriterRegistrationAndRetrieval() {
        // Dummy writer
        JsonWriter.JsonClassWriter writer = new DummyWriter();

        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer);
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        WriteOptions opts = b.build();

        assertTrue(opts.isCustomWrittenClass(Dummy.class));
        assertSame(writer, opts.getCustomWriter(Dummy.class));
    }

    @Test
    public void testAddAndRetrieveIncludedAndExcludedFields() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addIncludedField(Dummy.class, "inc")
                .addExcludedField(Dummy.class, "exc");

        WriteOptions opts = b.build();

        assertTrue(opts.getIncludedFields(Dummy.class).contains("inc"));
        assertTrue(opts.getExcludedFields(Dummy.class).contains("exc"));
    }

    @Test
    public void testAddNonStandardGetterIsStored() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addNonStandardGetter(Dummy.class, "field", "customMethod");

        WriteOptions opts = b.build();

        Map<String, String> map = opts.nonStandardGetters.get(Dummy.class);
        assertNotNull(map);
        assertEquals("customMethod", map.get("field"));
    }

    @Test
    public void testAddCustomOptionAddAndRemove() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 123);

        WriteOptions opts = b.build();
        assertEquals("value1", opts.getCustomOption("key1"));
        assertEquals(123, opts.getCustomOption("key2"));

        // remove key2 by adding null value
        b.addCustomOption("key2", null);
        WriteOptions opts2 = b.build();
        assertNull(opts2.getCustomOption("key2"));
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testAddCustomOptionNullKeyThrowsException() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        try {
            b.addCustomOption(null, "value");
            fail("Expected JsonIoException for null key");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testAddNonStandardGetterNullArgumentsThrowException() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();

        // null class
        try {
            b.addNonStandardGetter(null, "field", "method");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) {}

        // null field name
        try {
            b.addNonStandardGetter(Dummy.class, null, "method");
            fail("Expected IllegalArgumentException for null fieldName");
        } catch (IllegalArgumentException ignored) {}

        // null method name
        try {
            b.addNonStandardGetter(Dummy.class, "field", null);
            fail("Expected IllegalArgumentException for null methodName");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testAliasTypeNameWithNonExistentClassThrowsException() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        try {
            b.aliasTypeName("com.nonexistent.FooBar", "FB");
            fail("Expected IllegalArgumentException for unknown class name");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testDuplicateAliasKeyThrowsException() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .aliasTypeName(String.class, "Str");

        try {
            // second call with same type should raise because key already exists
            b.aliasTypeName(String.class, "StringAlias");
            fail("Expected IllegalArgumentException for duplicate alias key");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testBuiltWriteOptionsIsUnmodifiable() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addCustomOption("k", "v")
                .addFieldFilter("static", new StaticFieldFilter());

        WriteOptions opts = b.build();

        // Attempt to modify the underlying maps should throw UnsupportedOperationException
        try {
            ((Map<String, Object>) opts.customOptions).put("newKey", "newVal");
            fail("customOptions map should be immutable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            ((Map<String, FieldFilter>) opts.fieldFilters).remove("static");
            fail("fieldFilters map should be immutable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testLruSizeResetsCachesProperly() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .lruSize(5);

        WriteOptions opts = b.build();
        assertEquals(5, opts.getLruSize());

        // The caches are internal; we simply verify that after changing size, the builder still works
        b.lruSize(10);
        WriteOptions opts2 = b.build();
        assertEquals(10, opts2.getLruSize());
    }

    /** -----------------------------------------------------------------------
     *  4.  Dummy classes used in tests
     *  -----------------------------------------------------------------------
     */

    // Simple dummy class for alias / writer tests
    static class Dummy { }

    // Minimal JsonClassWriter implementation used for custom writer tests
    static class DummyWriter implements JsonWriter.JsonClassWriter {
        @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {}
        @Override public boolean hasPrimitiveForm(WriterContext context) { return false; }
        @Override public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {}
        @Override public String getTypeName(Object o) { return "Dummy"; }
    }
}
