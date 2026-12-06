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
import com.cedarsoftware.util.Convention;
import org.junit.Test;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link WriteOptionsBuilder}.
 *
 * The tests are grouped into three logical sections:
 *
 * 1. **Public API smoke tests** – each public method is invoked at least once
 *    to verify basic functionality and fluent‑interface behavior.
 *
 * 2. **Edge‑case & exception tests** – verifies that illegal arguments,
 *    duplicate aliases, null keys, etc. are handled as documented.
 *
 * 3. **Integration / state‑preservation tests** – checks that permanent
 *    registrations affect newly created builders, that {@code build()}
 *    returns an immutable {@link WriteOptions}, and that cache‑related
 *    settings behave as expected.
 */
public class WriteOptionsBuilderTest {

    /* ---------------------------------------------------------------------- */
    /* 1.  BASIC FUNCTIONALITY TESTS (one per public method)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultWriteOptionsIsImmutable() {
        WriteOptions def = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull(def);
        // The default instance must be immutable – any mutating attempt should throw.
        try {
            //noinspection unchecked
            ((Map<String, String>) def.aliases()).put("foo", "bar");
            fail("Expected UnsupportedOperationException when mutating default aliases");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testBuilderConstructorAndCopyConstructor() {
        WriteOptionsBuilder b1 = new WriteOptionsBuilder();
        b1.prettyPrint(true).writeLongsAsStrings(true);
        WriteOptions opt1 = b1.build();

        WriteOptionsBuilder b2 = new WriteOptionsBuilder(opt1);
        WriteOptions opt2 = b2.build();

        assertTrue(opt2.isPrettyPrint());
        assertTrue(opt2.isWriteLongsAsStrings());
    }

    @Test
    public void testAddPermanentAliasAndBuilderInheritsIt() {
        WriteOptionsBuilder.addPermanentAlias(String.class, "Str");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName(String.class, "Str2"); // add a second alias for same class
        WriteOptions opts = builder.build();

        // Both aliases should be present (the permanent one and the builder‑specific one)
        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()));
        assertEquals("Str2", opts.aliases().get(String.class.getName()));
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        // Add a known permanent alias first
        WriteOptionsBuilder.addPermanentAlias(java.util.ArrayList.class, "Arr");
        // Remove it using a wildcard pattern
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("java.util.*List");
        WriteOptions opts = new WriteOptionsBuilder().build();
        // The alias should be gone – fallback to class name
        assertEquals(java.util.ArrayList.class.getName(), opts.getTypeNameAlias(java.util.ArrayList.class.getName()));
    }

    @Test
    public void testAddPermanentExcludedField() throws NoSuchFieldException {
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "hidden");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Sample.class);
        assertTrue(excluded.contains("hidden"));
    }

    @Test
    public void testAddPermanentNonRef() {
        WriteOptionsBuilder.addPermanentNonRef(Sample.class);
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(opts.isNonReferenceableClass(Sample.class));
    }

    @Test
    public void testAddPermanentNotCustomWrittenClass() {
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Sample.class);
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(opts.isNotCustomWrittenClass(Sample.class));
    }

    @Test
    public void testAddPermanentWriterAndCustomWriterLookup() {
        JsonWriter.JsonClassWriter writer = new DummyWriter();
        WriteOptionsBuilder.addPermanentWriter(Sample.class, writer);
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertSame(writer, opts.getCustomWriter(Sample.class));
    }

    @Test
    public void testAddPermanentNonStandardGetter() {
        WriteOptionsBuilder.addPermanentNonStandardGetter(Sample.class, "value", "getValue");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addNonStandardGetter(Sample.class, "extra", "getExtra");
        WriteOptions opts = builder.build();

        // Both permanent and builder‑specific entries must be present
        Map<String, String> map = ((WriteOptionsBuilder.DefaultWriteOptions) opts).nonStandardGetters.get(Sample.class);
        assertEquals("getValue", map.get("value"));
        assertEquals("getExtra", map.get("extra"));
    }

    @Test
    public void testAddAndRemovePermanentMethodFilter() {
        MethodFilter filter = new DefaultMethodFilter();
        WriteOptionsBuilder.addPermanentMethodFilter("def", filter);
        WriteOptionsBuilder.removePermanentMethodFilter("def");
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).methodFilters.containsKey("def"));
    }

    @Test
    public void testAddPermanentNamedMethodFilter() {
        WriteOptionsBuilder.addPermanentNamedMethodFilter("named", Sample.class, "toString");
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).methodFilters.containsKey("named"));
    }

    @Test
    public void testAddPermanentAccessorFactoryAndRemoval() {
        AccessorFactory factory = new GetMethodAccessorFactory();
        WriteOptionsBuilder.addPermanentAccessorFactory("get", factory);
        WriteOptionsBuilder.removePermanentAccessorFactory("get");
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).accessorFactories.containsKey("get"));
    }

    @Test
    public void testFluentSetters() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .classLoader(Thread.currentThread().getContextClassLoader())
                .shortMetaKeys(true)
                .prettyPrint(true)
                .lruSize(42)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .writeEnumsAsString()
                .writeEnumAsJsonObject(true)
                .writeEnumSetOldWay(false)
                .closeStream(false)
                .showTypeInfoAlways()
                .showTypeInfoNever() // overridden by next call
                .showTypeInfoMinimal();

        WriteOptions opts = b.build();

        assertTrue(opts.isShortMetaKeys());
        assertTrue(opts.isPrettyPrint());
        assertEquals(42, opts.getLruSize());
        assertTrue(opts.isWriteLongsAsStrings());
        assertTrue(opts.isSkipNullFields());
        assertTrue(opts.isForceMapOutputAsTwoArrays());
        assertTrue(opts.isAllowNanAndInfinity());
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).enumPublicFieldsOnly);
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).enumSetWrittenOldWay);
        assertFalse(opts.isCloseStream());
        assertTrue(opts.isMinimalShowingType());
    }

    @Test
    public void testAliasMapsViaBuilder() {
        Map<String, String> map = new HashMap<>();
        map.put("java.lang.Integer", "Int");
        WriteOptionsBuilder b = new WriteOptionsBuilder().aliasTypeNames(map);
        WriteOptions opts = b.build();
        assertEquals("Int", opts.getTypeNameAlias("java.lang.Integer"));
    }

    @Test
    public void testRemoveAliasTypeNamesMatching() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .aliasTypeName("java.util.HashMap", "HM")
                .aliasTypeName("java.util.Hashtable", "HT");
        b.removeAliasTypeNamesMatching("java.util.Has*");
        WriteOptions opts = b.build();
        assertEquals("HM", opts.getTypeNameAlias("java.util.HashMap"));
        assertEquals("java.util.Hashtable", opts.getTypeNameAlias("java.util.Hashtable"));
    }

    @Test
    public void testShowTypeInfoMethods() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .showTypeInfoAlways()
                .showTypeInfoNever()
                .showTypeInfoMinimal();
        WriteOptions opts = b.build();
        assertTrue(opts.isMinimalShowingType());
        assertFalse(opts.isAlwaysShowingType());
        assertFalse(opts.isNeverShowingType());
    }

    @Test
    public void testCustomWrittenClassesManagement() {
        JsonWriter.JsonClassWriter w1 = new DummyWriter();
        JsonWriter.JsonClassWriter w2 = new DummyWriter();

        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(Sample.class, w1);
        map.put(Other.class, w2);

        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .setCustomWrittenClasses(map);

        WriteOptions opts = b.build();
        assertSame(w1, opts.getCustomWriter(Sample.class));
        assertSame(w2, opts.getCustomWriter(Other.class));

        // add another writer via addCustomWrittenClass
        JsonWriter.JsonClassWriter w3 = new DummyWriter();
        b.addCustomWrittenClass(Sample.class, w3);
        WriteOptions opts2 = b.build();
        assertSame(w3, opts2.getCustomWriter(Sample.class));
    }

    @Test
    public void testIncludedAndExcludedFields() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addIncludedField(Sample.class, "included")
                .addExcludedField(Sample.class, "excluded");

        WriteOptions opts = b.build();
        assertTrue(opts.getIncludedFields(Sample.class).contains("included"));
        assertTrue(opts.getExcludedFields(Sample.class).contains("excluded"));
    }

    @Test
    public void testDateFormatShortcuts() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .isoDateFormat()
                .longDateFormat(); // longDateFormat overrides isoDateFormat
        WriteOptions opts = b.build();
        assertTrue(opts.isLongDateFormat());
    }

    @Test
    public void testAddNonReferenceableClass() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addNonReferenceableClass(Sample.class);
        WriteOptions opts = b.build();
        assertTrue(opts.isNonReferenceableClass(Sample.class));
    }

    @Test
    public void testAddCustomOptionAndNullRemoval() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 123);
        WriteOptions opts = b.build();
        assertEquals("value1", opts.getCustomOption("key1"));
        assertEquals(123, opts.getCustomOption("key2"));

        // Remove key2 by passing null
        b.addCustomOption("key2", null);
        WriteOptions opts2 = b.build();
        assertNull(opts2.getCustomOption("key2"));
    }

    @Test
    public void testFieldAndMethodFilterManagement() {
        FieldFilter ff = new StaticFieldFilter();
        MethodFilter mf = new DefaultMethodFilter();

        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addFieldFilter("static", ff)
                .removeFieldFilter("static")
                .addMethodFilter("default", mf)
                .removeMethodFilter("default");

        WriteOptions opts = b.build();
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).fieldFilters.containsKey("static"));
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).methodFilters.containsKey("default"));
    }

    @Test
    public void testAccessorFactoryOrdering() {
        AccessorFactory factory1 = new GetMethodAccessorFactory();
        AccessorFactory factory2 = new IsMethodAccessorFactory();

        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addAccessorFactory("first", factory1)
                .addAccessorFactory("second", factory2);

        WriteOptions opts = b.build();
        LinkedHashMap<String, AccessorFactory> map = (LinkedHashMap<String, AccessorFactory>) ((WriteOptionsBuilder.DefaultWriteOptions) opts).accessorFactories;
        Iterator<String> it = map.keySet().iterator();
        assertEquals("second", it.next()); // last added should be first in the chain
        assertEquals("first", it.next());
    }

    @Test
    public void testBuildMakesOptionsImmutable() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .shortMetaKeys(true);
        WriteOptions opts = b.build();

        // The underlying maps should be unmodifiable
        try {
            ((Map<String, String>) opts.aliases()).put("x", "y");
            fail("Expected UnsupportedOperationException on alias map");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            opts.getIncludedFields(Sample.class).add("foo");
            fail("Expected UnsupportedOperationException on included fields set");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  EDGE CASE & EXCEPTION TESTS                                      */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testAliasTypeNameWithInvalidClassThrows() {
        // "non.existent.Class" cannot be loaded – should trigger Convention.throwIfClassNotFound
        new WriteOptionsBuilder().aliasTypeName("non.existent.Class", "alias");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAliasTypeNameDuplicateKeyThrows() {
        // First alias
        new WriteOptionsBuilder().aliasTypeName(String.class, "Str");
        // Duplicate for same class should cause throwIfKeyExists
        new WriteOptionsBuilder().aliasTypeName(String.class, "Another");
    }

    @Test(expected = JsonIoException.class)
    public void testAddCustomOptionNullKeyThrows() {
        new WriteOptionsBuilder().addCustomOption(null, "value");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddNonStandardGetterNullClassThrows() {
        new WriteOptionsBuilder().addNonStandardGetter(null, "field", "method");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddNonStandardGetterNullFieldThrows() {
        new WriteOptionsBuilder().addNonStandardGetter(Sample.class, null, "method");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddNonStandardGetterNullMethodThrows() {
        new WriteOptionsBuilder().addNonStandardGetter(Sample.class, "field", null);
    }

    @Test
    public void testRemoveNonexistentPermanentMethodFilterIsNoOp() {
        // Should not throw
        WriteOptionsBuilder.removePermanentMethodFilter("doesNotExist");
    }

    @Test
    public void testLruSizeUpdatesCachesProperly() {
        WriteOptionsBuilder b = new WriteOptionsBuilder().lruSize(5);
        WriteOptions opts = b.build();

        // Ensure the LRU size is reflected
        assertEquals(5, opts.getLruSize());

        // The caches should be empty after build (clearCaches called)
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).classMetaCache.isEmpty());
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).accessorsCache.isEmpty());
    }

    @Test
    public void testAddIncludedFieldsCollectionAndMap() {
        List<String> fields = Arrays.asList("a", "b");
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(Sample.class, fields);

        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addIncludedFields(Sample.class, fields)
                .addIncludedFields(map);

        WriteOptions opts = b.build();
        Set<String> inc = opts.getIncludedFields(Sample.class);
        assertTrue(inc.containsAll(fields));
    }

    @Test
    public void testAddExcludedFieldsCollectionAndMap() {
        List<String> fields = Arrays.asList("x", "y");
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(Sample.class, fields);

        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addExcludedFields(Sample.class, fields)
                .addExcludedFields(map);

        WriteOptions opts = b.build();
        Set<String> exc = opts.getExcludedFields(Sample.class);
        assertTrue(exc.containsAll(fields));
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  SUPPORTING CLASSES                                               */
    /* ---------------------------------------------------------------------- */

    /** Simple POJO used for reflection‑based tests. */
    public static class Sample {
        public String visible;
        private String hidden;
    }

    /** Second test class – used for custom writer maps. */
    public static class Other {
        public int id;
    }

    /** Minimal JsonClassWriter implementation for testing. */
    public static class DummyWriter implements JsonWriter.JsonClassWriter {
        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            // No‑op writer – not used in these tests
        }

        @Override
        public boolean hasPrimitiveForm(WriterContext context) {
            return false;
        }

        @Override
        public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {
            // No‑op
        }

        @Override
        public String getTypeName(Object o) {
            return o.getClass().getSimpleName();
        }
    }
}
