package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    /* ----------------------------------------------------------------------
     * Helper classes used in the tests
     * ---------------------------------------------------------------------- */
    /** Minimal JsonReader.ClassFactory implementation for testing */
    public static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return new DummyInstance(c);
        }

        @Override
        public boolean isObjectFinal() {
            return false;
        }

        @Override
        public void gatherRemainingValues(Resolver resolver, JsonObject jObj, List<Object> arguments, Set<String> excludedFields) {
            // no‑op
        }
    }

    /** Simple holder so we can identify the class that was instantiated */
    public static class DummyInstance {
        private final Class<?> type;
        public DummyInstance(Class<?> type) { this.type = type; }
        public Class<?> getType() { return type; }
    }

    /** Minimal JsonReader.JsonClassReader implementation for testing */
    public static class DummyReader implements JsonReader.JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return jsonObj;
        }
    }

    /** Simple Convert implementation that just returns the supplied value */
    public static class IdentityConvert implements Convert<Object> {
        @Override
        public Object convert(Object source) {
            return source;
        }
    }

    /* ----------------------------------------------------------------------
     * 1.  Verify that the static “default” options are available and immutable
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDefaultReadOptionsIsImmutable() {
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull(defaults);
        // The default options should be immutable – attempting to change a setting via the
        // returned ReadOptions instance is not possible because the interface exposes no mutators.
        // We verify that the object is indeed an instance of the internal unmodifiable wrapper.
        assertTrue(defaults instanceof ReadOptionsBuilder.DefaultReadOptions);
        // The default return type is JAVA_OBJECTS
        assertTrue(defaults.isReturningJavaObjects());
    }

    /* ----------------------------------------------------------------------
     * 2.  Test the no‑arg constructor – it must initialise with the permanent
     *     aliases, factories, etc.  We'll add a custom alias and verify that it
     *     appears in the built ReadOptions.
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorAndAliasMethods() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // add a new alias for java.util.ArrayList
        builder.aliasTypeName(ArrayList.class, "AList");

        ReadOptions opts = builder.build();
        assertEquals("AList", opts.getTypeNameAlias(ArrayList.class.getName()));
    }

    /* ----------------------------------------------------------------------
     * 3.  Copy‑constructor – ensure a full copy of an existing ReadOptions works.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCopyConstructorCopiesAllSettings() {
        ReadOptionsBuilder original = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .floatPointBigDecimal()
                .integerTypeBigInteger()
                .allowNanAndInfinity(true)
                .maxDepth(42)
                .lruSize(777)
                .setLocale(Locale.CANADA)
                .setCharset(StandardCharsets.ISO_8859_1)
                .setZoneId(ZoneId.of("UTC"))
                .setTrueCharacter('Y')
                .setFalseCharacter('N')
                .addCustomOption("myKey", "myValue")
                .aliasTypeName(String.class, "Str");

        ReadOptionsBuilder copy = new ReadOptionsBuilder(original.build());

        ReadOptions copyOpts = copy.build();

        // verify a handful of settings – the rest are covered by other tests
        assertTrue(copyOpts.isFloatingPointBigDecimal());
        assertTrue(copyOpts.isIntegerTypeBigInteger());
        assertTrue(copyOpts.isAllowNanAndInfinity());
        assertEquals(42, copyOpts.getMaxDepth());
        assertEquals(777, copyOpts.getLruSize());
        assertEquals(Locale.CANADA, copyOpts.getConverterOptions().getLocale());
        assertEquals(StandardCharsets.ISO_8859_1, copyOpts.getConverterOptions().getCharset());
        assertEquals(ZoneId.of("UTC"), copyOpts.getConverterOptions().getZoneId());
        assertEquals(Character.valueOf('Y'), copyOpts.getConverterOptions().trueChar());
        assertEquals(Character.valueOf('N'), copyOpts.getConverterOptions().falseChar());
        assertEquals("myValue", copyOpts.getCustomOption("myKey"));
        assertEquals("Str", copyOpts.getTypeNameAlias(String.class.getName()));
    }

    /* ----------------------------------------------------------------------
     * 4.  addInjectorFactory – we use the provided MethodInjectorFactory.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddInjectorFactory() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory factory = new MethodInjectorFactory();
        builder.addInjectorFactory(factory);
        // Build and ensure the injector factory list contains our factory
        ReadOptions opts = builder.build();
        // The internal DefaultReadOptions holds the list; we can reach it via reflection
        assertTrue(((ReadOptionsBuilder.DefaultReadOptions) opts).injectorFactories.contains(factory));
    }

    /* ----------------------------------------------------------------------
     * 5.  addFieldFilter – add a custom filter and verify it is stored.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddFieldFilter() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter = field -> field.getName().startsWith("ignore");
        builder.addFieldFilter(filter);
        ReadOptions opts = builder.build();
        assertTrue(((ReadOptionsBuilder.DefaultReadOptions) opts).fieldFilters.contains(filter));
    }

    /* ----------------------------------------------------------------------
     * 6.  addNotCustomReaderClass and replaceNotCustomReaderClasses
     * ---------------------------------------------------------------------- */
    @Test
    public void testNotCustomReaderClassManagement() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNotCustomReaderClass(String.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(String.class));

        // replace the whole collection
        List<Class<?>> newList = Collections.singletonList(Integer.class);
        builder.replaceNotCustomReaderClasses(newList);
        opts = builder.build();
        assertFalse(opts.isNotCustomReaderClass(String.class));
        assertTrue(opts.isNotCustomReaderClass(Integer.class));
    }

    /* ----------------------------------------------------------------------
     * 7.  addConverterOverride – verify that the conversion pair is stored.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddConverterOverride() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addConverterOverride(Integer.class, String.class, new IdentityConvert());
        ReadOptions opts = builder.build();

        ConverterOptions convOpts = opts.getConverterOptions();
        Converter.ConversionPair pair = Converter.pair(Integer.class, String.class);
        assertNotNull(convOpts.getConverterOverrides().get(pair));
    }

    /* ----------------------------------------------------------------------
     * 8.  replaceCustomReaderClasses, addCustomReaderClass
     * ---------------------------------------------------------------------- */
    @Test
    public void testCustomReaderManagement() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        DummyReader dr = new DummyReader();
        builder.addCustomReaderClass(String.class, dr);

        ReadOptions opts = builder.build();
        assertEquals(dr, ((ReadOptionsBuilder.DefaultReadOptions) opts).customReaderClasses.get(String.class));

        // replace with a new map (empty) – the previous entry should disappear
        builder.replaceCustomReaderClasses(Collections.emptyMap());
        opts = builder.build();
        assertNull(((ReadOptionsBuilder.DefaultReadOptions) opts).customReaderClasses.get(String.class));
    }

    /* ----------------------------------------------------------------------
     * 9.  replaceClassFactories / addClassFactory
     * ---------------------------------------------------------------------- */
    @Test
    public void testClassFactoryManagement() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        DummyFactory factory = new DummyFactory();
        builder.addClassFactory(List.class, factory);
        ReadOptions opts = builder.build();
        assertEquals(factory, ((ReadOptionsBuilder.DefaultReadOptions) opts).classFactoryMap.get(List.class));

        // replace with an empty map – previous mapping disappears
        builder.replaceClassFactories(Collections.emptyMap());
        opts = builder.build();
        assertNull(((ReadOptionsBuilder.DefaultReadOptions) opts).classFactoryMap.get(List.class));
    }

    /* ----------------------------------------------------------------------
     * 10.  Return type configuration
     * ---------------------------------------------------------------------- */
    @Test
    public void testReturnTypeConfiguration() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsJsonObjects();
        assertTrue(builder.build().isReturningJsonObjects());
        assertFalse(builder.build().isReturningJavaObjects());

        builder.returnAsJavaObjects();
        assertTrue(builder.build().isReturningJavaObjects());
        assertFalse(builder.build().isReturningJsonObjects());
    }

    /* ----------------------------------------------------------------------
     * 11.  Floating‑point and integer type configuration
     * ---------------------------------------------------------------------- */
    @Test
    public void testNumberTypeConfiguration() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        builder.floatPointBigDecimal();
        assertTrue(builder.build().isFloatingPointBigDecimal());

        builder.floatPointBoth();
        assertTrue(builder.build().isFloatingPointBoth());

        builder.integerTypeBigInteger();
        assertTrue(builder.build().isIntegerTypeBigInteger());

        builder.integerTypeBoth();
        assertTrue(builder.build().isIntegerTypeBoth());
    }

    /* ----------------------------------------------------------------------
     * 12.  classLoader – null argument must throw JsonIoException
     * ---------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testClassLoaderNullThrows() {
        new ReadOptionsBuilder().classLoader(null);
    }

    /* ----------------------------------------------------------------------
     * 13.  failOnUnknownType, unknownTypeClass, closeStream, maxDepth,
     *     lruSize, allowNanAndInfinity – basic setters/getters
     * ---------------------------------------------------------------------- */
    @Test
    public void testVariousSimpleSetters() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .unknownTypeClass(HashMap.class)
                .closeStream(false)
                .maxDepth(123)
                .lruSize(456)
                .allowNanAndInfinity(true);

        ReadOptions opts = builder.build();

        assertFalse(opts.isFailOnUnknownType());
        assertEquals(HashMap.class, opts.getUnknownTypeClass());
        assertFalse(opts.isCloseStream());
        assertEquals(123, opts.getMaxDepth());
        assertEquals(456, opts.getLruSize());
        assertTrue(opts.isAllowNanAndInfinity());
    }

    /* ----------------------------------------------------------------------
     * 14.  alias handling – add, remove, wildcard matching
     * ---------------------------------------------------------------------- */
    @Test
    public void testAliasManagement() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        builder.aliasTypeName("java.util.HashMap", "HMap");
        assertEquals("HMap", builder.build().getTypeNameAlias("java.util.HashMap"));

        // add a second alias that collides – the warning is logged but the map still stores the first
        builder.aliasTypeName("java.util.Hashtable", "HMap");
        // the earlier alias should still be present
        assertEquals("HMap", builder.build().getTypeNameAlias("java.util.HashMap"));

        // remove by wildcard
        builder.removeAliasTypeNameMatching("java.util.H*");
        assertNull(builder.build().getTypeNameAlias("java.util.HashMap"));
        assertNull(builder.build().getTypeNameAlias("java.util.Hashtable"));
    }

    /* ----------------------------------------------------------------------
     * 15.  Locale / Charset / ZoneId / true/false character setters
     * ---------------------------------------------------------------------- */
    @Test
    public void testConversionOptionSetters() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .setLocale(Locale.JAPAN)
                .setCharset(StandardCharsets.US_ASCII)
                .setZoneId(ZoneId.of("Europe/Paris"))
                .setTrueCharacter('T')
                .setFalseCharacter('F');

        ReadOptions opts = builder.build();
        ConverterOptions conv = opts.getConverterOptions();

        assertEquals(Locale.JAPAN, conv.getLocale());
        assertEquals(StandardCharsets.US_ASCII, conv.getCharset());
        assertEquals(ZoneId.of("Europe/Paris"), conv.getZoneId());
        assertEquals(Character.valueOf('T'), conv.trueChar());
        assertEquals(Character.valueOf('F'), conv.falseChar());
    }

    /* ----------------------------------------------------------------------
     * 16.  addCustomOption – null key must throw, null value removes entry
     * ---------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testAddCustomOptionNullKeyThrows() {
        new ReadOptionsBuilder().addCustomOption(null, "value");
    }

    @Test
    public void testAddCustomOptionNullValueRemovesKey() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 42);
        // remove key2
        builder.addCustomOption("key2", null);
        ReadOptions opts = builder.build();
        assertEquals("value1", opts.getCustomOption("key1"));
        assertNull(opts.getCustomOption("key2"));
    }

    /* ----------------------------------------------------------------------
     * 17.  Static permanent registration methods – verify that they affect
     *     subsequently built ReadOptions instances.
     * ---------------------------------------------------------------------- */
    @Test
    public void testStaticPermanentRegistrations() {
        // 1) Permanent class factory
        DummyFactory permanentFactory = new DummyFactory();
        ReadOptionsBuilder.addPermanentClassFactory(String.class, permanentFactory);
        ReadOptions opts = new ReadOptionsBuilder().build();
        assertEquals(permanentFactory, ((ReadOptionsBuilder.DefaultReadOptions) opts).classFactoryMap.get(String.class));

        // 2) Permanent alias
        ReadOptionsBuilder.addPermanentAlias(Integer.class, "IntAlias");
        opts = new ReadOptionsBuilder().build();
        assertEquals("IntAlias", opts.getTypeNameAlias(Integer.class.getName()));

        // 3) Permanent coerced type
        ReadOptionsBuilder.addPermanentCoercedType(ArrayList.class, LinkedHashSet.class);
        opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isClassCoerced(ArrayList.class));
        assertEquals(LinkedHashSet.class, opts.getCoercedClass(ArrayList.class));

        // 4) Permanent custom reader
        DummyReader permanentReader = new DummyReader();
        ReadOptionsBuilder.addPermanentReader(Date.class, permanentReader);
        opts = new ReadOptionsBuilder().build();
        assertEquals(permanentReader, ((ReadOptionsBuilder.DefaultReadOptions) opts).customReaderClasses.get(Date.class));

        // 5) Permanent non‑referenceable class
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Boolean.class);
        opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isNonReferenceableClass(Boolean.class));

        // 6) Permanent not‑custom‑read class
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Set.class);
        opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isNotCustomReaderClass(Set.class));

        // 7) Permanent not‑imported field (verify via reflection of internal map)
        ReadOptionsBuilder.addPermanentNotImportedField(String.class, "value");
        opts = new ReadOptionsBuilder().build();
        // internal map is private; we check that the map contains the entry via reflection
        try {
            java.lang.reflect.Field f = ReadOptionsBuilder.DefaultReadOptions.class.getDeclaredField("fieldsNotImported");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) f.get(((ReadOptionsBuilder.DefaultReadOptions) opts));
            assertTrue(map.get(String.class).contains("value"));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // 8) Permanent non‑standard setter
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "cause", "initCause");
        opts = new ReadOptionsBuilder().build();
        try {
            java.lang.reflect.Field f = ReadOptionsBuilder.DefaultReadOptions.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) f.get(null);
            assertEquals("initCause", map.get(Throwable.class).get("cause"));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     * 18.  coerceClass – uses class loader; verify successful coercion and
     *     graceful handling of unknown class name.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCoerceClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.coerceClass(ArrayList.class.getName(), LinkedHashSet.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isClassCoerced(ArrayList.class));
        assertEquals(LinkedHashSet.class, opts.getCoercedClass(ArrayList.class));

        // unknown class name – should be ignored (no exception)
        builder.coerceClass("com.unknown.DoesNotExist", String.class);
        // no change to existing map
        assertTrue(opts.isClassCoerced(ArrayList.class));
    }

    /* ----------------------------------------------------------------------
     * 19.  missingFieldHandler – ensure the handler is stored
     * ---------------------------------------------------------------------- */
    @Test
    public void testMissingFieldHandler() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.MissingFieldHandler handler = (obj, field, value) -> { /* no‑op */ };
        builder.missingFieldHandler(handler);
        ReadOptions opts = builder.build();
        assertEquals(handler, opts.getMissingFieldHandler());
    }

    /* ----------------------------------------------------------------------
     * 20.  addNonReferenceableClass – instance method (non‑static)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddNonReferenceableClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNonReferenceableClass(StringBuilder.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNonReferenceableClass(StringBuilder.class));
    }

    /* ----------------------------------------------------------------------
     * 21.  Build clears caches – after building, the injector cache should be empty.
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildClearsCaches() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Force creation of injector cache by requesting deep injector map for a simple class
        builder.build().getDeepInjectorMap(String.class);
        // Build again – caches must be cleared
        ReadOptions opts = builder.build();
        // The internal injectorsCache should be empty
        try {
            java.lang.reflect.Field f = ReadOptionsBuilder.DefaultReadOptions.class.getDeclaredField("injectorsCache");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, Injector>> cache = (Map<Class<?>, Map<String, Injector>>) f.get(((ReadOptionsBuilder.DefaultReadOptions) opts));
            assertTrue(cache.isEmpty());
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     * 22.  Deprecated method returnAsNativeJsonObjects – behaves same as
     *     returnAsJsonObjects.
     * ---------------------------------------------------------------------- */
    @Test
    public void testDeprecatedReturnAsNativeJsonObjects() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects();
        assertTrue(builder.build().isReturningJsonObjects());
    }
}
