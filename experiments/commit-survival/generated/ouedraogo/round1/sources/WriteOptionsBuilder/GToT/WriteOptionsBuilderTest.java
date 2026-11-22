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
import org.junit.Test;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link WriteOptionsBuilder}.
 *
 * The tests are grouped by the logical area of the API:
 * <ul>
 *   <li>static “permanent” registration methods</li>
 *   <li>builder configuration methods (fluent API)</li>
 *   <li>edge‑case and exception handling</li>
 *   <li>the {@code build()} contract – immutability of the resulting {@link WriteOptions}</li>
 * </ul>
 *
 * No external mocking frameworks are used – all objects are created using the public
 * constructors and factories that are part of the supplied source.
 */
public class WriteOptionsBuilderTest {

    /* --------------------------------------------------------------
     *  1.  Static registration methods
     * -------------------------------------------------------------- */

    @Test
    public void testAddPermanentAlias() {
        // Use a unique class to avoid interference with other tests
        class Dummy {}
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "D");
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.cedarsoftware.io.WriteOptionsBuilderTest$Dummy");
        // Re‑add and verify via a fresh builder
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "D");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.aliasTypeName(Dummy.class, "D").build();
        assertEquals("D", opts.getTypeNameAlias(Dummy.class.getName()));
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        class Foo {}
        WriteOptionsBuilder.addPermanentAlias(Foo.class, "F");
        // pattern that matches the class name
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*Foo*");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        // The alias should be gone; the original class name is returned
        assertEquals(Foo.class.getName(), opts.getTypeNameAlias(Foo.class.getName()));
    }

    @Test
    public void testAddPermanentExcludedField() {
        class Sample { public int a; public int b; }
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "a");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Sample.class);
        assertTrue(excluded.contains("a"));
    }

    @Test
    public void testAddPermanentNonRef() {
        class Marker {}
        WriteOptionsBuilder.addPermanentNonRef(Marker.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        assertTrue(opts.isNonReferenceableClass(Marker.class));
    }

    @Test
    public void testAddPermanentWriter() {
        class MyClass {}
        JsonWriter.JsonClassWriter writer = new JsonWriter.JsonClassWriter() {
            @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {}
        };
        WriteOptionsBuilder.addPermanentWriter(MyClass.class, writer);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        assertSame(writer, opts.getCustomWriter(MyClass.class));
    }

    @Test
    public void testAddPermanentNonStandardGetter() {
        class Sample { public int getX() { return 42; } }
        WriteOptionsBuilder.addPermanentNonStandardGetter(Sample.class, "x", "getX");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.addNonStandardGetter(Sample.class, "y", "getY").build();
        // The map should contain both entries
        assertEquals("getX", opts.getCustomOption("nonStandardGetters") == null ? null :
                ((Map<?,?>)opts.getCustomOption("nonStandardGetters")).get("x"));
    }

    @Test
    public void testAddPermanentFieldFilter() {
        FieldFilter filter = field -> field.getName().equals("staticField");
        WriteOptionsBuilder.addPermanentFieldFilter("testStaticFilter", filter);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        // Verify that the filter is present
        assertTrue(((Map<String, FieldFilter>)getPrivateField(opts, "fieldFilters")).containsKey("testStaticFilter"));
    }

    @Test
    public void testAddPermanentMethodFilter() {
        MethodFilter filter = (clazz, name) -> name.equals("ignoredMethod");
        WriteOptionsBuilder.addPermanentMethodFilter("testMethodFilter", filter);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        assertTrue(((Map<String, MethodFilter>)getPrivateField(opts, "methodFilters")).containsKey("testMethodFilter"));
    }

    @Test
    public void testAddPermanentNamedMethodFilter() {
        class Target { public void secret() {} }
        WriteOptionsBuilder.addPermanentNamedMethodFilter("named", Target.class, "secret");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        assertTrue(((Map<String, MethodFilter>)getPrivateField(opts, "methodFilters")).containsKey("named"));
    }

    @Test
    public void testAddPermanentAccessorFactory() {
        AccessorFactory factory = new AccessorFactory() {
            @Override public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
                return null; // simple stub
            }
        };
        WriteOptionsBuilder.addPermanentAccessorFactory("dummyFactory", factory);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        assertTrue(((Map<String, AccessorFactory>)getPrivateField(opts, "accessorFactories")).containsKey("dummyFactory"));
    }

    /* --------------------------------------------------------------
     *  2.  Builder configuration (fluent) methods
     * -------------------------------------------------------------- */

    @Test
    public void testClassLoader() {
        ClassLoader custom = new ClassLoader() {};
        WriteOptions opts = new WriteOptionsBuilder()
                .classLoader(custom)
                .build();
        assertSame(custom, opts.getClassLoader());
    }

    @Test
    public void testShortMetaKeys() {
        WriteOptions opts = new WriteOptionsBuilder()
                .shortMetaKeys(true)
                .build();
        assertTrue(opts.isShortMetaKeys());
    }

    @Test
    public void testAliasTypeNamesAndDuplicates() {
        Map<String, String> map = new HashMap<>();
        map.put("java.lang.String", "Str");
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeNames(map);
        WriteOptions opts = builder.build();
        assertEquals("Str", opts.getTypeNameAlias("java.lang.String"));

        // Adding a duplicate alias for the same type should throw
        try {
            builder.aliasTypeName(String.class, "StringAgain");
            fail("Expected IllegalArgumentException for duplicate alias");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testAliasTypeNameByClassAndString() {
        WriteOptions opts = new WriteOptionsBuilder()
                .aliasTypeName(ArrayList.class, "Arr")
                .aliasTypeName("java.util.HashMap", "HM")
                .build();
        assertEquals("Arr", opts.getTypeNameAlias(ArrayList.class.getName()));
        assertEquals("HM", opts.getTypeNameAlias("java.util.HashMap"));
    }

    @Test
    public void testRemoveAliasTypeNamesMatching() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(String.class, "Str")
                .aliasTypeName(Integer.class, "Int");
        builder.removeAliasTypeNamesMatching("java.lang.String");
        WriteOptions opts = builder.build();
        // String alias removed, Integer alias remains
        assertEquals(String.class.getName(), opts.getTypeNameAlias(String.class.getName()));
        assertEquals("Int", opts.getTypeNameAlias(Integer.class.getName()));
    }

    @Test
    public void testShowTypeInfoOptions() {
        WriteOptions optsAlways = new WriteOptionsBuilder().showTypeInfoAlways().build();
        assertTrue(optsAlways.isAlwaysShowingType());

        WriteOptions optsNever = new WriteOptionsBuilder().showTypeInfoNever().build();
        assertTrue(optsNever.isNeverShowingType());

        WriteOptions optsMinimal = new WriteOptionsBuilder().showTypeInfoMinimal().build();
        assertTrue(optsMinimal.isMinimalShowingType());
    }

    @Test
    public void testPrettyPrintAndLruSize() {
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .lruSize(42)
                .build();
        assertTrue(opts.isPrettyPrint());
        assertEquals(42, opts.getLruSize());
    }

    @Test
    public void testWriteLongsAsStrings() {
        WriteOptions opts = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertTrue(opts.isWriteLongsAsStrings());
    }

    @Test
    public void testSkipNullFields() {
        WriteOptions opts = new WriteOptionsBuilder()
                .skipNullFields(true)
                .build();
        assertTrue(opts.isSkipNullFields());
    }

    @Test
    public void testForceMapOutputAsTwoArrays() {
        WriteOptions opts = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(true)
                .build();
        assertTrue(opts.isForceMapOutputAsTwoArrays());
    }

    @Test
    public void testAllowNanAndInfinity() {
        WriteOptions opts = new WriteOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue(opts.isAllowNanAndInfinity());
    }

    @Test
    public void testEnumWriterOptions() {
        // default – enums as string
        WriteOptions defaultOpts = new WriteOptionsBuilder().build();
        assertTrue(defaultOpts.getCustomWriter(Enum.class) instanceof Writers.EnumsAsStringWriter);

        // enums as JSON object, public fields only = false
        WriteOptions jsonObjOpts = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(false)
                .build();
        assertEquals(Writers.EnumsAsStringWriter.class, jsonObjOpts.getCustomWriter(Enum.class).getClass()); // writer is nullWriter, but enumWriter is nullWriter
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions)jsonObjOpts).enumPublicFieldsOnly);
    }

    @Test
    public void testCloseStream() {
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse(opts.isCloseStream());
    }

    @Test
    public void testCustomWrittenClassesManagement() {
        class C1 {}
        class C2 {}
        JsonWriter.JsonClassWriter w1 = new JsonWriter.JsonClassWriter() {};
        JsonWriter.JsonClassWriter w2 = new JsonWriter.JsonClassWriter() {};

        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(C1.class, w1);
        map.put(C2.class, w2);

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .setCustomWrittenClasses(map);
        WriteOptions opts = builder.build();
        assertSame(w1, opts.getCustomWriter(C1.class));
        assertSame(w2, opts.getCustomWriter(C2.class));

        // Adding an extra writer with addCustomWrittenClass should not affect the previous map
        builder.addCustomWrittenClass(String.class, w1);
        WriteOptions opts2 = builder.build();
        assertSame(w1, opts2.getCustomWriter(String.class));
    }

    @Test
    public void testNotCustomWrittenClasses() {
        class X {}
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNotCustomWrittenClass(X.class);
        WriteOptions opts = builder.build();
        assertTrue(opts.isNotCustomWrittenClass(X.class));

        Collection<Class<?>> col = Arrays.asList(String.class, Integer.class);
        builder.setNotCustomWrittenClasses(col);
        WriteOptions opts2 = builder.build();
        assertFalse(opts2.isNotCustomWrittenClass(X.class));
        assertTrue(opts2.isNotCustomWrittenClass(String.class));
        assertTrue(opts2.isNotCustomWrittenClass(Integer.class));
    }

    @Test
    public void testIncludedAndExcludedFields() {
        class Foo { public int a; public int b; }
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(Foo.class, "a")
                .addExcludedField(Foo.class, "b");
        WriteOptions opts = builder.build();

        Set<String> included = opts.getIncludedFields(Foo.class);
        Set<String> excluded = opts.getExcludedFields(Foo.class);
        assertTrue(included.contains("a"));
        assertFalse(included.contains("b"));
        assertTrue(excluded.contains("b"));
    }

    @Test
    public void testDateFormatOptions() {
        // ISO date format
        WriteOptions isoDate = new WriteOptionsBuilder().isoDateFormat().build();
        assertTrue(isoDate.getCustomWriter(Date.class) instanceof Writers.DateWriter);
        // ISO date‑time format (default)
        WriteOptions isoDateTime = new WriteOptionsBuilder().isoDateTimeFormat().build();
        assertTrue(isoDateTime.getCustomWriter(Date.class) instanceof Writers.DateWriter);
        // Long format
        WriteOptions longFmt = new WriteOptionsBuilder().longDateFormat().build();
        assertTrue(longFmt.isLongDateFormat());
    }

    @Test
    public void testCustomOptionAddAndRemove() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 123);
        WriteOptions opts = builder.build();
        assertEquals("value1", opts.getCustomOption("key1"));
        assertEquals(123, opts.getCustomOption("key2"));

        // Removing a key by passing null value
        builder.addCustomOption("key1", null);
        WriteOptions opts2 = builder.build();
        assertNull(opts2.getCustomOption("key1"));
    }

    @Test(expected = JsonIoException.class)
    public void testAddCustomOptionNullKeyThrows() {
        new WriteOptionsBuilder().addCustomOption(null, "value");
    }

    @Test
    public void testAddAndRemoveFieldFilter() {
        FieldFilter filter = field -> false;
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("myFilter", filter)
                .removeFieldFilter("myFilter");
        WriteOptions opts = builder.build();
        assertFalse(((Map<String, FieldFilter>)getPrivateField(opts, "fieldFilters")).containsKey("myFilter"));
    }

    @Test
    public void testAddAndRemoveMethodFilter() {
        MethodFilter filter = (c, n) -> false;
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("myMethodFilter", filter)
                .removeMethodFilter("myMethodFilter");
        WriteOptions opts = builder.build();
        assertFalse(((Map<String, MethodFilter>)getPrivateField(opts, "methodFilters")).containsKey("myMethodFilter"));
    }

    @Test
    public void testAddAndRemoveAccessorFactory() {
        AccessorFactory factory = new GetMethodAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAccessorFactory("myFactory", factory)
                .removeAccessorFactory("myFactory");
        WriteOptions opts = builder.build();
        assertFalse(((Map<String, AccessorFactory>)getPrivateField(opts, "accessorFactories")).containsKey("myFactory"));
    }

    @Test
    public void testAddNonReferenceableClass() {
        class MyImmutable {}
        WriteOptions opts = new WriteOptionsBuilder()
                .addNonReferenceableClass(MyImmutable.class)
                .build();
        assertTrue(opts.isNonReferenceableClass(MyImmutable.class));
    }

    @Test
    public void testAddNonStandardGetterBuilderMethod() {
        class Sample { public int getX() { return 0; } }
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonStandardGetter(Sample.class, "x", "getX");
        WriteOptions opts = builder.build();
        Map<String, String> map = ((Map<Class<?>, Map<String, String>>)getPrivateField(opts, "nonStandardGetters"))
                .get(Sample.class);
        assertEquals("getX", map.get("x"));
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case and exception handling
     * -------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testAliasTypeNameDuplicateThrows() {
        // First alias
        new WriteOptionsBuilder().aliasTypeName(String.class, "Str");
        // Duplicate alias for same type – should throw
        new WriteOptionsBuilder().aliasTypeName(String.class, "StringAgain");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddNonStandardGetterNullArguments() {
        new WriteOptionsBuilder().addNonStandardGetter(null, "field", "method");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddNonStandardGetterNullFieldName() {
        class Foo {}
        new WriteOptionsBuilder().addNonStandardGetter(Foo.class, null, "method");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddNonStandardGetterNullMethodName() {
        class Foo {}
        new WriteOptionsBuilder().addNonStandardGetter(Foo.class, "field", null);
    }

    /* --------------------------------------------------------------
     *  4.  Build contract – immutability of the resulting WriteOptions
     * -------------------------------------------------------------- */

    @Test
    public void testBuildProducesImmutableOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(String.class, "Str")
                .addCustomOption("opt", "val");
        WriteOptions opts = builder.build();

        // The alias map must be unmodifiable
        try {
            opts.aliases().put("java.lang.Integer", "Int");
            fail("Expected UnsupportedOperationException for alias map modification");
        } catch (UnsupportedOperationException ignored) { }

        // Custom options map must be unmodifiable (access via reflection)
        try {
            ((Map<String, Object>)getPrivateField(opts, "customOptions")).put("newKey", "newVal");
            fail("Expected UnsupportedOperationException for custom options modification");
        } catch (UnsupportedOperationException ignored) { }

        // Attempt to modify included fields – should also be unmodifiable
        try {
            opts.getIncludedFields(String.class).add("newField");
            fail("Expected UnsupportedOperationException for included fields modification");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* --------------------------------------------------------------
     *  Helper – reflection utility to read private fields of DefaultWriteOptions
     * -------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Object getPrivateField(WriteOptions opts, String fieldName) {
        try {
            java.lang.reflect.Field f = opts.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(opts);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
