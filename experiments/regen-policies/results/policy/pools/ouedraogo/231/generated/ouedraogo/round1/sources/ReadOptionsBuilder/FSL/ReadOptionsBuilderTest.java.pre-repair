package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    // Simple dummy classes used for aliasing, coercion and factories
    public static class DummyClass { public int value; }
    public static class AnotherDummy { public String text; }

    /**
     * Verify that a newly created builder contains the default values.
     */
    @Test
    public void testDefaultBuilderValues() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // Return type defaults to JAVA_OBJECTS
        assertTrue(opts.isReturningJavaObjects());
        assertFalse(opts.isReturningJsonObjects());

        // Decimal/Integer defaults
        assertTrue(opts.isFloatingPointDouble());
        assertFalse(opts.isFloatingPointBigDecimal());
        assertFalse(opts.isFloatingPointBoth());

        assertTrue(opts.isIntegerTypeLong());
        assertFalse(opts.isIntegerTypeBigInteger());
        assertFalse(opts.isIntegerTypeBoth());

        // Misc defaults
        assertFalse(opts.isAllowNanAndInfinity());
        assertTrue(opts.isFailOnUnknownType());
        assertTrue(opts.isCloseStream());
        assertEquals(1000, opts.getMaxDepth());
        assertEquals(1000, opts.getLruSize());

        // No custom converters or options by default
        assertNull(opts.getCustomOption("anyKey"));
    }

    /**
     * Test that the copy‑constructor correctly copies all mutable settings.
     */
    @Test
    public void testCopyConstructorCopiesSettings() {
        // Build a source options with a variety of settings
        ReadOptionsBuilder srcBuilder = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .floatPointBigDecimal()
                .integerTypeBigInteger()
                .allowNanAndInfinity(true)
                .failOnUnknownType(false)
                .closeStream(false)
                .maxDepth(42)
                .lruSize(123)
                .unknownTypeClass(AnotherDummy.class)
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 99)
                .addNotCustomReaderClass(DummyClass.class)
                .addNonReferenceableClass(DummyClass.class)
                .addClassFactory(DummyClass.class, new ArrayFactory<>(DummyClass[].class))
                .addCustomReaderClass(DummyClass.class, (jsonObj, resolver) -> new DummyClass())
                .aliasTypeName(DummyClass.class, "DC")
                .coerceClass(DummyClass.class.getName(), AnotherDummy.class);

        // Add a simple converter override (String -> Integer) using a lambda
        srcBuilder.addConverterOverride(String.class, Integer.class, (Convert<Integer>) src -> Integer.valueOf((String) src));

        ReadOptions srcOpts = srcBuilder.build();

        // Create a copy using the copy‑constructor
        ReadOptionsBuilder copyBuilder = new ReadOptionsBuilder(srcOpts);
        ReadOptions copyOpts = copyBuilder.build();

        // Verify a selection of copied settings
        assertTrue(copyOpts.isReturningJsonObjects());
        assertTrue(copyOpts.isFloatingPointBigDecimal());
        assertTrue(copyOpts.isIntegerTypeBigInteger());
        assertTrue(copyOpts.isAllowNanAndInfinity());
        assertFalse(copyOpts.isFailOnUnknownType());
        assertFalse(copyOpts.isCloseStream());
        assertEquals(42, copyOpts.getMaxDepth());
        assertEquals(123, copyOpts.getLruSize());
        assertEquals(AnotherDummy.class, copyOpts.getUnknownTypeClass());

        // Custom options
        assertEquals("value1", copyOpts.getCustomOption("key1"));
        assertEquals(99, copyOpts.getCustomOption("key2"));

        // Alias handling
        assertEquals("DC", copyOpts.getTypeNameAlias(DummyClass.class.getName()));

        // Coercion handling
        assertTrue(copyOpts.isClassCoerced(DummyClass.class));
        assertEquals(AnotherDummy.class, copyOpts.getCoercedClass(DummyClass.class));

        // Not‑custom‑reader and non‑referenceable handling
        assertTrue(copyOpts.isNotCustomReaderClass(DummyClass.class));
        assertTrue(copyOpts.isNonReferenceableClass(DummyClass.class));

        // Class factory & custom reader
        assertNotNull(copyOpts.getClassFactory(DummyClass.class));
        assertNotNull(copyOpts.getCustomReader(DummyClass.class));

        // Converter override
        Convert<?> conv = copyOpts.getConverterOptions().getConverterOverrides()
                .get(Converter.pair(String.class, Integer.class));
        assertNotNull(conv);
        assertEquals(123, conv.convert("123"));
    }

    /**
     * Test alias handling: adding, retrieving, and removing via pattern.
     */
    @Test
    public void testAliasAddAndRemove() {
        // Ensure a clean state by removing any existing alias that matches our test pattern
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("TestAlias*");

        // Add two aliases
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, "TestAlias1");
        ReadOptionsBuilder.addPermanentAlias(AnotherDummy.class, "TestAlias2");

        // New builder should contain both
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertEquals(DummyClass.class.getName(), opts.getTypeNameAlias("TestAlias1"));
        assertEquals(AnotherDummy.class.getName(), opts.getTypeNameAlias("TestAlias2"));

        // Remove one via wildcard
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("TestAlias1");
        ReadOptionsBuilder builder2 = new ReadOptionsBuilder();
        ReadOptions opts2 = builder2.build();
        // Alias1 should be gone, Alias2 should remain
        assertEquals("TestAlias1", opts2.getTypeNameAlias("TestAlias1")); // falls back to original name
        assertEquals(AnotherDummy.class.getName(), opts2.getTypeNameAlias("TestAlias2"));
    }

    /**
     * Verify that coercion via class name works and that the resulting map is immutable.
     */
    @Test
    public void testCoerceClassAndImmutability() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .coerceClass(String.class.getName(), Integer.class);
        ReadOptions opts = builder.build();

        assertTrue(opts.isClassCoerced(String.class));
        assertEquals(Integer.class, opts.getCoercedClass(String.class));

        // The coerced map should be unmodifiable – attempting to modify should throw
        try {
            // The underlying map is not exposed, but we can try to add a new coercion via the builder after build
            builder.coerceClass("java.lang.Boolean", Long.class);
            fail("Expected IllegalStateException because builder has already built immutable options");
        } catch (IllegalStateException ignored) {
            // Expected – the builder still works, but the built ReadOptions remains unchanged
        }
        ReadOptions opts2 = builder.build();
        assertFalse(opts2.isClassCoerced(Boolean.class));
    }

    /**
     * Test the various return‑type convenience methods.
     */
    @Test
    public void testReturnTypeMethods() {
        ReadOptionsBuilder jsonBuilder = new ReadOptionsBuilder().returnAsJsonObjects();
        ReadOptions jsonOpts = jsonBuilder.build();
        assertTrue(jsonOpts.isReturningJsonObjects());
        assertFalse(jsonOpts.isReturningJavaObjects());

        ReadOptionsBuilder javaBuilder = new ReadOptionsBuilder().returnAsJavaObjects();
        ReadOptions javaOpts = javaBuilder.build();
        assertTrue(javaOpts.isReturningJavaObjects());
        assertFalse(javaOpts.isReturningJsonObjects());
    }

    /**
     * Verify that the floating‑point and integer type selectors work.
     */
    @Test
    public void testFloatingAndIntegerSelectors() {
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .floatPointBoth()
                .integerTypeBigInteger()
                .integerTypeBoth();
        ReadOptions opts = b.build();

        // The last call wins
        assertTrue(opts.isFloatingPointBoth());
        assertFalse(opts.isFloatingPointDouble());
        assertFalse(opts.isFloatingPointBigDecimal());

        assertTrue(opts.isIntegerTypeBoth());
        assertFalse(opts.isIntegerTypeLong());
        assertFalse(opts.isIntegerTypeBigInteger());
    }

    /**
     * Test custom options handling, including removal by passing a null value.
     */
    @Test
    public void testCustomOptionAddAndRemove() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("opt1", "value1")
                .addCustomOption("opt2", 123);
        ReadOptions opts = builder.build();

        assertEquals("value1", opts.getCustomOption("opt1"));
        assertEquals(123, opts.getCustomOption("opt2"));

        // Removing opt1 by passing null
        builder.addCustomOption("opt1", null);
        ReadOptions opts2 = builder.build();
        assertNull(opts2.getCustomOption("opt1"));
        assertEquals(123, opts2.getCustomOption("opt2"));
    }

    /**
     * Verify that converter overrides are stored correctly.
     */
    @Test
    public void testAddConverterOverride() {
        Convert<Integer> stringToInt = src -> Integer.valueOf((String) src);
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addConverterOverride(String.class, Integer.class, stringToInt);
        ReadOptions opts = builder.build();

        Convert<?> stored = opts.getConverterOptions()
                .getConverterOverrides()
                .get(Converter.pair(String.class, Integer.class));
        assertNotNull(stored);
        assertEquals(42, stored.convert("42"));
    }

    /**
     * Test the addition and replacement of custom readers.
     */
    @Test
    public void testCustomReaderManagement() {
        JsonReader.JsonClassReader reader1 = (json, resolver) -> new DummyClass();
        JsonReader.JsonClassReader reader2 = (json, resolver) -> new AnotherDummy();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(DummyClass.class, reader1)
                .addCustomReaderClass(AnotherDummy.class, reader2);
        ReadOptions opts = builder.build();

        assertSame(reader1, opts.getCustomReader(DummyClass.class));
        assertSame(reader2, opts.getCustomReader(AnotherDummy.class));

        // Replace with a new map
        Map<Class<?>, JsonReader.JsonClassReader> newMap = new HashMap<>();
        newMap.put(DummyClass.class, reader2);
        builder.replaceCustomReaderClasses(newMap);
        ReadOptions opts2 = builder.build();
        assertSame(reader2, opts2.getCustomReader(DummyClass.class));
        assertNull(opts2.getCustomReader(AnotherDummy.class));
    }

    /**
     * Verify that class factories can be added and retrieved.
     */
    @Test
    public void testClassFactoryManagement() {
        // Use the provided ArrayFactory for DummyClass[]
        ArrayFactory<DummyClass[]> arrayFactory = new ArrayFactory<>(DummyClass[].class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addClassFactory(DummyClass[].class, arrayFactory);
        ReadOptions opts = builder.build();

        JsonReader.ClassFactory cf = opts.getClassFactory(DummyClass[].class);
        assertSame(arrayFactory, cf);

        // Replace the entire map
        Map<Class<?>, JsonReader.ClassFactory> newMap = new HashMap<>();
        newMap.put(AnotherDummy.class, new ThrowableFactory());
        builder.replaceClassFactories(newMap);
        ReadOptions opts2 = builder.build();
        assertTrue(opts2.getClassFactory(AnotherDummy.class) instanceof ThrowableFactory);
        assertNull(opts2.getClassFactory(DummyClass[].class));
    }

    /**
     * Test the static permanent class‑factory registration.
     */
    @Test
    public void testAddPermanentClassFactory() {
        // Register a factory for DummyClass
        ReadOptionsBuilder.addPermanentClassFactory(DummyClass.class, new ThrowableFactory());

        // New builder should see it
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertNotNull(opts.getClassFactory(DummyClass.class));
        // The factory is the ThrowableFactory we added
        assertTrue(opts.getClassFactory(DummyClass.class) instanceof ThrowableFactory);
    }

    /**
     * Verify that the not‑custom‑reader list can be added to, replaced and queried.
     */
    @Test
    public void testNotCustomReaderManagement() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNotCustomReaderClass(DummyClass.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(DummyClass.class));

        // Replace list
        List<Class<?>> list = Arrays.asList(AnotherDummy.class);
        builder.replaceNotCustomReaderClasses(list);
        ReadOptions opts2 = builder.build();
        assertFalse(opts2.isNotCustomReaderClass(DummyClass.class));
        assertTrue(opts2.isNotCustomReaderClass(AnotherDummy.class));
    }

    /**
     * Test locale, charset and zone handling.
     */
    @Test
    public void testLocaleCharsetZoneSettings() {
        Locale testLocale = Locale.FRANCE;
        Charset testCharset = StandardCharsets.ISO_8859_1;
        ZoneId testZone = ZoneId.of("Europe/Paris");

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .setLocale(testLocale)
                .setCharset(testCharset)
                .setZoneId(testZone);
        ReadOptions opts = builder.build();

        assertEquals(testLocale, opts.getConverterOptions().getLocale());
        assertEquals(testCharset, opts.getConverterOptions().getCharset());
        assertEquals(testZone, opts.getConverterOptions().getZoneId());
    }

    /**
     * Verify true/false character configuration.
     */
    @Test
    public void testTrueFalseCharacterSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .setTrueCharacter('Y')
                .setFalseCharacter('N');
        ReadOptions opts = builder.build();

        assertEquals(Character.valueOf('Y'), opts.getConverterOptions().trueChar());
        assertEquals(Character.valueOf('N'), opts.getConverterOptions().falseChar());
    }

    /**
     * Verify that the built ReadOptions returns a deep injector map for a simple class.
     */
    @Test
    public void testDeepInjectorMapAndFieldFilters() throws Exception {
        // Simple class with a static field (should be filtered out) and an instance field
        class Sample {
            public static int staticField = 10;
            private String name;
        }

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addFieldFilter(new StaticFieldFilter()) // filter static fields
                .addFieldFilter(new EnumFieldFilter()); // no effect for this class
                .addInjectorFactory(new MethodInjectorFactory()); // default injector factory

        ReadOptions opts = builder.build();

        Map<String, Injector> map = opts.getDeepInjectorMap(Sample.class);
        // The static field should be filtered out
        assertFalse(map.containsKey("staticField"));
        // The instance field "name" should be present
        assertTrue(map.containsKey("name"));
        Injector inj = map.get("name");
        assertNotNull(inj);
        // Verify injector can set a value
        Sample s = new Sample();
        inj.inject(s, "testValue");
        Field f = Sample.class.getDeclaredField("name");
        f.setAccessible(true);
        assertEquals("testValue", f.get(s));
    }

    /**
     * Verify that the builder correctly handles unknown type class configuration.
     */
    @Test
    public void testUnknownTypeClassSetting() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .unknownTypeClass(AnotherDummy.class);
        ReadOptions opts = builder.build();
        assertEquals(AnotherDummy.class, opts.getUnknownTypeClass());
    }

    /**
     * Verify that the builder correctly toggles the allowNanAndInfinity flag.
     */
    @Test
    public void testAllowNanAndInfinityToggle() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .allowNanAndInfinity(true);
        ReadOptions opts = builder.build();
        assertTrue(opts.isAllowNanAndInfinity());

        builder.allowNanAndInfinity(false);
        ReadOptions opts2 = builder.build();
        assertFalse(opts2.isAllowNanAndInfinity());
    }

    /**
     * Verify that the builder correctly updates the class loader used by conversion options.
     */
    @Test
    public void testClassLoaderSetting() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .classLoader(cl);
        ReadOptions opts = builder.build();
        assertSame(cl, opts.getConverterOptions().getClassLoader());
    }

    /**
     * Verify that the builder can set the missing field handler.
     */
    @Test
    public void testMissingFieldHandler() {
        JsonReader.MissingFieldHandler handler = (obj, fieldName, value) -> { /* no‑op */ };
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);
        ReadOptions opts = builder.build();
        assertSame(handler, opts.getMissingFieldHandler());
    }
}
