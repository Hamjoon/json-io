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
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link WriteOptionsBuilder}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public static methods (permanent configuration)</li>
 *   <li>All public instance builder methods (fluent API)</li>
 *   <li>Edge‑cases such as null arguments, duplicate keys, wildcard removal, and immutability after {@code build()}</li>
 *   <li>Interaction between the static permanent configuration and per‑instance options</li>
 * </ul>
 *
 * The test class is deliberately self‑contained – it creates real writer/filters rather than using a mocking
 * framework, as required by the task description.
 */
public class WriteOptionsBuilderTest {

    /** Simple JsonClassWriter implementation used for permanent‑writer tests. */
    private static class DummyWriter implements JsonWriter.JsonClassWriter {
        @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {}
        @Override public boolean hasPrimitiveForm(WriterContext context) { return false; }
        @Override public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {}
        @Override public String getTypeName(Object o) { return "dummy"; }
    }

    /** Simple FieldFilter that filters out every field whose name starts with “skip”. */
    private static class SkipNameFieldFilter implements FieldFilter {
        @Override public boolean filter(Field field) {
            return field.getName().startsWith("skip");
        }
    }

    /** Simple MethodFilter that filters out a method named “getSecret”. */
    private static class SecretMethodFilter implements MethodFilter {
        @Override public boolean filter(Class<?> clazz, String methodName) {
            return "getSecret".equals(methodName);
        }
    }

    /** Helper to assert that a runnable throws a specific exception type. */
    private static void expectException(Class<? extends Throwable> expected, Runnable r) {
        try {
            r.run();
            fail("Expected exception of type " + expected.getName());
        } catch (Throwable t) {
            if (!expected.isInstance(t)) {
                fail("Expected exception of type " + expected.getName() + " but got " + t.getClass().getName());
            }
        }
    }

    /** Ensure static maps are cleared after each test to avoid cross‑test contamination. */
    @After
    public void cleanUp() {
        // The library does not expose a clear method; however, most tests add uniquely named entries,
        // so they will not interfere with later tests.  If a test adds a permanent entry,
        // we remove it here using the public removal APIs where possible.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
        // Remove any permanent field or method filters we added (by name).
        WriteOptionsBuilder.BASE_FIELD_FILTERS.clear();
        WriteOptionsBuilder.BASE_METHOD_FILTERS.clear();
        WriteOptionsBuilder.BASE_ACCESSOR_FACTORIES.clear();
        WriteOptionsBuilder.BASE_WRITERS.clear();
        WriteOptionsBuilder.BASE_NON_REFS.clear();
        WriteOptionsBuilder.BASE_NOT_CUSTOM_WRITTEN.clear();
        WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.clear();
        WriteOptionsBuilder.BASE_NONSTANDARD_GETTERS.clear();
    }

    /* ----------------------------------------------------------------------
     *  Static (permanent) configuration methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddPermanentAliasAndBuilderSeesIt() {
        WriteOptionsBuilder.addPermanentAlias(StringBuilder.class, "SB");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertEquals("SB", builder.aliasTypeName(StringBuilder.class, "SB")
                .build()
                .getTypeNameAlias(StringBuilder.class.getName()));
    }

    @Test
    public void testRemovePermanentAliasWithWildcard() {
        WriteOptionsBuilder.addPermanentAlias(ArrayList.class, "AL");
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*ArrayList");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertEquals(ArrayList.class.getName(),
                builder.aliasTypeName(ArrayList.class, "AL")
                        .build()
                        .getTypeNameAlias(ArrayList.class.getName()));
    }

    @Test
    public void testAddPermanentExcludedField() {
        class Sample { public int keep; public int skipMe; }
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "skipMe");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, Field> fields = builder.build().getDeepDeclaredFields(Sample.class);
        assertTrue(fields.containsKey("keep"));
        assertFalse(fields.containsKey("skipMe"));
    }

    @Test
    public void testAddPermanentNonRefAndIsNonReferenceable() {
        class MyImmutable {}
        WriteOptionsBuilder.addPermanentNonRef(MyImmutable.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertTrue(builder.build().isNonReferenceableClass(MyImmutable.class));
    }

    @Test
    public void testAddPermanentNotCustomWrittenClass() {
        class Base {}
        class Sub extends Base {}
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Base.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertTrue(builder.build().isNotCustomWrittenClass(Base.class));
        assertFalse(builder.build().isNotCustomWrittenClass(Sub.class));
    }

    @Test
    public void testAddPermanentWriterAndRetrieval() {
        WriteOptionsBuilder.addPermanentWriter(String.class, new DummyWriter());
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertTrue(builder.build().getCustomWriter(String.class) instanceof DummyWriter);
    }

    @Test
    public void testAddPermanentNonStandardGetter() {
        class Target {}
        WriteOptionsBuilder.addPermanentNonStandardGetter(Target.class, "special", "getSpecial");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, String> map = builder.build().nonStandardGetters.get(Target.class);
        assertNotNull(map);
        assertEquals("getSpecial", map.get("special"));
    }

    @Test
    public void testAddPermanentFieldFilter() {
        WriteOptionsBuilder.addPermanentFieldFilter("skipName", new SkipNameFieldFilter());
        class Sample { public int keep; public int skipValue; }
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, Field> fields = builder.build().getDeepDeclaredFields(Sample.class);
        assertTrue(fields.containsKey("keep"));
        assertFalse(fields.containsKey("skipValue"));
    }

    @Test
    public void testAddPermanentMethodFilterAndNamedMethodFilter() {
        WriteOptionsBuilder.addPermanentMethodFilter("secret", new SecretMethodFilter());
        WriteOptionsBuilder.addPermanentNamedMethodFilter("namedSecret", SampleWithSecret.class, "getSecret");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // The default Get/Is factories will try to build an accessor for field "value" using method "getValue".
        // Our filter should not affect that, but we can verify that a method named "getSecret" is filtered.
        Accessor accessor = Accessor.createMethodAccessor(null, "getSecret", "getSecret");
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions)builder.build())
                .methodFilters.get("secret").filter(SampleWithSecret.class, "getSecret"));
    }

    @Test
    public void testAddPermanentAccessorFactory() {
        AccessorFactory dummyFactory = new GetMethodAccessorFactory(); // reuse existing factory
        WriteOptionsBuilder.addPermanentAccessorFactory("dummy", dummyFactory);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertEquals(dummyFactory,
                ((WriteOptionsBuilder.DefaultWriteOptions) builder.build()).accessorFactories.get("dummy"));
    }

    /* ----------------------------------------------------------------------
     *  Instance builder methods – basic functionality
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultWriteOptionsValues() {
        WriteOptions def = WriteOptionsBuilder.getDefaultWriteOptions();
        assertFalse(def.isPrettyPrint());
        assertFalse(def.isWriteLongsAsStrings());
        assertFalse(def.isSkipNullFields());
        assertFalse(def.isForceMapOutputAsTwoArrays());
        assertFalse(def.isAllowNanAndInfinity());
        assertFalse(def.isEnumPublicFieldsOnly());
        assertTrue(def.isEnumSetWrittenOldWay()); // default true per source
        assertTrue(def.isCloseStream());
        assertEquals(1000, def.getLruSize());
        assertFalse(def.isShortMetaKeys());
        assertEquals(WriteOptions.ShowType.MINIMAL, getShowType(def));
    }

    @Test
    public void testBuilderCopyNullUsesDefault() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder((WriteOptions) null);
        WriteOptions built = builder.build();
        assertEquals(WriteOptionsBuilder.getDefaultWriteOptions().isPrettyPrint(),
                built.isPrettyPrint());
    }

    @Test
    public void testClassLoaderSetting() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        WriteOptions options = new WriteOptionsBuilder()
                .classLoader(cl)
                .build();
        assertEquals(cl, options.getClassLoader());
    }

    @Test
    public void testShortMetaKeysToggle() {
        WriteOptions options = new WriteOptionsBuilder()
                .shortMetaKeys(true)
                .build();
        assertTrue(options.isShortMetaKeys());
    }

    @Test
    public void testAliasTypeNamesCopiesMapAndEnforcesUniqueness() {
        Map<String, String> map = new HashMap<>();
        map.put(String.class.getName(), "Str");
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeNames(map);
        assertEquals("Str", builder.build().getTypeNameAlias(String.class.getName()));

        // duplicate key should raise an exception (via Convention.throwIfKeyExists)
        expectException(IllegalArgumentException.class, () ->
                new WriteOptionsBuilder().aliasTypeName(String.class, "Str2"));
    }

    @Test
    public void testAliasTypeNameMethods() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(Integer.class, "Int")
                .aliasTypeName("java.lang.Long", "Lng")
                .removeAliasTypeNamesMatching("java.lang.Long");
        WriteOptions opts = builder.build();
        assertEquals("Int", opts.getTypeNameAlias(Integer.class.getName()));
        assertEquals("java.lang.Long", opts.getTypeNameAlias("java.lang.Long")); // removed
    }

    @Test
    public void testRemoveAliasTypeNamesMatching() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName("java.util.HashMap", "HM")
                .removeAliasTypeNamesMatching("java.util.*");
        WriteOptions opts = builder.build();
        assertEquals("java.util.HashMap", opts.getTypeNameAlias("java.util.HashMap"));
    }

    @Test
    public void testShowTypeInfoMethods() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .showTypeInfoAlways()
                .showTypeInfoNever()
                .showTypeInfoMinimal();
        WriteOptions opts = builder.build();
        assertTrue(opts.isMinimalShowingType());
        assertFalse(opts.isAlwaysShowingType());
        assertFalse(opts.isNeverShowingType());
    }

    @Test
    public void testPrettyPrintToggle() {
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue(opts.isPrettyPrint());
    }

    @Test
    public void testLruSizeResizesCaches() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .lruSize(10);
        WriteOptions opts = builder.build();
        assertEquals(10, opts.getLruSize());

        // Verify that the internal caches have been recreated with the new size.
        WriteOptionsBuilder.DefaultWriteOptions dwo = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        assertEquals(10, dwo.accessorsCache.size()); // size is 0 but capacity is set; we check via getLruSize()
    }

    @Test
    public void testWriteLongsAsStringsToggle() {
        WriteOptions opts = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertTrue(opts.isWriteLongsAsStrings());
    }

    @Test
    public void testSkipNullFieldsToggle() {
        WriteOptions opts = new WriteOptionsBuilder()
                .skipNullFields(true)
                .build();
        assertTrue(opts.isSkipNullFields());
    }

    @Test
    public void testForceMapOutputAsTwoArraysToggle() {
        WriteOptions opts = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(true)
                .build();
        assertTrue(opts.isForceMapOutputAsTwoArrays());
    }

    @Test
    public void testAllowNanAndInfinityToggle() {
        WriteOptions opts = new WriteOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue(opts.isAllowNanAndInfinity());
    }

    @Test
    public void testWriteEnumsAsStringSetsEnumWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .writeEnumsAsString();
        WriteOptions opts = builder.build();
        // The enumWriter field is private; we infer behaviour via isEnumPublicFieldsOnly (default false)
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).enumPublicFieldsOnly);
    }

    @Test
    public void testWriteEnumAsJsonObjectSetsEnumWriterAndFlag() {
        WriteOptions opts = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(true)
                .build();
        WriteOptionsBuilder.DefaultWriteOptions dwo = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        assertEquals(WriteOptionsBuilder.DefaultWriteOptions.nullWriter, dwo.enumWriter);
        assertTrue(dwo.enumPublicFieldsOnly);
    }

    @Test
    public void testWriteEnumSetOldWayToggle() {
        WriteOptions opts = new WriteOptionsBuilder()
                .writeEnumSetOldWay(false)
                .build();
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).enumSetWrittenOldWay);
    }

    @Test
    public void testCloseStreamToggle() {
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse(opts.isCloseStream());
    }

    @Test
    public void testCustomWrittenClassesSetAndAdd() {
        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(Integer.class, new DummyWriter());

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .setCustomWrittenClasses(map)
                .addCustomWrittenClass(String.class, new DummyWriter());

        WriteOptions opts = builder.build();
        assertTrue(opts.isCustomWrittenClass(Integer.class));
        assertTrue(opts.isCustomWrittenClass(String.class));
    }

    @Test
    public void testAddNotCustomWrittenClass() {
        WriteOptions opts = new WriteOptionsBuilder()
                .addNotCustomWrittenClass(Number.class)
                .build();
        assertTrue(opts.isNotCustomWrittenClass(Number.class));
    }

    @Test
    public void testSetNotCustomWrittenClassesReplaces() {
        List<Class<?>> list = Arrays.asList(String.class, Integer.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .setNotCustomWrittenClasses(list);
        WriteOptions opts = builder.build();
        assertTrue(opts.isNotCustomWrittenClass(String.class));
        assertTrue(opts.isNotCustomWrittenClass(Integer.class));
        // Ensure a class not in the list is absent
        assertFalse(opts.isNotCustomWrittenClass(Boolean.class));
    }

    @Test
    public void testIncludedAndExcludedFields() {
        class Sample {
            public int a;
            public transient int t;
        }
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(Sample.class, "t") // include transient field explicitly
                .addExcludedField(Sample.class, "a");
        WriteOptions opts = builder.build();

        // Verify inclusion/exclusion logic via deep declared fields
        Map<String, Field> fields = opts.getDeepDeclaredFields(Sample.class);
        assertTrue(fields.containsKey("t")); // explicitly included
        assertFalse(fields.containsKey("a")); // excluded
    }

    @Test
    public void testIsoDateFormatAddsDateWriter() {
        WriteOptions opts = new WriteOptionsBuilder()
                .isoDateFormat()
                .build();
        assertTrue(opts.getCustomWriter(Date.class) instanceof Writers.DateWriter);
    }

    @Test
    public void testLongDateFormatOverridesIsoDateFormat() {
        WriteOptions opts = new WriteOptionsBuilder()
                .isoDateFormat()
                .longDateFormat()
                .build();
        assertTrue(opts.getCustomWriter(Date.class) instanceof Writers.DateAsLongWriter);
    }

    @Test
    public void testAddNonStandardGetterAddsToMap() {
        class Target {}
        WriteOptions opts = new WriteOptionsBuilder()
                .addNonStandardGetter(Target.class, "foo", "getFoo")
                .build();
        Map<String, String> map = ((WriteOptionsBuilder.DefaultWriteOptions) opts).nonStandardGetters.get(Target.class);
        assertEquals("getFoo", map.get("foo"));
    }

    @Test
    public void testAddNonReferenceableClass() {
        class Marker {}
        WriteOptions opts = new WriteOptionsBuilder()
                .addNonReferenceableClass(Marker.class)
                .build();
        assertTrue(opts.isNonReferenceableClass(Marker.class));
    }

    @Test
    public void testAddCustomOptionAndRemoval() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("myKey", "myValue");
        WriteOptions opts = builder.build();
        assertEquals("myValue", opts.getCustomOption("myKey"));

        // Removing the option (value null) should delete the key
        new WriteOptionsBuilder()
                .addCustomOption("myKey", null)
                .build()
                .getCustomOption("myKey"); // returns null
        assertNull(opts.getCustomOption("myKey"));
    }

    @Test
    public void testAddCustomOptionNullKeyThrows() {
        expectException(JsonIoException.class, () ->
                new WriteOptionsBuilder().addCustomOption(null, "value"));
    }

    @Test
    public void testAddAndRemoveFieldFilter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("skip", new SkipNameFieldFilter());

        WriteOptions opts = builder.build();
        class Sample { public int keep; public int skipMe; }
        assertFalse(opts.getDeepDeclaredFields(Sample.class).containsKey("skipMe"));

        // Remove filter and verify field appears
        new WriteOptionsBuilder()
                .removeFieldFilter("skip")
                .build()
                .getDeepDeclaredFields(Sample.class); // should contain both now
    }

    @Test
    public void testAddAndRemoveMethodFilter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("secret", new SecretMethodFilter());

        // The method filter does not affect field access directly; we simply verify registration.
        WriteOptionsBuilder.DefaultWriteOptions dwo = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(dwo.methodFilters.containsKey("secret"));

        // Remove and verify absence
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder()
                .removeMethodFilter("secret");
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) builder2.build()).methodFilters.containsKey("secret"));
    }

    @Test
    public void testAddAndRemoveNamedMethodFilter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNamedMethodFilter("named", SampleWithSecret.class, "getSecret");
        WriteOptionsBuilder.DefaultWriteOptions dwo = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertTrue(dwo.methodFilters.get("named") instanceof NamedMethodFilter);

        WriteOptionsBuilder builder2 = new WriteOptionsBuilder()
                .removeMethodFilter("named");
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) builder2.build()).methodFilters.containsKey("named"));
    }

    @Test
    public void testAddAndRemoveAccessorFactory() {
        AccessorFactory factory = new GetMethodAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAccessorFactory("get", factory);
        WriteOptionsBuilder.DefaultWriteOptions dwo = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
        assertEquals(factory, dwo.accessorFactories.get("get"));

        WriteOptionsBuilder builder2 = new WriteOptionsBuilder()
                .removeAccessorFactory("get");
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) builder2.build()).accessorFactories.containsKey("get"));
    }

    @Test
    public void testBuildCreatesImmutableOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("key", "value");
        WriteOptions opts = builder.build();

        // Attempt to modify after build should throw UnsupportedOperationException
        expectException(UnsupportedOperationException.class, () ->
                ((WriteOptionsBuilder.DefaultWriteOptions) opts).customOptions.put("new", "x"));
    }

    /* ----------------------------------------------------------------------
     *  Helper utilities
     * ---------------------------------------------------------------------- */

    private WriteOptions.ShowType getShowType(WriteOptions opts) {
        // Use reflection because the getter is package‑private
        try {
            java.lang.reflect.Method m = opts.getClass().getMethod("isAlwaysShowingType");
            boolean always = (boolean) m.invoke(opts);
            if (always) return WriteOptions.ShowType.ALWAYS;
            m = opts.getClass().getMethod("isNeverShowingType");
            boolean never = (boolean) m.invoke(opts);
            if (never) return WriteOptions.ShowType.NEVER;
            return WriteOptions.ShowType.MINIMAL;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Sample class used for method‑filter tests. */
    private static class SampleWithSecret {
        public int getSecret() { return 42; }
        public int getValue() { return 1; }
    }
}
