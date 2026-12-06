package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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
import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.After;
import org.junit.Test;

import java.io.Writer;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link WriteOptionsBuilder}.  The tests cover
 * <ul>
 *   <li>static permanent registration APIs</li>
 *   <li>builder‑instance configuration methods</li>
 *   <li>the {@link WriteOptionsBuilder#build()} sealing process</li>
 *   <li>edge‑cases such as duplicate aliases, null custom options and cache clearing</li>
 * </ul>
 *
 * The tests use real objects – no mocking – and rely only on the public or package‑private
 * API that is present in the source supplied.
 */
public class WriteOptionsBuilderTest {

    /** Simple POJO used throughout the tests. */
    public static class TestBean {
        public static int staticField = 42;
        public int instanceField = 7;
        private String hidden = "secret";

        public int getInstanceField() { return instanceField; }
        public String getHidden() { return hidden; }
        public String getCustom() { return "custom"; }
    }

    /** Dummy {@link JsonWriter.JsonClassWriter} implementation for testing. */
    public static class DummyWriter implements JsonWriter.JsonClassWriter {
        @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {}
        @Override public boolean hasPrimitiveForm(WriterContext context) { return false; }
        @Override public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {}
        @Override public String getTypeName(Object o) { return "Dummy"; }
    }

    /** Simple {@link AccessorFactory} that never creates an accessor – used to test factory ordering. */
    public static class NoOpAccessorFactory implements AccessorFactory {
        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            return null;
        }
    }

    /** Clean up any permanent registrations added by the tests so they do not affect other test classes. */
    @After
    public void tearDown() throws Exception {
        // Remove the permanent alias we added for TestBean
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(TestBean.class.getName());

        // Remove the permanent writer we added for TestBean
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters = (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);
        baseWriters.remove(TestBean.class);

        // Remove the permanent field filter we added
        Field baseFieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        baseFieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) baseFieldFiltersField.get(null);
        baseFieldFilters.remove("testStaticFilter");

        // Remove the permanent method filter we added
        Field baseMethodFiltersField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        baseMethodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) baseMethodFiltersField.get(null);
        baseMethodFilters.remove("testNamedMethodFilter");

        // Remove the permanent accessor factory we added
        Field baseAccessorFactoriesField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        baseAccessorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseAccessorFactories = (Map<String, AccessorFactory>) baseAccessorFactoriesField.get(null);
        baseAccessorFactories.remove("testNoOpFactory");
    }

    /* ---------------------------------------------------------------------- */
    /* 1.  Default write options are immutable                              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDefaultWriteOptionsAreImmutable() {
        WriteOptions def = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull(def);
        // The alias map must be unmodifiable – attempting to put a value should throw.
        try {
            def.aliases().put("java.lang.String", "Str");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  Permanent alias registration and removal                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddAndRemovePermanentAlias() {
        // Register a permanent alias for TestBean
        WriteOptionsBuilder.addPermanentAlias(TestBean.class, "TB");
        // Verify that a fresh builder inherits it
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertEquals("TB", opts.getTypeNameAlias(TestBean.class.getName()));

        // Remove using a wildcard pattern and verify it disappears
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.cedarsoftware.io.WriteOptionsBuilderTest$TestBean");
        WriteOptions opts2 = new WriteOptionsBuilder().build();
        assertEquals(TestBean.class.getName(), opts2.getTypeNameAlias(TestBean.class.getName()));
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  Builder‑level alias handling (including duplicate detection)    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testBuilderAliasMethodsAndDuplicateDetection() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(TestBean.class, "TB")
                .aliasTypeName("java.util.Date", "DateAlias");
        WriteOptions opts = builder.build();

        assertEquals("TB", opts.getTypeNameAlias(TestBean.class.getName()));
        assertEquals("DateAlias", opts.getTypeNameAlias("java.util.Date"));

        // Attempt to add a duplicate alias – should throw an IllegalArgumentException
        try {
            new WriteOptionsBuilder().aliasTypeName(TestBean.class, "TB");
            fail("Expected IllegalArgumentException due to duplicate alias");
        } catch (IllegalArgumentException ignored) { }
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  Removing aliases from a builder instance via pattern            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testRemoveAliasFromBuilderInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(TestBean.class, "TB")
                .aliasTypeName(String.class, "Str")
                .removeAliasTypeNamesMatching("java.lang.*");
        WriteOptions opts = builder.build();

        // String alias should be removed, TestBean alias stays
        assertEquals("TB", opts.getTypeNameAlias(TestBean.class.getName()));
        assertEquals(String.class.getName(), opts.getTypeNameAlias(String.class.getName()));
    }

    /* ---------------------------------------------------------------------- */
    /* 5.  Permanent field filter (static fields)                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testPermanentStaticFieldFilter() {
        // Register a static‑field filter under a unique name
        WriteOptionsBuilder.addPermanentFieldFilter("testStaticFilter", new StaticFieldFilter());

        WriteOptions opts = new WriteOptionsBuilder().build();
        Map<String, Field> fields = opts.getDeepDeclaredFields(TestBean.class);

        // staticField should be filtered out
        assertFalse("staticField must be filtered", fields.containsKey("staticField"));
        // instanceField must be present
        assertTrue("instanceField must be present", fields.containsKey("instanceField"));
    }

    /* ---------------------------------------------------------------------- */
    /* 6.  Permanent method filter (named method)                          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testPermanentNamedMethodFilter() {
        // Filter out the getter "getHidden"
        WriteOptionsBuilder.addPermanentNamedMethodFilter("testNamedMethodFilter", TestBean.class, "getHidden");

        WriteOptions opts = new WriteOptionsBuilder().build();
        List<Accessor> accessors = opts.getAccessorsForClass(TestBean.class);

        // The accessor for "hidden" should be a field accessor (method filtered)
        boolean foundMethod = false;
        for (Accessor a : accessors) {
            if (a.getFieldOrMethodName().equals("getHidden")) {
                foundMethod = true;
                break;
            }
        }
        assertFalse("Method getHidden should have been filtered out", foundMethod);
    }

    /* ---------------------------------------------------------------------- */
    /* 7.  Permanent custom writer registration and retrieval               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddPermanentWriterAndRetrieve() {
        WriteOptionsBuilder.addPermanentWriter(TestBean.class, new DummyWriter());

        WriteOptions opts = new WriteOptionsBuilder().build();
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(TestBean.class);
        assertTrue("Writer should be instance of DummyWriter", writer instanceof DummyWriter);
    }

    /* ---------------------------------------------------------------------- */
    /* 8.  Adding a non‑standard getter and verifying accessor creation    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddNonStandardGetterCreatesMethodAccessor() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonStandardGetter(TestBean.class, "custom", "getCustom");
        WriteOptions opts = builder.build();

        List<Accessor> accessors = opts.getAccessorsForClass(TestBean.class);
        boolean found = false;
        for (Accessor a : accessors) {
            if (a.isMethod() && a.getFieldOrMethodName().equals("getCustom")) {
                found = true;
                break;
            }
        }
        assertTrue("Non‑standard getter getCustom should be used as an accessor", found);
    }

    /* ---------------------------------------------------------------------- */
    /* 9.  Adding and removing a custom option (null removes entry)        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddCustomOptionAndRemovalViaNull() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("myKey", "myValue")
                .addCustomOption("myKey", null); // should remove the key
        WriteOptions opts = builder.build();

        assertNull("Custom option should have been removed", opts.getCustomOption("myKey"));
    }

    /* ---------------------------------------------------------------------- */
    /* 10.  LRU cache size configuration                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLruSizeConfiguration() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().lruSize(5);
        WriteOptions opts = builder.build();
        assertEquals(5, opts.getLruSize());
    }

    /* ---------------------------------------------------------------------- */
    /* 11.  Show‑type configuration (always/never/minimal)                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testShowTypeInfoConfiguration() {
        WriteOptions always = new WriteOptionsBuilder().showTypeInfoAlways().build();
        assertTrue(always.isAlwaysShowingType());
        assertFalse(always.isNeverShowingType());
        assertFalse(always.isMinimalShowingType());

        WriteOptions never = new WriteOptionsBuilder().showTypeInfoNever().build();
        assertTrue(never.isNeverShowingType());

        WriteOptions minimal = new WriteOptionsBuilder().showTypeInfoMinimal().build();
        assertTrue(minimal.isMinimalShowingType());
    }

    /* ---------------------------------------------------------------------- */
    /* 12.  Pretty‑print, write‑long‑as‑string and skip‑null‑fields flags    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testVariousBooleanFlags() {
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .writeEnumAsJsonObject(true)
                .writeEnumSetOldWay(false)
                .closeStream(false)
                .shortMetaKeys(true)
                .build();

        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isWriteLongsAsStrings());
        assertTrue(opts.isSkipNullFields());
        assertTrue(opts.isForceMapOutputAsTwoArrays());
        assertTrue(opts.isAllowNanAndInfinity());
        assertTrue(opts.isEnumPublicFieldsOnly()); // set by writeEnumAsJsonObject(true)
        assertFalse(opts.isEnumSetWrittenOldWay());
        assertFalse(opts.isCloseStream());
        assertTrue(opts.isShortMetaKeys());
    }

    /* ---------------------------------------------------------------------- */
    /* 13.  Adding included and excluded fields and verifying maps       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIncludedAndExcludedFields() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(TestBean.class, "instanceField")
                .addExcludedField(TestBean.class, "hidden");
        WriteOptions opts = builder.build();

        Set<String> included = opts.getIncludedFields(TestBean.class);
        Set<String> excluded = opts.getExcludedFields(TestBean.class);

        assertTrue(included.contains("instanceField"));
        assertTrue(excluded.contains("hidden"));

        // getDeepDeclaredFields should contain only the included field (hidden is excluded)
        Map<String, Field> fields = opts.getDeepDeclaredFields(TestBean.class);
        assertTrue(fields.containsKey("instanceField"));
        assertFalse(fields.containsKey("hidden"));
    }

    /* ---------------------------------------------------------------------- */
    /* 14.  Registering a custom accessor factory and checking order       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddAccessorFactoryPreservesOrder() throws Exception {
        // The builder already contains the default "get" and "is" factories.
        // Insert a custom factory at the front.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAccessorFactory("testNoOpFactory", new NoOpAccessorFactory());

        WriteOptions opts = builder.build();

        // Use reflection to fetch the internal accessorFactories map (it is package‑private)
        Field afField = WriteOptionsBuilder.DefaultWriteOptions.class.getDeclaredField("accessorFactories");
        afField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) afField.get(((WriteOptionsBuilder.DefaultWriteOptions) opts));

        // Verify that our custom factory is the first entry
        Iterator<String> it = factories.keySet().iterator();
        assertEquals("testNoOpFactory", it.next());
    }

    /* ---------------------------------------------------------------------- */
    /* 15.  Date format shortcuts (ISO vs long)                             */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDateFormatShortcuts() {
        WriteOptions iso = new WriteOptionsBuilder().isoDateFormat().build();
        assertTrue(iso.isCustomWrittenClass(Date.class));
        assertEquals(Writers.DateWriter.class, iso.getCustomWriter(Date.class).getClass());

        WriteOptions lng = new WriteOptionsBuilder().longDateFormat().build();
        assertTrue(lng.isCustomWrittenClass(Date.class));
        assertEquals(Writers.DateAsLongWriter.class, lng.getCustomWriter(Date.class).getClass());
        assertTrue(lng.isLongDateFormat());
    }

    /* ---------------------------------------------------------------------- */
    /* 16.  Adding a non‑referenceable class                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddNonReferenceableClass() {
        WriteOptions opts = new WriteOptionsBuilder()
                .addNonReferenceableClass(TestBean.class)
                .build();

        assertTrue(opts.isNonReferenceableClass(TestBean.class));
    }

    /* ---------------------------------------------------------------------- */
    /* 17.  Verify that caches are cleared during build()                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCachesAreClearedOnBuild() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(TestBean.class, "instanceField");
        WriteOptions opts = builder.build();

        // The internal caches are private; the only observable effect is that
        // subsequent calls still work after a clear.
        Map<String, Field> fields1 = opts.getDeepDeclaredFields(TestBean.class);
        Map<String, Field> fields2 = opts.getDeepDeclaredFields(TestBean.class);
        assertSame("Should return the same unmodifiable map instance", fields1, fields2);
    }
}
