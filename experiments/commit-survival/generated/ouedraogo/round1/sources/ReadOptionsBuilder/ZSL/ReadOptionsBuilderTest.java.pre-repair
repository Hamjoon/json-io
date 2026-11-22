package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptionsBuilder.DefaultReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder.DefaultConverterOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Comprehensive JUnit‑4 test suite for {@link ReadOptionsBuilder}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default options (static {@code getDefaultReadOptions})</li>
 *   <li>All mutable builder methods (return type, numeric handling, flags, etc.)</li>
 *   <li>Alias handling (add, remove, pattern matching)</li>
 *   <li>Custom options handling (add, remove, null‑key validation)</li>
 *   <li>Permanent static registrations (class factories, readers, coercions, non‑referenceables, etc.)</li>
 *   <li>Copy‑constructor behaviour</li>
 *   <li>Converter‑override registration</li>
 *   <li>Non‑standard setter registration (via static method and reflection verification)</li>
 * </ul>
 *
 * No external mocking frameworks are used – all objects are real instances.
 */
public class ReadOptionsBuilderTest {

    /** Simple placeholder class used by custom factories/readers. */
    public static class Dummy {
        public String value = "dummy";
    }

    /** Dummy {@link JsonReader.JsonClassReader} implementation. */
    public static class DummyReader implements JsonReader.JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new Dummy();
        }
    }

    /** Dummy {@link JsonReader.ClassFactory} implementation. */
    public static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return new Dummy();
        }
    }

    /** Helper to clean static maps after each test that mutates them. */
    private void cleanupStaticMaps() {
        // Remove any aliases that were added during a test.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
        // Remove any permanent class factories / readers added.
        // The static maps are package‑private; we clear them via reflection.
        try {
            java.lang.reflect.Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
            f.setAccessible(true);
            ((Map<?, ?>) f.get(null)).clear();

            f = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
            f.setAccessible(true);
            ((Map<?, ?>) f.get(null)).clear();

            f = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
            f.setAccessible(true);
            ((Map<?, ?>) f.get(null)).clear();

            f = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
            f.setAccessible(true);
            ((Set<?>) f.get(null)).clear();

            f = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
            f.setAccessible(true);
            ((Map<?, ?>) f.get(null)).clear();

            f = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
            f.setAccessible(true);
            ((Map<?, ?>) f.get(null)).clear();
        } catch (Exception ignored) {
        }
    }

    @Test
    public void testDefaultReadOptions() {
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();

        // Numeric handling defaults
        assertTrue(defaults.isFloatingPointDouble());
        assertFalse(defaults.isFloatingPointBigDecimal());
        assertFalse(defaults.isFloatingPointBoth());

        assertTrue(defaults.isIntegerTypeLong());
        assertFalse(defaults.isIntegerTypeBigInteger());
        assertFalse(defaults.isIntegerTypeBoth());

        // Flags
        assertFalse(defaults.isAllowNanAndInfinity());
        assertTrue(defaults.isFailOnUnknownType());
        assertTrue(defaults.isCloseStream());

        // Limits
        assertEquals(1000, defaults.getMaxDepth());
        assertEquals(1000, defaults.getLruSize());

        // No aliases, no coercions, no custom readers/factories
        assertEquals("java.lang.String", defaults.getTypeNameAlias("java.lang.String"));
        assertFalse(defaults.isClassCoerced("java.util.ArrayList"));
        assertNull(defaults.getCoercedClass(ArrayList.class));
        assertNull(defaults.getCustomReader(String.class));
        assertNull(defaults.getClassFactory(String.class));

        // Return type defaults to Java objects
        assertTrue(defaults.isReturningJavaObjects());
        assertFalse(defaults.isReturningJsonObjects());

        // Converter defaults
        DefaultConverterOptions co = (DefaultConverterOptions) defaults.getConverterOptions();
        assertEquals(StandardCharsets.UTF_8, co.getCharset());
        assertEquals(Locale.getDefault(), co.getLocale());
        assertEquals(ZoneId.systemDefault(), co.getZoneId());
        assertEquals(CommonValues.CHARACTER_ONE, co.trueChar());
        assertEquals(CommonValues.CHARACTER_ZERO, co.falseChar());
    }

    @Test
    public void testBuilderSettersAndCopyConstructor() {
        // Build a custom options set
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .integerTypeBigInteger()
                .allowNanAndInfinity(true)
                .failOnUnknownType(false)
                .closeStream(false)
                .maxDepth(42)
                .lruSize(256)
                .returnAsNativeJsonObjects()
                .unknownTypeClass(HashMap.class)
                .addCustomOption("myOption", 12345)
                .addCustomOption("another", "value")
                .addNotCustomReaderClass(Dummy.class)
                .addClassFactory(Dummy.class, new DummyFactory())
                .addCustomReaderClass(Dummy.class, new DummyReader())
                .addNonReferenceableClass(Dummy.class)
                .addInjectorFactory(new MethodInjectorFactory())
                .addFieldFilter(new StaticFieldFilter())
                .addFieldFilter(new EnumFieldFilter());

        // Add a converter override (String -> Integer) using a simple lambda
        builder.addConverterOverride(String.class, Integer.class, (src, tgt) -> Integer.valueOf((String) src));

        ReadOptions custom = builder.build();

        // Verify numeric handling
        assertFalse(custom.isFloatingPointDouble());
        assertTrue(custom.isFloatingPointBigDecimal());
        assertFalse(custom.isFloatingPointBoth());

        assertFalse(custom.isIntegerTypeLong());
        assertTrue(custom.isIntegerTypeBigInteger());
        assertFalse(custom.isIntegerTypeBoth());

        // Verify flags / limits
        assertTrue(custom.isAllowNanAndInfinity());
        assertFalse(custom.isFailOnUnknownType());
        assertFalse(custom.isCloseStream());
        assertEquals(42, custom.getMaxDepth());
        assertEquals(256, custom.getLruSize());

        // Verify return type
        assertTrue(custom.isReturningJsonObjects());
        assertFalse(custom.isReturningJavaObjects());

        // Verify unknown type handling
        assertEquals(HashMap.class, custom.getUnknownTypeClass());

        // Verify custom options
        assertEquals(12345, custom.getCustomOption("myOption"));
        assertEquals("value", custom.getCustomOption("another"));
        assertNull(custom.getCustomOption("nonexistent"));

        // Verify not‑custom‑reader list
        assertTrue(custom.isNotCustomReaderClass(Dummy.class));

        // Verify class factory and custom reader
        assertTrue(custom.isCustomReaderClass(Dummy.class));
        assertNotNull(custom.getCustomReader(Dummy.class));
        assertNotNull(custom.getClassFactory(Dummy.class));

        // Verify non‑referenceable handling
        assertTrue(custom.isNonReferenceableClass(Dummy.class));

        // Verify converter override registration
        DefaultConverterOptions co = (DefaultConverterOptions) custom.getConverterOptions();
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = co.getConverterOverrides();
        assertThat(overrides.keySet(),
                hasItem(new AbstractMap.SimpleImmutableEntry<>(String.class, Integer.class)));

        // Build a copy via the copy‑constructor and verify that all values are preserved
        ReadOptionsBuilder copyBuilder = new ReadOptionsBuilder(custom);
        ReadOptions copy = copyBuilder.build();

        // Simple equality checks (deep equality of maps/sets is guaranteed by the builder)
        assertEquals(custom.isFloatingPointBigDecimal(), copy.isFloatingPointBigDecimal());
        assertEquals(custom.isIntegerTypeBigInteger(), copy.isIntegerTypeBigInteger());
        assertEquals(custom.isAllowNanAndInfinity(), copy.isAllowNanAndInfinity());
        assertEquals(custom.isFailOnUnknownType(), copy.isFailOnUnknownType());
        assertEquals(custom.isCloseStream(), copy.isCloseStream());
        assertEquals(custom.getMaxDepth(), copy.getMaxDepth());
        assertEquals(custom.getLruSize(), copy.getLruSize());
        assertEquals(custom.isReturningJsonObjects(), copy.isReturningJsonObjects());
        assertEquals(custom.getUnknownTypeClass(), copy.getUnknownTypeClass());
        assertEquals(custom.getCustomOption("myOption"), copy.getCustomOption("myOption"));
        assertTrue(copy.isNotCustomReaderClass(Dummy.class));
        assertTrue(copy.isCustomReaderClass(Dummy.class));
        assertNotNull(copy.getCustomReader(Dummy.class));
        assertNotNull(copy.getClassFactory(Dummy.class));
        assertTrue(copy.isNonReferenceableClass(Dummy.class));
    }

    @Test
    public void testAliasAddRemoveAndPatternMatching() {
        // Add a couple of aliases
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName("java.util.ArrayList", "AL")
                .aliasTypeName("java.util.HashMap", "HM");

        ReadOptions opts = builder.build();

        assertEquals("AL", opts.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("HM", opts.getTypeNameAlias("java.util.HashMap"));
        // Unknown alias returns the original name
        assertEquals("java.util.Set", opts.getTypeNameAlias("java.util.Set"));

        // Remove alias matching pattern "*Map"
        builder.removeAliasTypeNameMatching("*Map");
        ReadOptions afterRemoval = builder.build();

        // The HashMap alias should be gone, ArrayList remains
        assertEquals("AL", afterRemoval.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("java.util.HashMap", afterRemoval.getTypeNameAlias("java.util.HashMap"));
    }

    @Test
    public void testStaticPermanentAliasAndRemoval() {
        // Register a permanent alias
        ReadOptionsBuilder.addPermanentAlias(ArrayList.class, "ALIST");
        // Verify a *new* builder sees it
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertEquals("ALIST", opts.getTypeNameAlias(ArrayList.class.getName()));

        // Remove via pattern
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("AL*");
        // New builder should no longer have the alias
        ReadOptionsBuilder fresh = new ReadOptionsBuilder();
        ReadOptions freshOpts = fresh.build();
        assertEquals(ArrayList.class.getName(), freshOpts.getTypeNameAlias(ArrayList.class.getName()));
    }

    @Test
    public void testCustomOptionAddAndRemoval() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 99);
        ReadOptions opts = builder.build();

        assertEquals("value1", opts.getCustomOption("key1"));
        assertEquals(99, opts.getCustomOption("key2"));

        // Removing a key by passing null value
        builder.addCustomOption("key1", null);
        ReadOptions afterRemoval = builder.build();
        assertNull(afterRemoval.getCustomOption("key1"));
        assertEquals(99, afterRemoval.getCustomOption("key2"));
    }

    @Test(expected = JsonIoException.class)
    public void testCustomOptionNullKeyThrows() {
        new ReadOptionsBuilder().addCustomOption(null, "value");
    }

    @Test
    public void testPermanentClassFactoryAndReaderRegistration() {
        // Register a permanent class factory and reader for Dummy
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, new DummyFactory());
        ReadOptionsBuilder.addPermanentReader(Dummy.class, new DummyReader());

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // Verify that the factory and reader are visible
        assertTrue(opts.isCustomReaderClass(Dummy.class));
        assertNotNull(opts.getCustomReader(Dummy.class));
        assertNotNull(opts.getClassFactory(Dummy.class));

        // Clean up for other tests
        cleanupStaticMaps();
    }

    @Test
    public void testPermanentCoercedType() {
        // Coerce LinkedHashSet to ArrayList
        ReadOptionsBuilder.addPermanentCoercedType(LinkedHashSet.class, ArrayList.class);

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        assertTrue(opts.isClassCoerced(LinkedHashSet.class.getName()));
        assertEquals(ArrayList.class, opts.getCoercedClass(LinkedHashSet.class));
    }

    @Test
    public void testPermanentNonReferenceableClass() {
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        assertTrue(opts.isNonReferenceableClass(Dummy.class));
        cleanupStaticMaps();
    }

    @Test
    public void testPermanentNotImportedField() {
        ReadOptionsBuilder.addPermanentNotImportedField(String.class, "value");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // The field should be excluded from deep field map
        Map<String, Field> fields = opts.getDeepDeclaredFields(String.class);
        assertFalse(fields.containsKey("value"));
        cleanupStaticMaps();
    }

    @Test
    public void testPermanentNonStandardSetterRegistration() throws Exception {
        // Register a non‑standard setter for Throwable (initCause)
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "cause", "initCause");

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // Verify via reflection that the internal map contains the entry
        java.lang.reflect.Field mapField = DefaultReadOptions.class.getDeclaredField("nonStandardSetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) mapField.get(opts);
        assertNotNull(map.get(Throwable.class));
        assertEquals("initCause", map.get(Throwable.class).get("cause"));
        cleanupStaticMaps();
    }

    @Test
    public void testCoerceClassMethod() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .coerceClass("java.util.HashSet", ArrayList.class);
        ReadOptions opts = builder.build();

        assertTrue(opts.isClassCoerced("java.util.HashSet"));
        assertEquals(ArrayList.class, opts.getCoercedClass(HashSet.class));
    }

    @Test
    public void testClassLoaderSetting() {
        ClassLoader customCl = Thread.currentThread().getContextClassLoader();
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .classLoader(customCl);
        ReadOptions opts = builder.build();
        assertSame(customCl, opts.getClassLoader());
    }

    @Test
    public void testMissingFieldHandler() {
        JsonReader.MissingFieldHandler handler = (obj, name, value) -> {/*no‑op*/};
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);
        ReadOptions opts = builder.build();
        assertSame(handler, opts.getMissingFieldHandler());
    }

    @Test
    public void testAddAndReplaceNotCustomReaderClasses() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNotCustomReaderClass(String.class)
                .addNotCustomReaderClass(Integer.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(String.class));
        assertTrue(opts.isNotCustomReaderClass(Integer.class));

        // Replace with a new collection
        Collection<Class<?>> newSet = Collections.singleton(Dummy.class);
        builder.replaceNotCustomReaderClasses(newSet);
        ReadOptions afterReplace = builder.build();
        assertFalse(afterReplace.isNotCustomReaderClass(String.class));
        assertTrue(afterReplace.isNotCustomReaderClass(Dummy.class));
    }

    @Test
    public void testAddInjectorFactoryAndFieldFilterOrder() {
        // Use the default MethodInjectorFactory and two filters
        MethodInjectorFactory mif = new MethodInjectorFactory();
        EnumFieldFilter eff = new EnumFieldFilter();
        StaticFieldFilter sff = new StaticFieldFilter();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addInjectorFactory(mif)
                .addFieldFilter(eff)
                .addFieldFilter(sff);
        ReadOptions opts = builder.build();

        // Verify that the injector factories list contains the added factory
        java.lang.reflect.Field injectorListField = DefaultReadOptions.class.getDeclaredField("injectorFactories");
        injectorListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) injectorListField.get(opts);
        assertTrue(factories.contains(mif));

        // Verify that the field filters list contains both filters
        java.lang.reflect.Field filterListField = DefaultReadOptions.class.getDeclaredField("fieldFilters");
        filterListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filterListField.get(opts);
        assertTrue(filters.contains(eff));
        assertTrue(filters.contains(sff));
    }

    @Test
    public void testLruSizeResetsCaches() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Force caches to have some content
        ReadOptions opts1 = builder.build();
        Map<String, Field> fieldsBefore = opts1.getDeepDeclaredFields(String.class);
        assertFalse(fieldsBefore.isEmpty());

        // Change LRU size – this should create new cache instances
        builder.lruSize(10);
        ReadOptions opts2 = builder.build();

        // The caches are internal; we can verify that the new LRU size is reflected
        java.lang.reflect.Field lruField = DefaultReadOptions.class.getDeclaredField("lruSize");
        lruField.setAccessible(true);
        int lruSize = (int) lruField.get(opts2);
        assertEquals(10, lruSize);
    }

    @Test
    public void testSetLocaleAndCharset() {
        Locale customLocale = Locale.FRANCE;
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .setLocale(customLocale)
                .setCharset(StandardCharsets.ISO_8859_1);
        ReadOptions opts = builder.build();
        DefaultConverterOptions co = (DefaultConverterOptions) opts.getConverterOptions();
        assertEquals(customLocale, co.getLocale());
        assertEquals(StandardCharsets.ISO_8859_1, co.getCharset());
    }

    @Test
    public void testSetTrueAndFalseCharacters() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .setTrueCharacter('Y')
                .setFalseCharacter('N');
        ReadOptions opts = builder.build();
        DefaultConverterOptions co = (DefaultConverterOptions) opts.getConverterOptions();
        assertEquals(Character.valueOf('Y'), co.trueChar());
        assertEquals(Character.valueOf('N'), co.falseChar());
    }

    @Test
    public void testReplaceCustomReaderClasses() {
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(Dummy.class, new DummyReader());

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .replaceCustomReaderClasses(map);
        ReadOptions opts = builder.build();

        assertTrue(opts.isCustomReaderClass(Dummy.class));
        assertEquals(DummyReader.class, opts.getCustomReader(Dummy.class).getClass());
    }

    @Test
    public void testReplaceClassFactories() {
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        map.put(Dummy.class, new DummyFactory());

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .replaceClassFactories(map);
        ReadOptions opts = builder.build();

        assertEquals(DummyFactory.class, opts.getClassFactory(Dummy.class).getClass());
    }

    @Test
    public void testAddNonReferenceableClassMethod() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNonReferenceableClass(Dummy.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNonReferenceableClass(Dummy.class));
    }

    @Test
    public void testAddCustomReaderClassMethod() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(Dummy.class, new DummyReader());
        ReadOptions opts = builder.build();
        assertTrue(opts.isCustomReaderClass(Dummy.class));
        assertNotNull(opts.getCustomReader(Dummy.class));
    }

    @Test
    public void testAddClassFactoryMethod() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addClassFactory(Dummy.class, new DummyFactory());
        ReadOptions opts = builder.build();
        assertNotNull(opts.getClassFactory(Dummy.class));
        assertEquals(DummyFactory.class, opts.getClassFactory(Dummy.class).getClass());
    }

    @Test
    public void testReturnTypeSwitches() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJavaObjects();
        ReadOptions javaOpts = builder.build();
        assertTrue(javaOpts.isReturningJavaObjects());
        assertFalse(javaOpts.isReturningJsonObjects());

        builder.returnAsNativeJsonObjects();
        ReadOptions jsonOpts = builder.build();
        assertTrue(jsonOpts.isReturningJsonObjects());
        assertFalse(jsonOpts.isReturningJavaObjects());
    }

    @Test
    public void testFloatAndIntegerTypeSwitches() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .floatPointBoth()
                .integerTypeBoth();
        ReadOptions opts = builder.build();

        assertTrue(opts.isFloatingPointBoth());
        assertFalse(opts.isFloatingPointDouble());
        assertFalse(opts.isFloatingPointBigDecimal());

        assertTrue(opts.isIntegerTypeBoth());
        assertFalse(opts.isIntegerTypeLong());
        assertFalse(opts.isIntegerTypeBigInteger());
    }

    @Test
    public void testAllowNanAndInfinityFlag() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .allowNanAndInfinity(true);
        ReadOptions opts = builder.build();
        assertTrue(opts.isAllowNanAndInfinity());

        builder.allowNanAndInfinity(false);
        ReadOptions opts2 = builder.build();
        assertFalse(opts2.isAllowNanAndInfinity());
    }

    @Test
    public void testFailOnUnknownTypeFlag() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .failOnUnknownType(false);
        ReadOptions opts = builder.build();
        assertFalse(opts.isFailOnUnknownType());

        builder.failOnUnknownType(true);
        ReadOptions opts2 = builder.build();
        assertTrue(opts2.isFailOnUnknownType());
    }

    @Test
    public void testCloseStreamFlag() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .closeStream(false);
        ReadOptions opts = builder.build();
        assertFalse(opts.isCloseStream());

        builder.closeStream(true);
        ReadOptions opts2 = builder.build();
        assertTrue(opts2.isCloseStream());
    }

    @Test
    public void testMaxDepthSetting() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .maxDepth(10);
        ReadOptions opts = builder.build();
        assertEquals(10, opts.getMaxDepth());
    }

    @Test
    public void testCustomOptionRemovalViaNullValue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("temp", "value");
        ReadOptions opts = builder.build();
        assertEquals("value", opts.getCustomOption("temp"));

        builder.addCustomOption("temp", null);
        ReadOptions after = builder.build();
        assertNull(after.getCustomOption("temp"));
    }
}
