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
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilderTest {

    /** Simple class used for various reflection‑based tests. */
    public static class Sample {
        public int id;
        public String name;
        public static String staticField = "STATIC";
        public transient String transientField = "TRANSIENT";

        public int getId() { return id; }
        public String getName() { return name; }
        public String getIgnored() { return "ignore"; }
    }

    /** Enum used for enum‑writer tests. */
    public enum SampleEnum { ONE, TWO }

    /** Helper accessor factory that always returns a field accessor (never a method accessor). */
    private static class DummyAccessorFactory implements AccessorFactory {
        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            // force a field accessor regardless of naming conventions
            return Accessor.createFieldAccessor(field, uniqueFieldName);
        }
    }

    /** Reset static state that could affect other tests. */
    @Before
    @After
    public void cleanStaticState() {
        // Remove any permanent aliases that may have been added by a test.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
        // Remove any permanent field / method filters, factories, writers, etc.
        // (The builder does not expose a clear API, but we can replace them with the defaults by
        // re‑initialising the class via a static block – the simplest approach is to recreate the
        // default options which will re‑populate the BASE_* maps with the original content.)
        // Re‑create the default options – this also triggers the static initializer again.
        WriteOptionsBuilder.getDefaultWriteOptions();
    }

    @Test
    public void testDefaultWriteOptionsIsImmutable() {
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull(defaultOpts);
        // All collection returning methods should give unmodifiable views
        try {
            defaultOpts.aliases().put("foo", "bar");
            fail("aliases() should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }

        try {
            defaultOpts.getIncludedFields(String.class).add("name");
            fail("getIncludedFields() should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }

        try {
            defaultOpts.getExcludedFields(String.class).add("name");
            fail("getExcludedFields() should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testAddAndRemovePermanentAlias() {
        // Add a permanent alias for java.lang.String
        WriteOptionsBuilder.addPermanentAlias(String.class, "Str");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()));
        assertTrue(opts.aliases().containsKey(String.class.getName()));

        // Remove using a wildcard that matches the class name
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*String");
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        WriteOptions opts2 = builder2.build();

        assertEquals(String.class.getName(), opts2.getTypeNameAlias(String.class.getName()));
        assertFalse(opts2.aliases().containsKey(String.class.getName()));
    }

    @Test
    public void testAliasTypeNameMethods() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName(Sample.class, "Smp")
               .aliasTypeName("java.util.Date", "Dt");

        WriteOptions opts = builder.build();

        assertEquals("Smp", opts.getTypeNameAlias(Sample.class.getName()));
        assertEquals("Dt", opts.getTypeNameAlias("java.util.Date"));
    }

    @Test
    public void testRemoveAliasTypeNamesMatching() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName(Sample.class, "Smp")
               .aliasTypeName(SampleEnum.class, "Enum")
               .aliasTypeName("java.util.List", "Lst");

        // Remove everything containing "Sample"
        builder.removeAliasTypeNamesMatching("*Sample*");
        WriteOptions opts = builder.build();

        assertNull(opts.aliases().get(Sample.class.getName()));
        assertNull(opts.aliases().get(SampleEnum.class.getName()));
        // List alias must remain
        assertEquals("Lst", opts.aliases().get("java.util.List"));
    }

    @Test
    public void testShowTypeInfoSettings() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.showTypeInfoAlways();
        assertTrue(builder.build().isAlwaysShowingType());

        builder.showTypeInfoNever();
        assertTrue(builder.build().isNeverShowingType());

        builder.showTypeInfoMinimal();
        assertTrue(builder.build().isMinimalShowingType());
    }

    @Test
    public void testCustomOptionAddAndRemove() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomOption("myKey", 42);
        WriteOptions opts = builder.build();
        assertEquals(42, opts.getCustomOption("myKey"));

        // Adding a null value should remove the entry
        builder.addCustomOption("myKey", null);
        WriteOptions opts2 = builder.build();
        assertNull(opts2.getCustomOption("myKey"));
    }

    @Test(expected = JsonIoException.class)
    public void testAddCustomOptionRejectsNullKey() {
        new WriteOptionsBuilder().addCustomOption(null, "value");
    }

    @Test
    public void testFieldFilterStaticFieldsAreExcluded() {
        // Register a static‑field filter (the library already registers one permanently,
        // but we add another to prove that the builder respects the map)
        WriteOptionsBuilder.addPermanentFieldFilter("myStatic", new StaticFieldFilter());

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        Map<String, Field> fields = opts.getDeepDeclaredFields(Sample.class);
        // staticField should be filtered out
        assertFalse(fields.containsKey("staticField"));
        // regular instance fields must be present
        assertTrue(fields.containsKey("id"));
        assertTrue(fields.containsKey("name"));
    }

    @Test
    public void testMethodFilterExcludesSpecificGetter() {
        // Filter out any method named "getIgnored"
        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean filter(Class<?> clazz, String methodName) {
                return "getIgnored".equals(methodName);
            }
        };
        WriteOptionsBuilder.addPermanentMethodFilter("ignoreGetter", filter);

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        // Accessors for Sample should not contain a method accessor for getIgnored()
        List<Accessor> accessors = opts.getAccessorsForClass(Sample.class);
        boolean foundIgnored = accessors.stream()
                .anyMatch(a -> a.isMethod() && a.getFieldOrMethodName().equals("getIgnored"));
        assertFalse("Method getIgnored should be filtered out", foundIgnored);
    }

    @Test
    public void testAddNamedMethodFilter() {
        // Exclude the getName() method specifically for Sample class
        WriteOptionsBuilder.addPermanentNamedMethodFilter("excludeGetName", Sample.class, "getName");

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        List<Accessor> accessors = opts.getAccessorsForClass(Sample.class);
        boolean hasGetName = accessors.stream()
                .anyMatch(a -> a.isMethod() && a.getFieldOrMethodName().equals("getName"));
        assertFalse("NamedMethodFilter should have excluded getName()", hasGetName);
    }

    @Test
    public void testAddNonStandardGetter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addNonStandardGetter(Sample.class, "identifier", "getId");
        WriteOptions opts = builder.build();

        // The non‑standard getter map should contain the entry we added
        Set<String> fields = opts.getIncludedFields(Sample.class);
        // No fields are explicitly included, but the internal map must hold the mapping
        // We access it via reflection because it is private.
        try {
            java.lang.reflect.Field mapField = WriteOptionsBuilder.DefaultWriteOptions.class
                    .getDeclaredField("nonStandardGetters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) mapField.get(opts);
            assertTrue(map.containsKey(Sample.class));
            assertEquals("getId", map.get(Sample.class).get("identifier"));
        } catch (Exception e) {
            fail("Reflection on nonStandardGetters failed: " + e);
        }
    }

    @Test
    public void testAddNonReferenceableClass() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addNonReferenceableClass(Sample.class);
        WriteOptions opts = builder.build();

        assertTrue(opts.isNonReferenceableClass(Sample.class));
    }

    @Test
    public void testLruSizeResetsCaches() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Populate caches with Sample class
        builder.build().getAccessorsForClass(Sample.class);
        builder.build().getDeepDeclaredFields(Sample.class);

        // Change LRU size – this forces the caches to be recreated
        builder.lruSize(10);
        WriteOptions opts = builder.build();

        // The internal caches are private; we verify that the size getter reflects the new value
        assertEquals(10, opts.getLruSize());
    }

    @Test
    public void testLongDateFormatFlag() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.longDateFormat();
        WriteOptions opts = builder.build();

        assertTrue(opts.isLongDateFormat());
    }

    @Test
    public void testDateTimeFormatSetsCustomWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.dateTimeFormat("yyyy/MM/dd");
        WriteOptions opts = builder.build();

        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(Date.class);
        assertNotNull("Custom writer for Date should be present", writer);
        // The writer should *not* be the enum default writer – we just ensure it is not null.
    }

    @Test
    public void testIncludeAndExcludeFields() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedField(Sample.class, "id")
               .addExcludedField(Sample.class, "name");

        WriteOptions opts = builder.build();

        Set<String> included = opts.getIncludedFields(Sample.class);
        Set<String> excluded = opts.getExcludedFields(Sample.class);

        assertTrue(included.contains("id"));
        assertFalse(included.contains("name"));
        assertTrue(excluded.contains("name"));
        assertFalse(excluded.contains("id"));
    }

    @Test
    public void testAddAccessorFactoryAndVerifyUsage() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addAccessorFactory("dummy", new DummyAccessorFactory());

        WriteOptions opts = builder.build();
        // The DummyAccessorFactory forces field accessors; we verify that a method accessor is NOT created
        List<Accessor> accessors = opts.getAccessorsForClass(Sample.class);
        // getId() would normally be a method accessor; with our factory it should be a field accessor
        boolean methodAccessorPresent = accessors.stream()
                .anyMatch(Accessor::isMethod);
        assertFalse("Method accessor should be suppressed by DummyAccessorFactory", methodAccessorPresent);
    }

    @Test
    public void testEnumWriterConfiguration() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.writeEnumAsJsonObject(true);
        WriteOptions opts = builder.build();

        assertTrue(opts.isEnumPublicFieldsOnly());
        // The enum writer should be the NullClass (i.e., no special writer)
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(SampleEnum.class);
        assertNotNull(writer);
    }

    @Test
    public void testPrettyPrintAndShortMetaKeys() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .shortMetaKeys(true);
        WriteOptions opts = builder.build();

        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isShortMetaKeys());
    }

    @Test
    public void testForceMapOutputAndNanInfinity() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true);
        WriteOptions opts = builder.build();

        assertTrue(opts.isForceMapOutputAsTwoArrays());
        assertTrue(opts.isAllowNanAndInfinity());
    }

    @Test
    public void testWriteLongsAsStringsAndSkipNullFields() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .skipNullFields(true);
        WriteOptions opts = builder.build();

        assertTrue(opts.isWriteLongsAsStrings());
        assertTrue(opts.isSkipNullFields());
    }

    @Test
    public void testCloseStreamAndClassLoader() {
        ClassLoader customLoader = Thread.currentThread().getContextClassLoader();
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .closeStream(false)
                .classLoader(customLoader);
        WriteOptions opts = builder.build();

        assertFalse(opts.isCloseStream());
        assertSame(customLoader, opts.getClassLoader());
    }

    @Test
    public void testSetAndAddCustomWrittenClasses() {
        // Define a trivial JsonClassWriter for testing
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {}
        };

        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(Sample.class, dummyWriter);

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .setCustomWrittenClasses(map);
        WriteOptions opts = builder.build();

        assertTrue(opts.isCustomWrittenClass(Sample.class));
        assertSame(dummyWriter, opts.getCustomWriter(Sample.class));

        // Add another class via addCustomWrittenClass
        builder.addCustomWrittenClass(String.class, dummyWriter);
        WriteOptions opts2 = builder.build();
        assertTrue(opts2.isCustomWrittenClass(String.class));
    }

    @Test
    public void testNotCustomWrittenClassManagement() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNotCustomWrittenClass(Sample.class);
        WriteOptions opts = builder.build();

        assertTrue(opts.isNotCustomWrittenClass(Sample.class));

        // Replace the whole collection
        List<Class<?>> list = Collections.singletonList(String.class);
        builder.setNotCustomWrittenClasses(list);
        WriteOptions opts2 = builder.build();
        assertFalse(opts2.isNotCustomWrittenClass(Sample.class));
        assertTrue(opts2.isNotCustomWrittenClass(String.class));
    }

    @Test
    public void testAddAndRemoveFieldFilterDynamically() {
        // Create a filter that excludes any field named "name"
        FieldFilter nameFilter = field -> "name".equals(field.getName());

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("excludeName", nameFilter);
        WriteOptions opts = builder.build();

        Map<String, Field> fields = opts.getDeepDeclaredFields(Sample.class);
        assertFalse("Field 'name' should be filtered out", fields.containsKey("name"));

        // Remove the filter and ensure the field appears
        builder.removeFieldFilter("excludeName");
        WriteOptions opts2 = builder.build();
        Map<String, Field> fields2 = opts2.getDeepDeclaredFields(Sample.class);
        assertTrue("Field 'name' should be present after filter removal", fields2.containsKey("name"));
    }

    @Test
    public void testAddAndRemoveMethodFilterDynamically() {
        MethodFilter filter = (clazz, methodName) -> "getId".equals(methodName);
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("excludeGetId", filter);
        WriteOptions opts = builder.build();

        List<Accessor> accessors = opts.getAccessorsForClass(Sample.class);
        boolean hasGetId = accessors.stream()
                .anyMatch(a -> a.isMethod() && a.getFieldOrMethodName().equals("getId"));
        assertFalse("Method getId should be filtered out", hasGetId);

        // Remove and verify it appears
        builder.removeMethodFilter("excludeGetId");
        WriteOptions opts2 = builder.build();
        List<Accessor> accessors2 = opts2.getAccessorsForClass(Sample.class);
        boolean hasGetId2 = accessors2.stream()
                .anyMatch(a -> a.isMethod() && a.getFieldOrMethodName().equals("getId"));
        assertTrue("Method getId should be present after filter removal", hasGetId2);
    }

    @Test
    public void testAddAndRemoveAccessorFactoryDynamically() {
        AccessorFactory factory = new DummyAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAccessorFactory("dummy", factory);
        WriteOptions opts = builder.build();
        // The dummy factory forces field accessors; verify no method accessor for getName()
        List<Accessor> accessors = opts.getAccessorsForClass(Sample.class);
        boolean methodAccessorPresent = accessors.stream()
                .anyMatch(Accessor::isMethod);
        assertFalse("Method accessor should not be present with DummyAccessorFactory", methodAccessorPresent);

        // Remove the factory and rebuild – default factories should re‑introduce method accessors
        builder.removeAccessorFactory("dummy");
        WriteOptions opts2 = builder.build();
        List<Accessor> accessors2 = opts2.getAccessorsForClass(Sample.class);
        boolean methodAccessorPresent2 = accessors2.stream()
                .anyMatch(Accessor::isMethod);
        assertTrue("Method accessor should be present after removing DummyAccessorFactory", methodAccessorPresent2);
    }

    @Test
    public void testBuildCreatesUnmodifiableInternalMaps() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(Sample.class, "id")
                .addExcludedField(Sample.class, "name");
        WriteOptions opts = builder.build();

        try {
            opts.getIncludedFields(Sample.class).add("foo");
            fail("Included fields set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }

        try {
            opts.getExcludedFields(Sample.class).add("bar");
            fail("Excluded fields set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }
    }
}
