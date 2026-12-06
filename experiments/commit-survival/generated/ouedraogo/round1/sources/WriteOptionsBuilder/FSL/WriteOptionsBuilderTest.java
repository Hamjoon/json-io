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

import java.io.Writer;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilderTest {

    /* -------------------------------------------------------------
       Helper classes used only for testing
       ------------------------------------------------------------- */
    public static class DummyClass { public int x; private String y; }

    public static class DummyWriter implements JsonWriter.JsonClassWriter {
        // No implementation needed – only identity matters for the test
    }

    public static class SimpleFieldFilter implements FieldFilter {
        private final String fieldToFilter;
        SimpleFieldFilter(String fieldToFilter) { this.fieldToFilter = fieldToFilter; }
        @Override public boolean filter(Field field) { return field.getName().equals(fieldToFilter); }
    }

    public static class SimpleMethodFilter implements MethodFilter {
        private final String methodToFilter;
        SimpleMethodFilter(String methodToFilter) { this.methodToFilter = methodToFilter; }
        @Override public boolean filter(Class<?> clazz, String methodName) { return methodName.equals(methodToFilter); }
    }

    /* -------------------------------------------------------------
       Tests for alias handling (both permanent and builder‑level)
       ------------------------------------------------------------- */
    @Test
    public void testPermanentAliasIsInheritedByNewBuilder() {
        // Use a unique class to avoid colliding with other tests
        class Unique {}
        WriteOptionsBuilder.addPermanentAlias(Unique.class, "UQ");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        assertEquals("UQ", opts.getTypeNameAlias(Unique.class.getName()));
    }

    @Test
    public void testBuilderAliasOverridesPermanentAlias() {
        class OverrideMe {}
        WriteOptionsBuilder.addPermanentAlias(OverrideMe.class, "PERM");
        WriteOptions opts = new WriteOptionsBuilder()
                .aliasTypeName(OverrideMe.class, "BUILDER")
                .build();

        // Builder alias should win because it overwrites the map entry
        assertEquals("BUILDER", opts.getTypeNameAlias(OverrideMe.class.getName()));
    }

    @Test
    public void testAliasTypeNameWithStringAndRemovalPattern() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName("java.lang.String", "Str")
                .aliasTypeName("java.lang.Integer", "Int");

        // Verify both aliases are present
        WriteOptions opts = builder.build();
        assertEquals("Str", opts.getTypeNameAlias("java.lang.String"));
        assertEquals("Int", opts.getTypeNameAlias("java.lang.Integer"));

        // Remove all aliases that end with "String"
        builder.removeAliasTypeNamesMatching("*String");
        WriteOptions afterRemoval = builder.build();
        assertEquals("java.lang.String", afterRemoval.getTypeNameAlias("java.lang.String"));
        assertEquals("Int", afterRemoval.getTypeNameAlias("java.lang.Integer"));
    }

    @Test(expected = RuntimeException.class) // Convention.throwIfKeyExists throws RuntimeException
    public void testDuplicateAliasThrowsException() {
        new WriteOptionsBuilder()
                .aliasTypeName(String.class, "Str")
                .aliasTypeName(String.class, "Another"); // second call should fail
    }

    /* -------------------------------------------------------------
       Tests for type‑info display options
       ------------------------------------------------------------- */
    @Test
    public void testShowTypeInfoSettings() {
        WriteOptions optsAlways = new WriteOptionsBuilder()
                .showTypeInfoAlways()
                .build();
        assertTrue(optsAlways.isAlwaysShowingType());
        assertFalse(optsAlways.isNeverShowingType());
        assertFalse(optsAlways.isMinimalShowingType());

        WriteOptions optsNever = new WriteOptionsBuilder()
                .showTypeInfoNever()
                .build();
        assertTrue(optsNever.isNeverShowingType());

        WriteOptions optsMinimal = new WriteOptionsBuilder()
                .showTypeInfoMinimal()
                .build();
        assertTrue(optsMinimal.isMinimalShowingType());
    }

    /* -------------------------------------------------------------
       Tests for simple boolean/primitive options
       ------------------------------------------------------------- */
    @Test
    public void testBooleanOptionsAreHonored() {
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .shortMetaKeys(true)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .writeEnumAsJsonObject(true)
                .closeStream(false)
                .build();

        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isShortMetaKeys());
        assertTrue(opts.isWriteLongsAsStrings());
        assertTrue(opts.isSkipNullFields());
        assertTrue(opts.isForceMapOutputAsTwoArrays());
        assertTrue(opts.isAllowNanAndInfinity());
        assertTrue(opts.isEnumPublicFieldsOnly());
        assertFalse(opts.isCloseStream());
    }

    @Test
    public void testLruSizeChangesCacheSize() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().lruSize(42);
        WriteOptions opts = builder.build();
        assertEquals(42, opts.getLruSize());

        // The internal caches are private – we just verify that the size getter reflects the change.
    }

    /* -------------------------------------------------------------
       Tests for custom writers and date format helpers
       ------------------------------------------------------------- */
    @Test
    public void testAddCustomWrittenClassAndRetrieval() {
        WriteOptions opts = new WriteOptionsBuilder()
                .addCustomWrittenClass(DummyClass.class, new DummyWriter())
                .build();

        assertTrue(opts.isCustomWrittenClass(DummyClass.class));
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(DummyClass.class);
        assertNotNull(writer);
        assertEquals(DummyWriter.class, writer.getClass());
    }

    @Test
    public void testLongDateFormatAddsDateAsLongWriter() {
        WriteOptions opts = new WriteOptionsBuilder()
                .longDateFormat()
                .build();

        // The presence of a custom writer for java.util.Date indicates the long format is active
        assertTrue(opts.isCustomWrittenClass(Date.class));
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(Date.class);
        assertNotNull(writer);
        // The concrete class is Writers$DateAsLongWriter – we verify by simple instanceof check via reflection
        assertTrue(writer.getClass().getSimpleName().contains("DateAsLongWriter"));
    }

    @Test
    public void testDateTimeFormatSetsCustomWriter() {
        String fmt = "yyyy/MM/dd";
        WriteOptions opts = new WriteOptionsBuilder()
                .dateTimeFormat(fmt)
                .build();

        assertTrue(opts.isCustomWrittenClass(Date.class));
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(Date.class);
        assertNotNull(writer);
        // Writers$DateWriter is used; verify class name contains "DateWriter"
        assertTrue(writer.getClass().getSimpleName().contains("DateWriter"));
    }

    /* -------------------------------------------------------------
       Tests for non‑standard getter handling
       ------------------------------------------------------------- */
    @Test
    public void testAddNonStandardGetterIsStored() {
        WriteOptions opts = new WriteOptionsBuilder()
                .addNonStandardGetter(DummyClass.class, "customField", "getCustom")
                .build();

        // The builder copies the map into the immutable options – we can query via reflection
        Map<Class<?>, Map<String, String>> nonStd = (Map<Class<?>, Map<String, String>>)
                getPrivateField(opts, "nonStandardGetters");
        assertNotNull(nonStd);
        assertTrue(nonStd.containsKey(DummyClass.class));
        assertEquals("getCustom", nonStd.get(DummyClass.class).get("customField"));
    }

    /* -------------------------------------------------------------
       Tests for inclusion / exclusion of fields
       ------------------------------------------------------------- */
    @Test
    public void testIncludedAndExcludedFieldsAffectDeepDeclaredFields() throws Exception {
        class Parent { public int a; private String b; }
        class Child extends Parent { public double c; private String d; }

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(Child.class, "c")               // include only 'c' from Child
                .addExcludedField(Parent.class, "b");             // exclude 'b' from Parent

        WriteOptions opts = builder.build();

        Map<String, Field> fields = opts.getDeepDeclaredFields(Child.class);
        assertTrue(fields.containsKey("c"));
        assertTrue(fields.containsKey("a")); // 'a' is not excluded and not explicitly included, so it stays
        assertFalse(fields.containsKey("b")); // excluded
        assertFalse(fields.containsKey("d")); // not included explicitly, so omitted
    }

    /* -------------------------------------------------------------
       Tests for custom options (add / remove)
       ------------------------------------------------------------- */
    @Test
    public void testAddCustomOptionAndRemoval() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("myOption", 123)
                .addCustomOption("another", "value");

        WriteOptions opts = builder.build();
        assertEquals(123, opts.getCustomOption("myOption"));
        assertEquals("value", opts.getCustomOption("another"));

        // Remove "myOption" by passing null as value
        builder.addCustomOption("myOption", null);
        WriteOptions afterRemoval = builder.build();
        assertNull(afterRemoval.getCustomOption("myOption"));
        assertEquals("value", afterRemoval.getCustomOption("another"));
    }

    /* -------------------------------------------------------------
       Tests for field / method / accessor factories registration
       ------------------------------------------------------------- */
    @Test
    public void testAddAndRemoveFieldFilter() {
        FieldFilter filter = new SimpleFieldFilter("x");
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("myFilter", filter);
        WriteOptions opts = builder.build();
        // The filter map is private – we verify its effect by checking that a field named "x" is filtered out
        class TestClass { public int x; public int y; }
        Map<String, Field> fields = opts.getDeepDeclaredFields(TestClass.class);
        assertFalse(fields.containsKey("x"));
        assertTrue(fields.containsKey("y"));

        // Remove the filter and ensure "x" reappears
        builder.removeFieldFilter("myFilter");
        WriteOptions afterRemoval = builder.build();
        Map<String, Field> fieldsAfter = afterRemoval.getDeepDeclaredFields(TestClass.class);
        assertTrue(fieldsAfter.containsKey("x"));
        assertTrue(fieldsAfter.containsKey("y"));
    }

    @Test
    public void testAddAndRemoveMethodFilter() {
        MethodFilter filter = new SimpleMethodFilter("getX");
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("methodFilt", filter);
        WriteOptions opts = builder.build();

        // The effect is exercised indirectly via accessor creation; we simply ensure the filter is registered
        // by checking that the internal map contains the entry (reflection).
        Map<String, MethodFilter> map = (Map<String, MethodFilter>) getPrivateField(opts, "methodFilters");
        assertTrue(map.containsKey("methodFilt"));

        // Remove and verify removal
        builder.removeMethodFilter("methodFilt");
        WriteOptions afterRemoval = builder.build();
        Map<String, MethodFilter> mapAfter = (Map<String, MethodFilter>) getPrivateField(afterRemoval, "methodFilters");
        assertFalse(mapAfter.containsKey("methodFilt"));
    }

    @Test
    public void testAddNamedMethodFilter() {
        class Sample { public String getSecret() { return "s"; } }
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNamedMethodFilter("namedFilt", Sample.class, "getSecret");
        WriteOptions opts = builder.build();

        Map<String, MethodFilter> map = (Map<String, MethodFilter>) getPrivateField(opts, "methodFilters");
        assertTrue(map.get("namedFilt") instanceof NamedMethodFilter);
    }

    @Test
    public void testAddAndRemoveAccessorFactory() {
        AccessorFactory factory = new GetMethodAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAccessorFactory("getFactory", factory);
        WriteOptions opts = builder.build();

        Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) getPrivateField(opts, "accessorFactories");
        assertTrue(map.containsKey("getFactory"));

        builder.removeAccessorFactory("getFactory");
        WriteOptions afterRemoval = builder.build();
        Map<String, AccessorFactory> mapAfter = (Map<String, AccessorFactory>) getPrivateField(afterRemoval, "accessorFactories");
        assertFalse(mapAfter.containsKey("getFactory"));
    }

    /* -------------------------------------------------------------
       Tests for immutability after build()
       ------------------------------------------------------------- */
    @Test
    public void testBuiltOptionsAreImmutable() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true);
        WriteOptions built = builder.build();

        // Change builder after building
        builder.prettyPrint(false);
        assertTrue(built.isPrettyPrint()); // should remain true

        // Attempt to modify collections via the built instance – should throw UnsupportedOperationException
        try {
            built.aliases().put("foo", "bar");
            fail("aliases() map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            built.getIncludedFields(DummyClass.class).add("x");
            fail("included fields set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* -------------------------------------------------------------
       Tests for default options singleton
       ------------------------------------------------------------- */
    @Test
    public void testDefaultWriteOptionsSingleton() {
        WriteOptions def1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions def2 = WriteOptionsBuilder.getDefaultWriteOptions();

        assertSame(def1, def2);
        // Verify a couple of default values
        assertFalse(def1.isPrettyPrint());
        assertEquals(WriteOptions.ShowType.MINIMAL, getPrivateField(def1, "showTypeInfo"));
    }

    /* -------------------------------------------------------------
       Helper – reflection accessor for private fields in DefaultWriteOptions
       ------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
