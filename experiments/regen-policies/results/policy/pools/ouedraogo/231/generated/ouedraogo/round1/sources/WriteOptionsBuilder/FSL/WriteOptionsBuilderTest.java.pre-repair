package com.cedarsoftware.io;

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
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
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
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.Writer;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilderTest {

    /* -------------------------------------------------------------
     * Helper classes used by the tests
     * ------------------------------------------------------------- */

    // Simple class for alias / writer tests
    public static class DummyClass {
        public int value;
    }

    // Class with several fields to test inclusion / exclusion / filters
    public static class SampleClass {
        public int keep;
        public int drop;
        public static int staticField;
        private int privateField;
        public SampleClass() { }
        public int getSecret() { return 42; }
        public int getKeep() { return keep; }
    }

    // Simple enum used by Enum related tests
    public enum SimpleEnum { ONE, TWO }

    // Custom writer for testing addPermanentWriter / addCustomWrittenClass
    public static class DummyWriter implements JsonWriter.JsonClassWriter {
        @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {}
        @Override public boolean hasPrimitiveForm(WriterContext context) { return false; }
        @Override public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {}
        @Override public String getTypeName(Object o) { return null; }
    }

    // FieldFilter that excludes any field named "drop"
    public static class DropFieldFilter implements FieldFilter {
        @Override public boolean filter(Field field) { return "drop".equals(field.getName()); }
    }

    // MethodFilter that excludes any method named "getSecret"
    public static class SecretMethodFilter implements MethodFilter {
        @Override public boolean filter(Class<?> clazz, String methodName) { return "getSecret".equals(methodName); }
    }

    // AccessorFactory that always returns a field accessor (used to test factory ordering)
    public static class DummyAccessorFactory implements AccessorFactory {
        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            // intentionally return null to let default factories handle it
            return null;
        }
    }

    /* -------------------------------------------------------------
     * Static configuration tests
     * ------------------------------------------------------------- */

    @Test
    public void testPermanentAliasAddedAndRemoved() {
        // add a permanent alias
        WriteOptionsBuilder.addPermanentAlias(DummyClass.class, "DC");
        WriteOptions optionsWithAlias = new WriteOptionsBuilder().build();
        assertEquals("DC", optionsWithAlias.getTypeNameAlias(DummyClass.class.getName()));

        // remove it using a wildcard that matches the fully‑qualified class name
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*DummyClass");
        WriteOptions optionsAfterRemoval = new WriteOptionsBuilder().build();
        // after removal the alias should be gone and fallback to the class name
        assertEquals(DummyClass.class.getName(), optionsAfterRemoval.getTypeNameAlias(DummyClass.class.getName()));
    }

    @Test
    public void testPermanentExcludedField() {
        WriteOptionsBuilder.addPermanentExcludedField(SampleClass.class, "drop");
        WriteOptions options = new WriteOptionsBuilder().build();
        Map<String, Field> fields = options.getDeepDeclaredFields(SampleClass.class);
        assertTrue("Field 'keep' must be present", fields.containsKey("keep"));
        assertFalse("Field 'drop' must be excluded", fields.containsKey("drop"));
    }

    @Test
    public void testPermanentNonReferenceableClass() {
        WriteOptionsBuilder.addPermanentNonRef(SampleClass.class);
        WriteOptions options = new WriteOptionsBuilder().build();
        assertTrue(options.isNonReferenceableClass(SampleClass.class));
    }

    @Test
    public void testPermanentNotCustomWrittenClass() {
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(SampleClass.class);
        WriteOptions options = new WriteOptionsBuilder().build();
        assertTrue(options.isNotCustomWrittenClass(SampleClass.class));
    }

    @Test
    public void testPermanentWriterAndCustomWrittenClassLookup() {
        DummyWriter writer = new DummyWriter();
        WriteOptionsBuilder.addPermanentWriter(DummyClass.class, writer);
        WriteOptions options = new WriteOptionsBuilder().build();
        assertTrue(options.isCustomWrittenClass(DummyClass.class));
        assertSame(writer, options.getCustomWriter(DummyClass.class));
    }

    @Test
    public void testPermanentNonStandardGetter() {
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClass.class, "myField", "myGetter");
        WriteOptions options = new WriteOptionsBuilder().build();

        // Use reflection to reach the private map inside DefaultWriteOptions
        try {
            java.lang.reflect.Field mapField = DefaultWriteOptions.class.getDeclaredField("nonStandardGetters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) mapField.get(options);
            assertNotNull(map);
            Map<String, String> inner = map.get(SampleClass.class);
            assertNotNull(inner);
            assertEquals("myGetter", inner.get("myField"));
        } catch (Exception e) {
            fail("Reflection failure: " + e);
        }
    }

    @Test
    public void testPermanentFieldFilter() {
        WriteOptionsBuilder.addPermanentFieldFilter("dropFilter", new DropFieldFilter());
        WriteOptions options = new WriteOptionsBuilder().build();
        Map<String, Field> fields = options.getDeepDeclaredFields(SampleClass.class);
        assertTrue(fields.containsKey("keep"));
        assertFalse(fields.containsKey("drop"));
    }

    @Test
    public void testPermanentMethodFilterAndRemoval() {
        WriteOptionsBuilder.addPermanentMethodFilter("secretFilter", new SecretMethodFilter());
        WriteOptions options = new WriteOptionsBuilder().build();

        // The method "getSecret" should be filtered out, leaving only the field accessor for "keep"
        List<Accessor> accessors = options.getAccessorsForClass(SampleClass.class);
        boolean containsSecretMethod = accessors.stream()
                .anyMatch(a -> "getSecret".equals(a.getFieldOrMethodName()));
        assertFalse("Method 'getSecret' should be filtered out", containsSecretMethod);

        // Remove the filter and ensure the method accessor appears again
        WriteOptionsBuilder.removePermanentMethodFilter("secretFilter");
        WriteOptions optionsAfterRemoval = new WriteOptionsBuilder().build();
        List<Accessor> accessorsAfter = optionsAfterRemoval.getAccessorsForClass(SampleClass.class);
        boolean containsAfter = accessorsAfter.stream()
                .anyMatch(a -> "getSecret".equals(a.getFieldOrMethodName()));
        assertTrue("Method 'getSecret' should be present after filter removal", containsAfter);
    }

    @Test
    public void testPermanentNamedMethodFilter() {
        WriteOptionsBuilder.addPermanentNamedMethodFilter("namedSecret", SampleClass.class, "getSecret");
        WriteOptions options = new WriteOptionsBuilder().build();

        List<Accessor> accessors = options.getAccessorsForClass(SampleClass.class);
        boolean contains = accessors.stream()
                .anyMatch(a -> "getSecret".equals(a.getFieldOrMethodName()));
        assertFalse("NamedMethodFilter should have filtered 'getSecret'", contains);
    }

    @Test
    public void testPermanentAccessorFactoryAddAndRemove() {
        WriteOptionsBuilder.addPermanentAccessorFactory("dummyFactory", new DummyAccessorFactory());
        WriteOptions options = new WriteOptionsBuilder().build();
        // The dummy factory does nothing, but its presence should not break accessor creation
        List<Accessor> accessors = options.getAccessorsForClass(SampleClass.class);
        assertNotNull(accessors);
        assertFalse(accessors.isEmpty());

        // Remove it and verify the builder still works
        WriteOptionsBuilder.removePermanentAccessorFactory("dummyFactory");
        WriteOptions optionsAfter = new WriteOptionsBuilder().build();
        List<Accessor> after = optionsAfter.getAccessorsForClass(SampleClass.class);
        assertNotNull(after);
        assertFalse(after.isEmpty());
    }

    /* -------------------------------------------------------------
     * Instance builder configuration tests
     * ------------------------------------------------------------- */

    @Test
    public void testBuilderShortMetaKeysAndPrettyPrint() {
        WriteOptions options = new WriteOptionsBuilder()
                .shortMetaKeys(true)
                .prettyPrint(true)
                .build();

        assertTrue(options.isShortMetaKeys());
        assertTrue(options.isPrettyPrint());
    }

    @Test
    public void testBuilderAliasMethods() {
        Map<String, String> map = new HashMap<>();
        map.put(DummyClass.class.getName(), "DC2");
        WriteOptions options = new WriteOptionsBuilder()
                .aliasTypeNames(map)
                .aliasTypeName(DummyClass.class, "DC3")
                .aliasTypeName("java.lang.String", "Str")
                .removeAliasTypeNamesMatching("*String*") // remove the String alias
                .build();

        assertEquals("DC2", options.getTypeNameAlias(DummyClass.class.getName()));
        assertEquals("DC3", options.getTypeNameAlias(DummyClass.class.getName()));
        // String alias should have been removed, fallback to class name
        assertEquals("java.lang.String", options.getTypeNameAlias("java.lang.String"));
    }

    @Test
    public void testShowTypeInfoVariants() {
        WriteOptions always = new WriteOptionsBuilder().showTypeInfoAlways().build();
        WriteOptions never = new WriteOptionsBuilder().showTypeInfoNever().build();
        WriteOptions minimal = new WriteOptionsBuilder().showTypeInfoMinimal().build();

        assertTrue(always.isAlwaysShowingType());
        assertFalse(always.isNeverShowingType());

        assertTrue(never.isNeverShowingType());
        assertFalse(never.isAlwaysShowingType());

        assertTrue(minimal.isMinimalShowingType());
        assertFalse(minimal.isAlwaysShowingType());
        assertFalse(minimal.isNeverShowingType());
    }

    @Test
    public void testBuilderVariousBooleanOptions() {
        WriteOptions options = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .writeEnumSetOldWay(false)
                .closeStream(false)
                .build();

        assertTrue(options.isWriteLongsAsStrings());
        assertTrue(options.isSkipNullFields());
        assertTrue(options.isForceMapOutputAsTwoArrays());
        assertTrue(options.isAllowNanAndInfinity());
        assertFalse(options.isEnumSetWrittenOldWay());
        assertFalse(options.isCloseStream());
    }

    @Test
    public void testEnumWriterConfiguration() {
        WriteOptions asString = new WriteOptionsBuilder().writeEnumsAsString().build();
        assertTrue(asString.getCustomWriter(SimpleEnum.class) instanceof Writers.EnumsAsStringWriter);

        WriteOptions asObject = new WriteOptionsBuilder().writeEnumAsJsonObject(true).build();
        // enumWriter becomes NullClass, which is a private class – we check that the writer is the nullWriter
        assertNull(asObject.getCustomWriter(SimpleEnum.class));
        assertTrue(asObject.isEnumPublicFieldsOnly());
    }

    @Test
    public void testDateFormatWriters() {
        WriteOptions iso = new WriteOptionsBuilder().isoDateFormat().build();
        assertFalse(iso.isLongDateFormat());

        WriteOptions asLong = new WriteOptionsBuilder().longDateFormat().build();
        assertTrue(asLong.isLongDateFormat());
    }

    @Test
    public void testLruSizeAdjustment() {
        WriteOptions options = new WriteOptionsBuilder().lruSize(5).build();
        assertEquals(5, options.getLruSize());
    }

    @Test
    public void testCustomOptionAddAndRemove() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("nullKey", null); // should be ignored because key is null
        WriteOptions options = builder.build();
        assertEquals("value1", options.getCustomOption("key1"));
        assertNull(options.getCustomOption("nonexistent"));

        // Remove by passing null value
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder()
                .addCustomOption("key2", "value2")
                .addCustomOption("key2", null);
        WriteOptions options2 = builder2.build();
        assertNull(options2.getCustomOption("key2"));
    }

    @Test
    public void testFieldFilterAddAndRemoveViaBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("myDrop", new DropFieldFilter());
        WriteOptions options = builder.build();
        assertTrue(options.getDeepDeclaredFields(SampleClass.class).containsKey("keep"));
        assertFalse(options.getDeepDeclaredFields(SampleClass.class).containsKey("drop"));

        // Remove the filter
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder()
                .addFieldFilter("myDrop", new DropFieldFilter())
                .removeFieldFilter("myDrop");
        WriteOptions options2 = builder2.build();
        // Now 'drop' should be present because filter was removed
        assertTrue(options2.getDeepDeclaredFields(SampleClass.class).containsKey("drop"));
    }

    @Test
    public void testMethodFilterAddAndRemoveViaBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("secret", new SecretMethodFilter());
        WriteOptions options = builder.build();
        List<Accessor> accessors = options.getAccessorsForClass(SampleClass.class);
        boolean containsSecret = accessors.stream()
                .anyMatch(a -> "getSecret".equals(a.getFieldOrMethodName()));
        assertFalse(containsSecret);

        // Remove filter and ensure method appears
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder()
                .addMethodFilter("secret", new SecretMethodFilter())
                .removeMethodFilter("secret");
        WriteOptions options2 = builder2.build();
        List<Accessor> accessors2 = options2.getAccessorsForClass(SampleClass.class);
        boolean containsAfter = accessors2.stream()
                .anyMatch(a -> "getSecret".equals(a.getFieldOrMethodName()));
        assertTrue(containsAfter);
    }

    @Test
    public void testAddNamedMethodFilterViaBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNamedMethodFilter("namedSecret", SampleClass.class, "getSecret");
        WriteOptions options = builder.build();
        List<Accessor> accessors = options.getAccessorsForClass(SampleClass.class);
        boolean contains = accessors.stream()
                .anyMatch(a -> "getSecret".equals(a.getFieldOrMethodName()));
        assertFalse("NamedMethodFilter should filter out getSecret", contains);
    }

    @Test
    public void testAccessorFactoryAddAndRemoveViaBuilder() {
        AccessorFactory dummyFactory = new DummyAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAccessorFactory("dummy", dummyFactory);
        WriteOptions options = builder.build();
        // Verify that accessor creation still works (factory does nothing but should be present)
        List<Accessor> acc = options.getAccessorsForClass(SampleClass.class);
        assertNotNull(acc);
        assertFalse(acc.isEmpty());

        // Remove and verify still works
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder()
                .addAccessorFactory("dummy", dummyFactory)
                .removeAccessorFactory("dummy");
        WriteOptions options2 = builder2.build();
        List<Accessor> acc2 = options2.getAccessorsForClass(SampleClass.class);
        assertNotNull(acc2);
        assertFalse(acc2.isEmpty());
    }

    @Test
    public void testCustomWrittenClassesManagement() {
        DummyWriter writer1 = new DummyWriter();
        DummyWriter writer2 = new DummyWriter();

        Map<Class<?>, JsonWriter.JsonClassWriter> map1 = new HashMap<>();
        map1.put(DummyClass.class, writer1);
        Map<Class<?>, JsonWriter.JsonClassWriter> map2 = new HashMap<>();
        map2.put(SampleClass.class, writer2);

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomWrittenClass(DummyClass.class, writer1)
                .addCustomWrittenClasses(map2) // adds writer2 for SampleClass
                .setCustomWrittenClasses(map1); // overrides previous, only writer1 remains
        WriteOptions options = builder.build();

        assertTrue(options.isCustomWrittenClass(DummyClass.class));
        assertFalse(options.isCustomWrittenClass(SampleClass.class));
        assertSame(writer1, options.getCustomWriter(DummyClass.class));
    }

    @Test
    public void testNotCustomWrittenClassesManagement() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNotCustomWrittenClass(DummyClass.class)
                .setNotCustomWrittenClasses(Arrays.asList(SampleClass.class, SimpleEnum.class));
        WriteOptions options = builder.build();

        assertFalse(options.isNotCustomWrittenClass(DummyClass.class));
        assertTrue(options.isNotCustomWrittenClass(SampleClass.class));
        assertTrue(options.isNotCustomWrittenClass(SimpleEnum.class));
    }

    @Test
    public void testIncludeAndExcludeFieldManagement() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(SampleClass.class, "keep")
                .addExcludedField(SampleClass.class, "staticField");
        WriteOptions options = builder.build();

        Map<String, Field> fields = options.getDeepDeclaredFields(SampleClass.class);
        assertTrue(fields.containsKey("keep"));
        assertFalse(fields.containsKey("drop")); // not included, inclusion list limits to "keep"
        assertFalse(fields.containsKey("staticField")); // explicitly excluded
    }

    @Test
    public void testAddNonReferenceableClassViaBuilder() {
        WriteOptions options = new WriteOptionsBuilder()
                .addNonReferenceableClass(SampleClass.class)
                .build();
        assertTrue(options.isNonReferenceableClass(SampleClass.class));
    }

    @Test
    public void testAddNonStandardGetterViaBuilder() {
        WriteOptions options = new WriteOptionsBuilder()
                .addNonStandardGetter(SampleClass.class, "myField", "myGetter")
                .build();

        try {
            java.lang.reflect.Field mapField = DefaultWriteOptions.class.getDeclaredField("nonStandardGetters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) mapField.get(options);
            Map<String, String> inner = map.get(SampleClass.class);
            assertNotNull(inner);
            assertEquals("myGetter", inner.get("myField"));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testBuilderClassLoaderSetting() {
        ClassLoader customLoader = Thread.currentThread().getContextClassLoader();
        WriteOptions options = new WriteOptionsBuilder()
                .classLoader(customLoader)
                .build();
        assertSame(customLoader, options.getClassLoader());
    }

    @Test
    public void testDefaultWriteOptionsAreImmutable() {
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();

        // aliases map should be unmodifiable
        try {
            defaultOpts.aliases().put("test", "t");
            fail("Expected UnsupportedOperationException for aliases map");
        } catch (UnsupportedOperationException ignored) {}

        // custom options map should be unmodifiable
        try {
            ((Map<String, Object>) defaultOpts.getCustomOption("any")).put("x", "y");
            fail("Expected UnsupportedOperationException for custom options map");
        } catch (Exception ignored) {}

        // attempt to modify included fields via reflection (should be unmodifiable view)
        try {
            java.lang.reflect.Field incField = DefaultWriteOptions.class.getDeclaredField("includedFieldNames");
            incField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incField.get(defaultOpts);
            incMap.put(SampleClass.class, new HashSet<>(Arrays.asList("keep")));
            fail("Expected UnsupportedOperationException when modifying unmodifiable view");
        } catch (UnsupportedOperationException ignored) {
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testCopyConstructorCopiesAllSettings() {
        WriteOptionsBuilder originalBuilder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .shortMetaKeys(true)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .writeEnumSetOldWay(false)
                .closeStream(false)
                .addCustomOption("opt", "val")
                .addIncludedField(SampleClass.class, "keep")
                .addExcludedField(SampleClass.class, "drop")
                .addNonReferenceableClass(SampleClass.class)
                .addNonStandardGetter(SampleClass.class, "field", "getter")
                .addFieldFilter("myDrop", new DropFieldFilter())
                .addMethodFilter("secret", new SecretMethodFilter())
                .addAccessorFactory("dummy", new DummyAccessorFactory());

        WriteOptions copied = new WriteOptionsBuilder(originalBuilder.build()).build();

        assertTrue(copied.isPrettyPrint());
        assertTrue(copied.isShortMetaKeys());
        assertTrue(copied.isWriteLongsAsStrings());
        assertTrue(copied.isSkipNullFields());
        assertTrue(copied.isForceMapOutputAsTwoArrays());
        assertTrue(copied.isAllowNanAndInfinity());
        assertFalse(copied.isEnumSetWrittenOldWay());
        assertFalse(copied.isCloseStream());
        assertEquals("val", copied.getCustomOption("opt"));
        assertTrue(copied.getIncludedFields(SampleClass.class).contains("keep"));
        assertTrue(copied.getExcludedFields(SampleClass.class).contains("drop"));
        assertTrue(copied.isNonReferenceableClass(SampleClass.class));
        // Verify non‑standard getter copied via reflection
        try {
            java.lang.reflect.Field mapField = DefaultWriteOptions.class.getDeclaredField("nonStandardGetters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) mapField.get(copied);
            assertEquals("getter", map.get(SampleClass.class).get("field"));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }
}
