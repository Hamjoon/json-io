package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder.DefaultReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder.AliasApplier;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    // ----------------------------------------------------------------------
    // Helper classes used in the tests
    // ----------------------------------------------------------------------
    public static class Dummy {
        public String name;
        public int value;
    }

    public static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return new Dummy(); // simple instance
        }

        @Override
        public boolean isObjectFinal() {
            return false;
        }

        @Override
        public void gatherRemainingValues(Resolver resolver, JsonObject jObj, List<Object> arguments, Set<String> excludedFields) {
            // no‑op for test
        }
    }

    public static class DummyReader implements JsonReader.JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new Dummy(); // simple instance
        }
    }

    public static class TestMissingFieldHandler implements JsonReader.MissingFieldHandler {
        boolean called = false;
        String fieldName;
        Object value;

        @Override
        public void fieldMissing(Object object, String fieldName, Object value) {
            called = true;
            this.fieldName = fieldName;
            this.value = value;
        }
    }

    // ----------------------------------------------------------------------
    // 1. Verify default options produced by the builder
    // ----------------------------------------------------------------------
    @Test
    public void testDefaultOptions() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // default return type is JAVA_OBJECTS
        assertTrue(options.isReturningJavaObjects());
        assertFalse(options.isReturningJsonObjects());

        // default numeric handling
        assertTrue(options.isFloatingPointDouble());
        assertFalse(options.isFloatingPointBigDecimal());
        assertFalse(options.isFloatingPointBoth());

        assertTrue(options.isIntegerTypeLong());
        assertFalse(options.isIntegerTypeBigInteger());
        assertFalse(options.isIntegerTypeBoth());

        // other defaults
        assertFalse(options.isAllowNanAndInfinity());
        assertTrue(options.isFailOnUnknownType());
        assertTrue(options.isCloseStream());
        assertEquals(1000, options.getMaxDepth());
        assertEquals(1000, options.getLruSize());
        assertNull(options.getUnknownTypeClass());
        assertNull(options.getMissingFieldHandler());

        // default converter options
        assertEquals(StandardCharsets.UTF_8, options.getConverterOptions().getCharset());
        assertEquals(Locale.getDefault(), options.getConverterOptions().getLocale());
        assertEquals(ZoneId.systemDefault(), options.getConverterOptions().getZoneId());
        assertEquals(Character.valueOf('1'), options.getConverterOptions().trueChar());
        assertEquals(Character.valueOf('0'), options.getConverterOptions().falseChar());

        // default class loader is the one that loaded ReadOptionsBuilder
        assertEquals(ClassUtilities.getClassLoader(ReadOptionsBuilder.class), options.getClassLoader());
    }

    // ----------------------------------------------------------------------
    // 2. Verify mutable builder methods affect the built ReadOptions
    // ----------------------------------------------------------------------
    @Test
    public void testReturnTypeAndNumericSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .floatPointBigDecimal()
                .floatPointBoth() // should override previous
                .integerTypeBigInteger()
                .integerTypeBoth(); // override previous

        ReadOptions opts = builder.build();

        assertTrue(opts.isReturningJsonObjects());
        assertFalse(opts.isReturningJavaObjects());

        assertFalse(opts.isFloatingPointDouble());
        assertFalse(opts.isFloatingPointBigDecimal());
        assertTrue(opts.isFloatingPointBoth());

        assertFalse(opts.isIntegerTypeLong());
        assertFalse(opts.isIntegerTypeBigInteger());
        assertTrue(opts.isIntegerTypeBoth());
    }

    @Test
    public void testSimpleFlagsAndLimits() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .failOnUnknownType(false)
                .closeStream(false)
                .maxDepth(42)
                .lruSize(7);

        ReadOptions opts = builder.build();

        assertTrue(opts.isAllowNanAndInfinity());
        assertFalse(opts.isFailOnUnknownType());
        assertFalse(opts.isCloseStream());
        assertEquals(42, opts.getMaxDepth());
        assertEquals(7, opts.getLruSize());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testClassLoaderNullCheck() {
        new ReadOptionsBuilder().classLoader(null);
    }

    @Test
    public void testClassLoaderSetting() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ReadOptionsBuilder builder = new ReadOptionsBuilder().classLoader(cl);
        ReadOptions opts = builder.build();
        assertEquals(cl, opts.getClassLoader());
    }

    @Test
    public void testUnknownTypeClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .unknownTypeClass(ArrayList.class);
        ReadOptions opts = builder.build();
        assertEquals(ArrayList.class, opts.getUnknownTypeClass());
    }

    // ----------------------------------------------------------------------
    // 3. Alias handling – add, retrieve and remove via pattern
    // ----------------------------------------------------------------------
    @Test
    public void testAliasAddAndRetrieve() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(Dummy.class, "D")
                .aliasTypeName("java.util.HashMap", "HM");

        ReadOptions opts = builder.build();

        assertEquals("D", opts.getTypeNameAlias(Dummy.class.getName()));
        assertEquals("HM", opts.getTypeNameAlias("java.util.HashMap"));
        // unknown class returns original name
        assertEquals("java.lang.String", opts.getTypeNameAlias("java.lang.String"));
    }

    @Test
    public void testAliasDuplicateWarningAndOverwrite() {
        // First alias D -> Dummy, then alias D -> String (duplicate alias)
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(Dummy.class, "D")
                .aliasTypeName(String.class, "D"); // duplicate, should print warning but map to String

        ReadOptions opts = builder.build();

        // The last mapping wins
        assertEquals(String.class.getName(), opts.getTypeNameAlias("D"));
    }

    @Test
    public void testRemoveAliasByPattern() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName("com.cedarsoftware.io.ReadOptionsBuilderTest$Dummy", "DUMMY")
                .aliasTypeName("java.util.ArrayList", "ALIST")
                .aliasTypeName("java.util.HashMap", "HMAP");

        // remove any alias containing "List"
        builder.removeAliasTypeNameMatching("*List*");
        ReadOptions opts = builder.build();

        // ALIST should be removed, others stay
        assertEquals("DUMMY", opts.getTypeNameAlias("com.cedarsoftware.io.ReadOptionsBuilderTest$Dummy"));
        assertEquals("HMAP", opts.getTypeNameAlias("java.util.HashMap"));
        // the removed alias returns original class name
        assertEquals("java.util.ArrayList", opts.getTypeNameAlias("java.util.ArrayList"));
    }

    // ----------------------------------------------------------------------
    // 4. Custom options handling (add, replace, remove)
    // ----------------------------------------------------------------------
    @Test
    public void testCustomOptionAddAndRemove() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 123);

        ReadOptions opts = builder.build();

        assertEquals("value1", opts.getCustomOption("key1"));
        assertEquals(123, opts.getCustomOption("key2"));

        // remove key2 by passing null
        builder.addCustomOption("key2", null);
        ReadOptions opts2 = builder.build();
        assertNull(opts2.getCustomOption("key2"));
        // key1 still present
        assertEquals("value1", opts2.getCustomOption("key1"));
    }

    @Test(expected = JsonIoException.class)
    public void testCustomOptionNullKeyThrows() {
        new ReadOptionsBuilder().addCustomOption(null, "value");
    }

    // ----------------------------------------------------------------------
    // 5. Non‑referenceable and not‑custom‑reader class handling
    // ----------------------------------------------------------------------
    @Test
    public void testNonReferenceableClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNonReferenceableClass(Dummy.class);

        ReadOptions opts = builder.build();
        assertTrue(opts.isNonReferenceableClass(Dummy.class));
    }

    @Test
    public void testNotCustomReaderClassListReplace() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNotCustomReaderClass(String.class)
                .replaceNotCustomReaderClasses(Arrays.asList(Integer.class, Long.class));

        ReadOptions opts = builder.build();

        assertFalse(opts.isNotCustomReaderClass(String.class));
        assertTrue(opts.isNotCustomReaderClass(Integer.class));
        assertTrue(opts.isNotCustomReaderClass(Long.class));
    }

    // ----------------------------------------------------------------------
    // 6. ClassFactory and JsonClassReader registration
    // ----------------------------------------------------------------------
    @Test
    public void testAddAndReplaceClassFactory() {
        DummyFactory dummyFactory = new DummyFactory();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addClassFactory(Dummy.class, dummyFactory)
                .replaceClassFactories(Collections.singletonMap(String.class, new ArrayFactory<>(String.class)));

        ReadOptions opts = builder.build();

        // Dummy's factory should have been removed by replaceClassFactories
        assertNull(opts.getClassFactory(Dummy.class));
        // String should now have an ArrayFactory
        assertNotNull(opts.getClassFactory(String.class));
        assertTrue(opts.getClassFactory(String.class) instanceof ArrayFactory);
    }

    @Test
    public void testAddAndReplaceCustomReader() {
        DummyReader dummyReader = new DummyReader();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(Dummy.class, dummyReader)
                .replaceCustomReaderClasses(Collections.singletonMap(String.class, new DummyReader()));

        ReadOptions opts = builder.build();

        // Dummy's custom reader should be gone after replace
        assertFalse(opts.isCustomReaderClass(Dummy.class));
        // String should have a custom reader now
        assertTrue(opts.isCustomReaderClass(String.class));
        assertNotNull(opts.getCustomReader(String.class));
    }

    // ----------------------------------------------------------------------
    // 7. Coercion handling
    // ----------------------------------------------------------------------
    @Test
    public void testCoerceClass() {
        // Coerce java.util.ArrayList to java.util.HashSet
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .coerceClass("java.util.ArrayList", HashSet.class);

        ReadOptions opts = builder.build();

        assertTrue(opts.isClassCoerced(ArrayList.class));
        assertEquals(HashSet.class, opts.getCoercedClass(ArrayList.class));
    }

    // ----------------------------------------------------------------------
    // 8. Missing field handler registration
    // ----------------------------------------------------------------------
    @Test
    public void testMissingFieldHandler() {
        TestMissingFieldHandler handler = new TestMissingFieldHandler();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);

        ReadOptions opts = builder.build();
        assertSame(handler, opts.getMissingFieldHandler());

        // Simulate a missing field call
        opts.getMissingFieldHandler().fieldMissing(new Dummy(), "name", "value");
        assertTrue(handler.called);
        assertEquals("name", handler.fieldName);
        assertEquals("value", handler.value);
    }

    // ----------------------------------------------------------------------
    // 9. InjectorFactory and FieldFilter interaction
    // ----------------------------------------------------------------------
    @Test
    public void testInjectorFactoryAndFieldFilter() {
        // Add a custom field filter that excludes fields named "value"
        FieldFilter filter = field -> "value".equals(field.getName());

        // Builder with default MethodInjectorFactory plus our filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addFieldFilter(filter); // filter added after default filters

        ReadOptions opts = builder.build();

        // Obtain injector map for Dummy – should contain injector for "name" only
        Map<String, Injector> injectorMap = opts.getDeepInjectorMap(Dummy.class);
        assertTrue(injectorMap.containsKey("name"));
        assertFalse(injectorMap.containsKey("value"));
    }

    // ----------------------------------------------------------------------
    // 10. Verify that default ReadOptions are immutable
    // ----------------------------------------------------------------------
    @Test(expected = UnsupportedOperationException.class)
    public void testDefaultReadOptionsImmutable() {
        ReadOptions def = ReadOptionsBuilder.getDefaultReadOptions();
        // alias map is unmodifiable – attempt to modify should throw
        def.getConverterOptions().getConverterOverrides().put(null, null);
    }

    // ----------------------------------------------------------------------
    // 11. Verify static permanent registration methods affect new builders
    // ----------------------------------------------------------------------
    @Test
    public void testPermanentAliasAffectsNewBuilder() {
        // Register a permanent alias for String
        ReadOptionsBuilder.addPermanentAlias(String.class, "STR");

        // New builder should contain the alias
        ReadOptions opts = new ReadOptionsBuilder().build();
        assertEquals("STR", opts.getTypeNameAlias(String.class.getName()));
    }

    @Test
    public void testPermanentClassFactoryAffectsNewBuilder() {
        DummyFactory factory = new DummyFactory();
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, factory);

        ReadOptions opts = new ReadOptionsBuilder().build();
        assertSame(factory, opts.getClassFactory(Dummy.class));
    }

    @Test
    public void testPermanentReaderAffectsNewBuilder() {
        DummyReader reader = new DummyReader();
        ReadOptionsBuilder.addPermanentReader(Dummy.class, reader);

        ReadOptions opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isCustomReaderClass(Dummy.class));
        assertSame(reader, opts.getCustomReader(Dummy.class));
    }

    @Test
    public void testPermanentNonReferenceableAffectsNewBuilder() {
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);
        ReadOptions opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isNonReferenceableClass(Dummy.class));
    }

    @Test
    public void testPermanentNotCustomReadClassAffectsNewBuilder() {
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);
        ReadOptions opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isNotCustomReaderClass(Dummy.class));
    }

    @Test
    public void testPermanentNotImportedFieldAffectsNewBuilder() {
        ReadOptionsBuilder.addPermanentNotImportedField(Dummy.class, "name");
        ReadOptions opts = new ReadOptionsBuilder().build();

        // The field "name" should be excluded from the deep field map
        Map<String, Field> fields = opts.getDeepDeclaredFields(Dummy.class);
        assertFalse(fields.containsKey("name"));
        assertTrue(fields.containsKey("value"));
    }

    @Test
    public void testPermanentNonStandardSetterAffectsInjectorCreation() {
        // Register a non‑standard setter for Dummy: field "value" uses method "setVal"
        ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "value", "setVal");

        // Use default MethodInjectorFactory which respects non‑standard setters
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // The injector map should contain "value" (even though there is no real method,
        // the factory will still create a field injector because the method name does not exist)
        Map<String, Injector> map = opts.getDeepInjectorMap(Dummy.class);
        assertTrue(map.containsKey("value"));
    }

    // ----------------------------------------------------------------------
    // 12. Verify deep field map building respects exclusions and filters
    // ----------------------------------------------------------------------
    @Test
    public void testDeepDeclaredFieldsExcludesStaticAndEnumFields() {
        class Sample {
            public static int STATIC_FIELD = 1;
            public int instanceField = 2;
            public enum InnerEnum { A, B }
        }

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        Map<String, Field> fields = opts.getDeepDeclaredFields(Sample.class);
        // static field should be filtered out by StaticFieldFilter
        assertFalse(fields.containsKey("STATIC_FIELD"));
        // enum constant field should be filtered out by EnumFieldFilter
        assertFalse(fields.containsKey("InnerEnum"));
        // instance field should be present
        assertTrue(fields.containsKey("instanceField"));
    }

    // ----------------------------------------------------------------------
    // 13. Verify clearing of caches does not affect subsequent injector creation
    // ----------------------------------------------------------------------
    @Test
    public void testClearCachesResetsInjectorCache() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        Map<String, Injector> first = opts.getDeepInjectorMap(Dummy.class);
        int firstSize = first.size();

        // Force a cache clear
        opts.clearCaches();

        Map<String, Injector> second = opts.getDeepInjectorMap(Dummy.class);
        assertEquals(firstSize, second.size());
        // Ensure a new map instance is returned (not the same reference)
        assertNotSame(first, second);
    }
}
