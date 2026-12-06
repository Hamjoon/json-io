package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder.DefaultWriteOptions;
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
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilderTest {

    // -------------------------------------------------------------------------
    // Helper test classes
    // -------------------------------------------------------------------------

    public static class SimpleBean {
        public String includeMe = "yes";
        public String excludeMe = "no";

        private int value = 42;

        public int getValue() {
            return value;
        }

        // non‑standard getter for field 'epochSecond'
        public long getEpochSecond() {
            return 123456L;
        }
    }

    public static class CustomAccessorFactory implements AccessorFactory {
        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            // Always create a method accessor that points to a method named "customGet" + capitalized field name
            String methodName = "customGet" + Character.toUpperCase(field.getName().charAt(0)) + field.getName().substring(1);
            try {
                return Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
            } catch (Throwable t) {
                return null;
            }
        }
    }

    public static class CustomWriter implements JsonWriter.JsonClassWriter {
        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            // no‑op for test
        }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private final List<String> permanentMethodFilters = new ArrayList<>();
    private final List<String> permanentFieldFilters = new ArrayList<>();
    private final List<String> permanentAccessorFactories = new ArrayList<>();
    private final List<String> permanentWriters = new ArrayList<>();
    private final List<Class<?>> permanentNonRefs = new ArrayList<>();
    private final List<Class<?>> permanentNotCustom = new ArrayList<>();
    private final List<String> permanentAliases = new ArrayList<>();

    @Before
    public void captureStaticState() {
        // capture names of static entries that we will add during tests so they can be removed afterwards
        // (the static maps are package‑private, we cannot read them directly, so we remember the keys we add)
    }

    @After
    public void cleanupStaticState() {
        // remove any permanent entries added by the tests to avoid cross‑test contamination
        permanentMethodFilters.forEach(WriteOptionsBuilder::removePermanentMethodFilter);
        permanentFieldFilters.forEach(name -> WriteOptionsBuilder.BASE_FIELD_FILTERS.remove(name));
        permanentAccessorFactories.forEach(name -> WriteOptionsBuilder.BASE_ACCESSOR_FACTORIES.remove(name));
        permanentWriters.forEach(clsName -> WriteOptionsBuilder.BASE_WRITERS.remove(clsName));
        permanentNonRefs.forEach(WriteOptionsBuilder::removePermanentNonRef);
        permanentNotCustom.forEach(WriteOptionsBuilder::removePermanentNotCustomWrittenClass);
        permanentAliases.forEach(alias -> WriteOptionsBuilder.BASE_ALIAS_MAPPINGS.keySet().removeIf(k -> k.equals(alias)));
    }

    // -------------------------------------------------------------------------
    // Tests for static registration APIs
    // -------------------------------------------------------------------------

    @Test
    public void testAddAndRemovePermanentAlias() {
        String testClassName = SimpleBean.class.getName();
        WriteOptionsBuilder.addPermanentAlias(SimpleBean.class, "SB");
        permanentAliases.add(testClassName);

        // Verify that a new builder sees the alias
        WriteOptions options = new WriteOptionsBuilder().build();
        assertEquals("SB", options.getTypeNameAlias(testClassName));

        // Remove using pattern and ensure it disappears
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.cedarsoftware.io.WriteOptionsBuilderTest$SimpleBean");
        WriteOptions optionsAfterRemoval = new WriteOptionsBuilder().build();
        assertEquals(testClassName, optionsAfterRemoval.getTypeNameAlias(testClassName));
    }

    @Test
    public void testAddPermanentFieldAndMethodFilters() {
        // field filter that removes field named "excludeMe"
        FieldFilter ff = field -> "excludeMe".equals(field.getName());
        WriteOptionsBuilder.addPermanentFieldFilter("testFieldFilter", ff);
        permanentFieldFilters.add("testFieldFilter");

        // method filter that removes method named "getValue"
        MethodFilter mf = (clazz, methodName) -> "getValue".equals(methodName);
        WriteOptionsBuilder.addPermanentMethodFilter("testMethodFilter", mf);
        permanentMethodFilters.add("testMethodFilter");

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // Verify that the field filter works (excludeMe should not appear)
        Map<String, Field> fields = options.getDeepDeclaredFields(SimpleBean.class);
        assertFalse("excludeMe should be filtered out", fields.containsKey("excludeMe"));

        // Verify that the method filter works – accessor for 'value' should be a field accessor, not a method accessor
        List<Accessor> accessors = options.getAccessorsForClass(SimpleBean.class);
        boolean foundMethodAccessor = accessors.stream().anyMatch(Accessor::isMethod);
        assertFalse("Method accessor for getValue should be filtered out", foundMethodAccessor);
    }

    @Test
    public void testAddPermanentNamedMethodFilterAndRemoval() {
        // Add a named method filter for SimpleBean.getEpochSecond()
        WriteOptionsBuilder.addPermanentNamedMethodFilter("epochFilter", SimpleBean.class, "getEpochSecond");
        permanentMethodFilters.add("epochFilter");

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // The non‑standard getter should be filtered out, so accessor for 'epochSecond' should be a field accessor
        List<Accessor> accessors = options.getAccessorsForClass(SimpleBean.class);
        Optional<Accessor> epochAccessor = accessors.stream()
                .filter(a -> "getEpochSecond".equals(a.getFieldOrMethodName()))
                .findFirst();
        assertTrue("Accessor for getEpochSecond should exist", epochAccessor.isPresent());
        assertFalse("Accessor for getEpochSecond should be filtered out (field accessor)", epochAccessor.get().isMethod());

        // Remove the filter and ensure it is no longer applied
        WriteOptionsBuilder.removePermanentMethodFilter("epochFilter");
        permanentMethodFilters.remove("epochFilter");

        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        WriteOptions options2 = builder2.build();
        List<Accessor> accessors2 = options2.getAccessorsForClass(SimpleBean.class);
        Optional<Accessor> epochAccessor2 = accessors2.stream()
                .filter(a -> "getEpochSecond".equals(a.getFieldOrMethodName()))
                .findFirst();
        assertTrue("After removal, accessor for getEpochSecond should be present", epochAccessor2.isPresent());
        assertTrue("Now it should be a method accessor", epochAccessor2.get().isMethod());
    }

    @Test
    public void testAddPermanentAccessorFactory() {
        WriteOptionsBuilder.addPermanentAccessorFactory("customFactory", new CustomAccessorFactory());
        permanentAccessorFactories.add("customFactory");

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // The custom factory should be present in the map (order is not important for the test)
        assertTrue(((DefaultWriteOptions) options).accessorFactories.containsKey("customFactory"));
    }

    // -------------------------------------------------------------------------
    // Tests for instance builder configuration
    // -------------------------------------------------------------------------

    @Test
    public void testAliasManagement() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(SimpleBean.class, "BeanAlias")
                .aliasTypeName("java.util.List", "Lst")
                .aliasTypeNames(Collections.singletonMap("java.util.Set", "St"));
        builder.removeAliasTypeNamesMatching("java.util.*"); // should remove List and Set aliases

        WriteOptions options = builder.build();

        // SimpleBean alias should remain
        assertEquals("BeanAlias", options.getTypeNameAlias(SimpleBean.class.getName()));
        // List and Set aliases should be gone (fallback to class name)
        assertEquals("java.util.List", options.getTypeNameAlias("java.util.List"));
        assertEquals("java.util.Set", options.getTypeNameAlias("java.util.Set"));
    }

    @Test
    public void testShowTypeInfoFlags() {
        WriteOptions always = new WriteOptionsBuilder().showTypeInfoAlways().build();
        assertTrue(always.isAlwaysShowingType());
        assertFalse(always.isNeverShowingType());
        assertFalse(always.isMinimalShowingType());

        WriteOptions never = new WriteOptionsBuilder().showTypeInfoNever().build();
        assertTrue(never.isNeverShowingType());
        assertFalse(never.isAlwaysShowingType());
        assertFalse(never.isMinimalShowingType());

        WriteOptions minimal = new WriteOptionsBuilder().showTypeInfoMinimal().build();
        assertTrue(minimal.isMinimalShowingType());
        assertFalse(minimal.isAlwaysShowingType());
        assertFalse(minimal.isNeverShowingType());
    }

    @Test
    public void testLruSizeConfiguration() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().lruSize(200);
        WriteOptions options = builder.build();
        assertEquals(200, options.getLruSize());
    }

    @Test
    public void testCustomOptionAddAndRemove() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 123);
        WriteOptions opts = builder.build();
        assertEquals("value1", opts.getCustomOption("key1"));
        assertEquals(123, opts.getCustomOption("key2"));

        // Removing key1 by passing null
        builder.addCustomOption("key1", null);
        WriteOptions opts2 = builder.build();
        assertNull(opts2.getCustomOption("key1"));
        assertEquals(123, opts2.getCustomOption("key2"));
    }

    @Test
    public void testCustomWriterRegistrationAndRetrieval() {
        JsonWriter.JsonClassWriter myWriter = new CustomWriter();
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomWrittenClass(Date.class, myWriter);
        WriteOptions options = builder.build();
        assertSame(myWriter, options.getCustomWriter(Date.class));
    }

    @Test
    public void testNonReferenceableClassRegistration() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonReferenceableClass(SimpleBean.class);
        WriteOptions options = builder.build();
        assertTrue(options.isNonReferenceableClass(SimpleBean.class));
    }

    @Test
    public void testIncludedAndExcludedFields() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(SimpleBean.class, "includeMe")
                .addExcludedField(SimpleBean.class, "excludeMe");
        WriteOptions options = builder.build();

        Set<String> included = options.getIncludedFields(SimpleBean.class);
        Set<String> excluded = options.getExcludedFields(SimpleBean.class);

        assertTrue(included.contains("includeMe"));
        assertFalse(included.contains("excludeMe"));
        assertTrue(excluded.contains("excludeMe"));
        assertFalse(excluded.contains("includeMe"));

        // Verify that getDeepDeclaredFields respects both lists
        Map<String, Field> fields = options.getDeepDeclaredFields(SimpleBean.class);
        assertTrue("includeMe should be present", fields.containsKey("includeMe"));
        assertFalse("excludeMe should be filtered out", fields.containsKey("excludeMe"));
    }

    @Test
    public void testAddNonStandardGetter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonStandardGetter(SimpleBean.class, "epochSecond", "getEpochSecond");
        WriteOptions options = builder.build();

        List<Accessor> accessors = options.getAccessorsForClass(SimpleBean.class);
        Optional<Accessor> accessorOpt = accessors.stream()
                .filter(a -> "epochSecond".equals(a.getActualFieldName()))
                .findFirst();

        assertTrue("Accessor for epochSecond should exist", accessorOpt.isPresent());
        Accessor accessor = accessorOpt.get();
        assertTrue("Should be a method accessor", accessor.isMethod());
        assertEquals("getEpochSecond", accessor.getFieldOrMethodName());
    }

    @Test
    public void testDateFormatWriters() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .isoDateFormat()
                .longDateFormat(); // longDateFormat should overwrite isoDateFormat
        WriteOptions options = builder.build();

        // The writer for Date should be the long version
        assertTrue(options.getCustomWriter(Date.class) instanceof Writers.DateAsLongWriter);
        assertTrue(options.isLongDateFormat());
    }

    @Test
    public void testEnumWriterOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(true);
        WriteOptions options = builder.build();
        assertTrue(options.isEnumPublicFieldsOnly());

        builder = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(false);
        options = builder.build();
        assertFalse(options.isEnumPublicFieldsOnly());
    }

    @Test
    public void testEnumSetOldWayOption() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .writeEnumSetOldWay(false);
        WriteOptions options = builder.build();
        assertFalse(options.isEnumSetWrittenOldWay());

        builder = new WriteOptionsBuilder()
                .writeEnumSetOldWay(true);
        options = builder.build();
        assertTrue(options.isEnumSetWrittenOldWay());
    }

    @Test
    public void testFlagOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .closeStream(false);
        WriteOptions options = builder.build();

        assertTrue(options.isPrettyPrint());
        assertTrue(options.isWriteLongsAsStrings());
        assertTrue(options.isSkipNullFields());
        assertTrue(options.isForceMapOutputAsTwoArrays());
        assertTrue(options.isAllowNanAndInfinity());
        assertFalse(options.isCloseStream());
    }

    @Test
    public void testAddAndRemoveFieldFilterInstanceMethods() {
        // Create a filter that removes any field named "includeMe"
        FieldFilter filter = field -> "includeMe".equals(field.getName());

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("removeIncludeMe", filter);
        WriteOptions options = builder.build();

        Map<String, Field> fields = options.getDeepDeclaredFields(SimpleBean.class);
        assertFalse("includeMe should be filtered out", fields.containsKey("includeMe"));
        assertTrue("excludeMe should still be present", fields.containsKey("excludeMe"));

        // Now remove the filter and verify that includeMe reappears
        builder.removeFieldFilter("removeIncludeMe");
        WriteOptions options2 = builder.build();
        Map<String, Field> fields2 = options2.getDeepDeclaredFields(SimpleBean.class);
        assertTrue("includeMe should be present after filter removal", fields2.containsKey("includeMe"));
    }

    @Test
    public void testAddAndRemoveMethodFilterInstanceMethods() {
        // Method filter that removes any getter named "getValue"
        MethodFilter filter = (clazz, methodName) -> "getValue".equals(methodName);

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("removeGetValue", filter);
        WriteOptions options = builder.build();

        // Accessor for 'value' should be a field accessor because the getter is filtered
        List<Accessor> accessors = options.getAccessorsForClass(SimpleBean.class);
        boolean hasMethodAccessor = accessors.stream()
                .anyMatch(a -> a.isMethod() && "getValue".equals(a.getFieldOrMethodName()));
        assertFalse("Method accessor for getValue should be filtered out", hasMethodAccessor);

        // Remove the filter and ensure method accessor appears
        builder.removeMethodFilter("removeGetValue");
        WriteOptions options2 = builder.build();
        List<Accessor> accessors2 = options2.getAccessorsForClass(SimpleBean.class);
        boolean hasMethodAccessor2 = accessors2.stream()
                .anyMatch(a -> a.isMethod() && "getValue".equals(a.getFieldOrMethodName()));
        assertTrue("Method accessor for getValue should be present after filter removal", hasMethodAccessor2);
    }

    @Test
    public void testAddNamedMethodFilterInstanceMethod() {
        // NamedMethodFilter that blocks SimpleBean.getValue()
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNamedMethodFilter("blockGetValue", SimpleBean.class, "getValue");
        WriteOptions options = builder.build();

        List<Accessor> accessors = options.getAccessorsForClass(SimpleBean.class);
        boolean hasGetValueMethod = accessors.stream()
                .anyMatch(a -> a.isMethod() && "getValue".equals(a.getFieldOrMethodName()));
        assertFalse("getValue method should be filtered out by NamedMethodFilter", hasGetValueMethod);
    }

    @Test
    public void testAddAndRemoveAccessorFactoryInstanceMethods() {
        // Add custom factory and then remove it
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAccessorFactory("testFactory", new CustomAccessorFactory());
        WriteOptions options = builder.build();
        assertTrue(((DefaultWriteOptions) options).accessorFactories.containsKey("testFactory"));

        builder.removeAccessorFactory("testFactory");
        WriteOptions options2 = builder.build();
        assertFalse(((DefaultWriteOptions) options2).accessorFactories.containsKey("testFactory"));
    }

    @Test
    public void testBuildCreatesUnmodifiableViews() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("immutable", "yes");
        WriteOptions opts = builder.build();

        // The returned maps should be unmodifiable – attempting to modify should throw
        try {
            ((Map<String, Object>) ((DefaultWriteOptions) opts).customOptions).put("newKey", "no");
            fail("customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            ((Map<String, String>) ((DefaultWriteOptions) opts).aliasTypeNames).put("test", "t");
            fail("aliasTypeNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testDefaultWriteOptionsSingletonIsImmutable() {
        WriteOptions def1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions def2 = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame("Default write options should be a singleton", def1, def2);

        // Verify that default options are not affected by builder changes
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .addCustomOption("new", "value");
        WriteOptions custom = builder.build();

        assertFalse(def1.isPrettyPrint());
        assertNull(def1.getCustomOption("new"));
    }
}
