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
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilderTest {

    /** Simple POJO used in several tests */
    public static class Sample {
        public int a = 1;
        public String secret = "hide";
        static int staticField = 42;

        public int getA() { return a; }
        public String getSecret() { return secret; }
    }

    /** Simple enum for enum‑related tests */
    public enum Color { RED, GREEN, BLUE }

    /** Dummy AccessorFactory that always returns null (no accessor) */
    public static class NullAccessorFactory implements AccessorFactory {
        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            return null;
        }
    }

    /** Simple FieldFilter that excludes a field by name */
    public static class NameFieldFilter implements FieldFilter {
        private final String fieldNameToExclude;
        public NameFieldFilter(String name) { this.fieldNameToExclude = name; }
        @Override
        public boolean filter(Field field) {
            return field.getName().equals(fieldNameToExclude);
        }
    }

    /** Simple MethodFilter that excludes a method by name */
    public static class NameMethodFilter implements MethodFilter {
        private final String methodNameToExclude;
        public NameMethodFilter(String name) { this.methodNameToExclude = name; }
        @Override
        public boolean filter(Class<?> clazz, String methodName) {
            return methodName.equals(methodNameToExclude);
        }
    }

    /** Cleanup static state that could affect other tests */
    @After
    public void cleanUp() {
        // Remove any permanent alias that matches the Sample class name
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*Sample*");
        // Remove any permanent field or method filters that we added using unique names
        try {
            java.lang.reflect.Field ff = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
            ff.setAccessible(true);
            Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) ff.get(null);
            fieldFilters.keySet().removeIf(k -> k.startsWith("test"));
        } catch (Exception ignored) {}
        try {
            java.lang.reflect.Field mf = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
            mf.setAccessible(true);
            Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mf.get(null);
            methodFilters.keySet().removeIf(k -> k.startsWith("test"));
        } catch (Exception ignored) {}
        try {
            java.lang.reflect.Field af = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
            af.setAccessible(true);
            Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) af.get(null);
            factories.keySet().removeIf(k -> k.startsWith("test"));
        } catch (Exception ignored) {}
    }

    @Test
    public void testPermanentAliasAndBuilderAliasMethods() {
        // Add a permanent alias for Sample
        WriteOptionsBuilder.addPermanentAlias(Sample.class, "SampleAlias");

        // New builder should contain the permanent alias
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        assertEquals("SampleAlias", opts.getTypeNameAlias(Sample.class.getName()));
        // The alias map should also contain the entry
        assertThat(opts.aliases(), hasEntry(Sample.class.getName(), "SampleAlias"));

        // Builder specific alias should override permanent one
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder()
                .aliasTypeName(Sample.class, "LocalAlias");
        WriteOptions opts2 = builder2.build();
        assertEquals("LocalAlias", opts2.getTypeNameAlias(Sample.class.getName()));

        // Removing via pattern should delete the alias from the builder instance only
        WriteOptionsBuilder builder3 = new WriteOptionsBuilder()
                .aliasTypeName(Sample.class, "ToBeRemoved")
                .removeAliasTypeNamesMatching("*Sample*");
        WriteOptions opts3 = builder3.build();
        assertEquals(Sample.class.getName(), opts3.getTypeNameAlias(Sample.class.getName()));
    }

    @Test
    public void testShowTypeInfoFlags() {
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
    public void testSimpleBooleanOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .writeEnumAsJsonObject(true)
                .writeEnumSetOldWay(false)
                .closeStream(false);
        WriteOptions opts = builder.build();

        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isWriteLongsAsStrings());
        assertTrue(opts.isSkipNullFields());
        assertTrue(opts.isForceMapOutputAsTwoArrays());
        assertTrue(opts.isAllowNanAndInfinity());
        assertTrue(opts.isEnumPublicFieldsOnly()); // set by writeEnumAsJsonObject
        assertFalse(opts.isEnumSetWrittenOldWay());
        assertFalse(opts.isCloseStream());
    }

    @Test
    public void testLruSizeChangesCacheInstances() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .lruSize(123);
        WriteOptions opts = builder.build();
        assertEquals(123, opts.getLruSize());
    }

    @Test
    public void testCustomOptionAddAndRemove() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("myKey", "myValue")
                .addCustomOption("nullKey", null); // should be a no‑op because key not present yet
        WriteOptions opts = builder.build();

        assertEquals("myValue", opts.getCustomOption("myKey"));
        assertNull(opts.getCustomOption("nullKey"));

        // Remove existing key by passing null value
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder(opts)
                .addCustomOption("myKey", null);
        WriteOptions opts2 = builder2.build();
        assertNull(opts2.getCustomOption("myKey"));
    }

    @Test
    public void testFieldFilterExcludesSpecifiedField() {
        // Register a custom field filter that excludes the field named "secret"
        WriteOptionsBuilder.addPermanentFieldFilter("testSecretFilter", new NameFieldFilter("secret"));

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("testSecretFilter", new NameFieldFilter("secret"));
        WriteOptions opts = builder.build();

        Map<String, Field> fields = opts.getDeepDeclaredFields(Sample.class);
        assertFalse("Field 'secret' should be filtered out", fields.containsKey("secret"));
        assertTrue("Field 'a' must still be present", fields.containsKey("a"));
    }

    @Test
    public void testMethodFilterPreventsMethodAccessor() {
        // Filter out the getter method "getA"
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("testGetAFilter", new NameMethodFilter("getA"));
        WriteOptions opts = builder.build();

        // Retrieve accessors for Sample – the accessor for field 'a' should be a field accessor, not a method accessor
        List<Accessor> accessors = opts.getAccessorsForClass(Sample.class);
        Optional<Accessor> accessorForA = accessors.stream()
                .filter(a -> a.getActualFieldName().equals("a"))
                .findFirst();

        assertTrue("Accessor for field 'a' must exist", accessorForA.isPresent());
        assertFalse("Method should be filtered, so accessor must NOT be a method accessor", accessorForA.get().isMethod());
    }

    @Test
    public void testNamedMethodFilterWorks() {
        // NamedMethodFilter to exclude Sample.getSecret()
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNamedMethodFilter("testNamedFilter", Sample.class, "getSecret");
        WriteOptions opts = builder.build();

        // Ensure that the method is filtered (i.e., accessor for 'secret' uses field accessor)
        List<Accessor> accessors = opts.getAccessorsForClass(Sample.class);
        Optional<Accessor> accessorForSecret = accessors.stream()
                .filter(a -> a.getActualFieldName().equals("secret"))
                .findFirst();

        assertTrue(accessorForSecret.isPresent());
        assertFalse("Method getSecret should be filtered", accessorForSecret.get().isMethod());
    }

    @Test
    public void testAccessorFactoryIsRegistered() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAccessorFactory("testNullFactory", new NullAccessorFactory());
        WriteOptions opts = builder.build();

        // Verify via reflection that the factory is present in the built options
        try {
            java.lang.reflect.Field f = WriteOptionsBuilder.DefaultWriteOptions.class.getDeclaredField("accessorFactories");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) f.get(opts);
            assertTrue(map.containsKey("testNullFactory"));
            assertTrue(map.get("testNullFactory") instanceof NullAccessorFactory);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testIncludedAndExcludedFieldsManagement() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(Sample.class, "a")
                .addExcludedField(Sample.class, "secret");
        WriteOptions opts = builder.build();

        Set<String> included = opts.getIncludedFields(Sample.class);
        Set<String> excluded = opts.getExcludedFields(Sample.class);

        assertThat(included, contains("a"));
        assertThat(excluded, contains("secret"));
    }

    @Test
    public void testIsoAndLongDateFormatsAddCustomWriters() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .isoDateFormat()
                .longDateFormat(); // last call should win

        WriteOptions opts = builder.build();

        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(Date.class);
        assertNotNull(writer);
        // Writer class name should end with DateAsLongWriter (the long format overrides iso)
        assertTrue(writer.getClass().getSimpleName().endsWith("DateAsLongWriter"));
    }

    @Test
    public void testNonStandardGetterRegistration() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonStandardGetter(Sample.class, "a", "getA");
        WriteOptions opts = builder.build();

        // Verify via reflection that the nonStandardGetters map contains the entry
        try {
            java.lang.reflect.Field f = WriteOptionsBuilder.DefaultWriteOptions.class.getDeclaredField("nonStandardGetters");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) f.get(opts);
            assertTrue(map.containsKey(Sample.class));
            assertEquals("getA", map.get(Sample.class).get("a"));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testNonReferenceableClassDetection() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonReferenceableClass(Sample.class);
        WriteOptions opts = builder.build();

        assertTrue(opts.isNonReferenceableClass(Sample.class));
        // Primitive wrapper should also be non‑referenceable by default
        assertTrue(opts.isNonReferenceableClass(Integer.class));
    }

    @Test
    public void testCustomWrittenClassRegistration() {
        // Simple custom writer implementation for testing
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {};

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomWrittenClass(Sample.class, dummyWriter);
        WriteOptions opts = builder.build();

        assertTrue(opts.isCustomWrittenClass(Sample.class));
        assertSame(dummyWriter, opts.getCustomWriter(Sample.class));
    }

    @Test
    public void testNotCustomWrittenClassRegistration() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNotCustomWrittenClass(Sample.class);
        WriteOptions opts = builder.build();

        assertTrue(opts.isNotCustomWrittenClass(Sample.class));
    }

    @Test
    public void testCopyConstructorCopiesAllSettings() {
        WriteOptionsBuilder original = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .addCustomOption("key", "value")
                .addIncludedField(Sample.class, "a")
                .addExcludedField(Sample.class, "secret")
                .addNonReferenceableClass(Sample.class);

        WriteOptionsBuilder copy = new WriteOptionsBuilder(original.build());

        WriteOptions opts = copy.build();

        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isWriteLongsAsStrings());
        assertEquals("value", opts.getCustomOption("key"));
        assertTrue(opts.getIncludedFields(Sample.class).contains("a"));
        assertTrue(opts.getExcludedFields(Sample.class).contains("secret"));
        assertTrue(opts.isNonReferenceableClass(Sample.class));
    }

    @Test
    public void testDefaultWriteOptionsAreImmutableAfterBuild() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true);
        WriteOptions opts = builder.build();

        // Attempting to change after build should have no effect (no public mutators)
        // Verify that calling builder again does not affect the already built instance
        builder.prettyPrint(false);
        assertTrue("Built options should remain unchanged after builder mutation", opts.isPrettyPrint());
    }

    @Test
    public void testGetDeepDeclaredFieldsRespectsTransientAndIncluded() throws NoSuchFieldException {
        class TransientSample {
            public int visible = 10;
            transient int hidden = 20;
        }

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(TransientSample.class, "hidden"); // explicitly include transient field
        WriteOptions opts = builder.build();

        Map<String, Field> fields = opts.getDeepDeclaredFields(TransientSample.class);
        assertTrue(fields.containsKey("visible"));
        assertTrue(fields.containsKey("hidden")); // because we explicitly included it
    }

    @Test
    public void testGetDeepDeclaredFieldsRespectsStaticFieldFilter() {
        // The static field filter is permanently added in the static initializer.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        Map<String, Field> fields = opts.getDeepDeclaredFields(Sample.class);
        // staticField should be filtered out by StaticFieldFilter
        assertFalse(fields.containsKey("staticField"));
    }

    @Test
    public void testEnumWriterDefaultsAndSwitch() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(true); // switch to enum object writer
        WriteOptions opts = builder.build();

        // The enum writer is now the nullWriter (object writer) – we can only test the flag
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).enumPublicFieldsOnly);
    }

    @Test
    public void testRemovePermanentAliasPatternWorks() {
        // Add two permanent aliases
        WriteOptionsBuilder.addPermanentAlias(Sample.class, "AliasOne");
        WriteOptionsBuilder.addPermanentAlias(Color.class, "AliasTwo");

        // Remove aliases that match "*Sample*"
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*Sample*");

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        // Sample alias should be gone, Color alias should remain
        assertEquals(Sample.class.getName(), opts.getTypeNameAlias(Sample.class.getName()));
        assertEquals("AliasTwo", opts.getTypeNameAlias(Color.class.getName()));
    }
}
