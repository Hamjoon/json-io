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
import com.cedarsoftware.util.LRUCache;
import org.junit.After;
import org.junit.Test;

import java.io.Writer;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilderTest {

    /*** Helper classes used in the tests ***/
    public static class DummyClass { }

    public static class Sample {
        public int a = 1;
        private int b = 2;
        static int s = 3;
        transient int t = 4;
        public boolean flag = true;
        public int getA() { return a; }
        public boolean isFlag() { return flag; }
    }

    /*** A simple AccessorFactory that never creates an accessor – used to test factory registration ***/
    public static class NoOpAccessorFactory implements AccessorFactory {
        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            return null;
        }
    }

    /*** Cleanup any permanent aliases added during tests to avoid side‑effects on other tests ***/
    @After
    public void cleanup() {
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(DummyClass.class.getName());
    }

    @Test
    public void testDefaultWriteOptionsIsImmutable() {
        WriteOptions def = WriteOptionsBuilder.getDefaultWriteOptions();
        // The alias map should be unmodifiable – attempt to modify must throw
        try {
            def.aliases().put("X", "Y");
            fail("Expected UnsupportedOperationException when modifying default aliases");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        // Verify default prettyPrint is false
        assertFalse(def.isPrettyPrint());
    }

    @Test
    public void testAddPermanentAliasAndBuilderInheritance() {
        // Add a permanent alias for DummyClass
        WriteOptionsBuilder.addPermanentAlias(DummyClass.class, "DC");
        // New builder should inherit this alias
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        assertEquals("DC", opts.getTypeNameAlias(DummyClass.class.getName()));
        // Remove it again and verify it disappears from a fresh builder
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(DummyClass.class.getName());
        WriteOptionsBuilder fresh = new WriteOptionsBuilder();
        assertEquals(DummyClass.class.getName(), fresh.build().getTypeNameAlias(DummyClass.class.getName()));
    }

    @Test
    public void testAliasTypeNameMethodsAndDuplicateDetection() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName(DummyClass.class, "DC1")
               .aliasTypeName(DummyClass.class.getName(), "DC2");
        WriteOptions opts = builder.build();
        // The later call overwrites the earlier mapping (same type name)
        assertEquals("DC2", opts.getTypeNameAlias(DummyClass.class.getName()));

        // Adding the same type name again should throw (duplicate key detection)
        try {
            builder.aliasTypeName(DummyClass.class, "Another");
            fail("Expected IllegalArgumentException for duplicate alias key");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testShowTypeInfoSettings() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.showTypeInfoAlways();
        assertTrue(builder.build().isAlwaysShowingType());
        assertFalse(builder.build().isNeverShowingType());

        builder.showTypeInfoNever();
        assertTrue(builder.build().isNeverShowingType());
        assertFalse(builder.build().isAlwaysShowingType());

        builder.showTypeInfoMinimal();
        assertTrue(builder.build().isMinimalShowingType());
    }

    @Test
    public void testBooleanOptionSetters() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .closeStream(false);

        WriteOptions opts = builder.build();
        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isWriteLongsAsStrings());
        assertTrue(opts.isSkipNullFields());
        assertTrue(opts.isForceMapOutputAsTwoArrays());
        assertTrue(opts.isAllowNanAndInfinity());
        assertFalse(opts.isCloseStream());
    }

    @Test
    public void testEnumWriterConfiguration() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(true);
        // enumPublicFieldsOnly flag should be true after the call
        assertTrue(((DefaultWriteOptions) builder.build()).isEnumPublicFieldsOnly());
    }

    @Test
    public void testLongDateFormatAndCustomWriterDetection() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .longDateFormat();
        WriteOptions opts = builder.build();
        assertTrue(opts.isLongDateFormat());

        // The writer for Date should be an instance of Writers.DateAsLongWriter (cannot reference directly)
        JsonWriter.JsonClassWriter writer = ((DefaultWriteOptions) opts).getCustomWriter(Date.class);
        assertNotNull(writer);
        assertEquals(Writers.DateAsLongWriter.class, writer.getClass());
    }

    @Test
    public void testAddNonStandardGetter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonStandardGetter(Sample.class, "custom", "getCustom");
        DefaultWriteOptions opts = (DefaultWriteOptions) builder.build();
        Map<String, String> map = opts.nonStandardGetters.get(Sample.class);
        assertNotNull(map);
        assertEquals("getCustom", map.get("custom"));
    }

    @Test
    public void testIncludedAndExcludedFieldsImpactOnDeepDeclaredFields() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(Sample.class, "a")
                .addExcludedField(Sample.class, "b")
                .addFieldFilter("testStatic", new StaticFieldFilter()); // static fields are filtered by default

        // Add a custom filter that excludes field named "a"
        builder.addFieldFilter("excludeA", field -> "a".equals(field.getName()));

        WriteOptions opts = builder.build();
        Map<String, Field> fields = ((DefaultWriteOptions) opts).getDeepDeclaredFields(Sample.class);
        // "a" is excluded by custom filter, "b" is explicitly excluded, static field "s" filtered, "t" is transient and not included
        assertFalse(fields.containsKey("a"));
        assertFalse(fields.containsKey("b"));
        assertFalse(fields.containsKey("s"));
        assertFalse(fields.containsKey("t"));
        // Only "flag" should remain
        assertTrue(fields.containsKey("flag"));
    }

    @Test
    public void testMethodFilterPreventsMethodAccessorCreation() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNamedMethodFilter("filterIsFlag", Sample.class, "isFlag");

        // The method "isFlag" should be filtered out, causing the accessor to fall back to field access
        List<Accessor> accessors = builder.build().getAccessorsForClass(Sample.class);
        boolean foundIsFlagMethodAccessor = false;
        for (Accessor a : accessors) {
            if (a.isMethod() && "isFlag".equals(a.getFieldOrMethodName())) {
                foundIsFlagMethodAccessor = true;
                break;
            }
        }
        assertFalse("Method accessor for isFlag should have been filtered", foundIsFlagMethodAccessor);
    }

    @Test
    public void testAddAndRemoveAccessorFactory() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addAccessorFactory("noop", new NoOpAccessorFactory());

        // Verify factory is present
        assertTrue(((DefaultWriteOptions) builder.build()).accessorFactories.containsKey("noop"));

        // Remove it and verify removal
        builder.removeAccessorFactory("noop");
        assertFalse(((DefaultWriteOptions) builder.build()).accessorFactories.containsKey("noop"));
    }

    @Test
    public void testCustomOptionAddAndRemove() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("myKey", "myValue");
        WriteOptions opts = builder.build();
        assertEquals("myValue", ((DefaultWriteOptions) opts).getCustomOption("myKey"));

        // Removing the option (null value) should delete it
        builder.addCustomOption("myKey", null);
        assertNull(((DefaultWriteOptions) builder.build()).getCustomOption("myKey"));
    }

    @Test
    public void testLruSizeAdjustmentAndCacheReplacement() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .lruSize(5);
        DefaultWriteOptions opts = (DefaultWriteOptions) builder.build();
        assertEquals(5, opts.getLruSize());

        // Verify that the caches are LRUCache instances with the new size
        assertTrue(opts.accessorsCache instanceof LRUCache);
        assertTrue(opts.classMetaCache instanceof LRUCache);
        // The internal capacity is not directly exposed, but we can ensure the cache objects are not null
        assertNotNull(opts.accessorsCache);
        assertNotNull(opts.classMetaCache);
    }

    @Test
    public void testBuildProducesUnmodifiableCollections() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addFieldFilter("temp", new StaticFieldFilter())
                .addMethodFilter("tempMethod", new DefaultMethodFilter())
                .addAccessorFactory("tempFactory", new GetMethodAccessorFactory());

        DefaultWriteOptions opts = (DefaultWriteOptions) builder.build();

        // All collection fields should be unmodifiable – attempts to modify must throw
        try {
            opts.fieldFilters.put("new", new EnumFieldFilter());
            fail("Expected UnsupportedOperationException for fieldFilters");
        } catch (UnsupportedOperationException expected) { }

        try {
            opts.methodFilters.put("new", new DefaultMethodFilter());
            fail("Expected UnsupportedOperationException for methodFilters");
        } catch (UnsupportedOperationException expected) { }

        try {
            opts.accessorFactories.put("new", new IsMethodAccessorFactory());
            fail("Expected UnsupportedOperationException for accessorFactories");
        } catch (UnsupportedOperationException expected) { }

        try {
            opts.aliasTypeNames.put("x", "y");
            fail("Expected UnsupportedOperationException for aliasTypeNames");
        } catch (UnsupportedOperationException expected) { }
    }

    @Test
    public void testCopyConstructorCopiesAllSettings() {
        WriteOptionsBuilder original = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .addCustomOption("opt", 123)
                .addCustomWrittenClass(String.class, new Writers.StringWriter())
                .addNonReferenceableClass(Sample.class);

        WriteOptionsBuilder copyBuilder = new WriteOptionsBuilder(original.build());
        WriteOptions copy = copyBuilder.build();

        assertTrue(copy.isPrettyPrint());
        assertTrue(copy.isWriteLongsAsStrings());
        assertEquals(123, ((DefaultWriteOptions) copy).getCustomOption("opt"));
        assertTrue(copy.isNonReferenceableClass(Sample.class));
        assertTrue(copy.isCustomWrittenClass(String.class));
    }

    @Test
    public void testRemoveAliasTypeNamesMatchingWorksOnBuilderInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(DummyClass.class, "DC")
                .aliasTypeName(DummyClass.class.getName(), "DC2");

        // Remove using wildcard pattern
        builder.removeAliasTypeNamesMatching("com.cedarsoftware.io.WriteOptionsBuilderTest$Dummy*");
        WriteOptions opts = builder.build();
        // Both aliases should be gone, falling back to class name
        assertEquals(DummyClass.class.getName(), opts.getTypeNameAlias(DummyClass.class.getName()));
    }
}
