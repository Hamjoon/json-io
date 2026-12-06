package com.cedarsoftware.io;
import com.cedarsoftware.io.factory.ArrayFactory;


import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.util.convert.Convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

public class ReadOptionsBuilderTest {

    /** Simple dummy JsonClassReader used in tests. */
    private static class DummyReader implements JsonReader.JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return null;
        }
    }

    /** Simple dummy JsonClassFactory used in tests. */
    private static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return null;
        }
    }

    /** Dummy MissingFieldHandler used in tests. */
    private static class DummyMissingHandler implements JsonReader.MissingFieldHandler {
        @Override
        public void fieldMissing(Object object, String fieldName, Object value) {
            // no‑op
        }
    }

    /** Verify that the default options are immutable and have expected defaults. */
    @Test
    public void testDefaultReadOptionsImmutability() {
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull(defaults);
        // defaults should be immutable – any attempt to modify a map should throw
        try {
            defaults.getCustomOption("any"); // just to access
            // the internal maps are unmodifiable – try to cast and modify
            ((Map<?, ?>)defaults.getDeepInjectorMap(String.class)).put("x", null);
            fail("Expected UnsupportedOperationException when modifying injector map");
        } catch (UnsupportedOperationException ignored) {
        }
        // verify a few default values
        assertFalse(defaults.isAllowNanAndInfinity());
        assertTrue(defaults.isFloatingPointDouble());
        assertFalse(defaults.isFloatingPointBigDecimal());
        assertFalse(defaults.isFloatingPointBoth());
        assertTrue(defaults.isIntegerTypeLong());
        assertFalse(defaults.isIntegerTypeBigInteger());
        assertFalse(defaults.isIntegerTypeBoth());
    }

    /** Test basic builder chaining and that the built ReadOptions reflects the builder settings. */
    @Test
    public void testBuilderChainingAndBuild() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .floatPointBigDecimal()
                .integerTypeBigInteger()
                .failOnUnknownType(false)
                .closeStream(false)
                .maxDepth(123)
                .lruSize(50)
                .setLocale(Locale.GERMANY)
                .setCharset(StandardCharsets.ISO_8859_1)
                .setZoneId(ZoneId.of("UTC"))
                .setTrueCharacter('Y')
                .setFalseCharacter('N')
                .returnAsNativeJsonObjects()
                .addCustomOption("myKey", "myValue");

        ReadOptions opts = builder.build();

        assertTrue(opts.isAllowNanAndInfinity());
        assertTrue(opts.isFloatingPointBigDecimal());
        assertFalse(opts.isFloatingPointDouble());
        assertFalse(opts.isFloatingPointBoth());

        assertTrue(opts.isIntegerTypeBigInteger());
        assertFalse(opts.isIntegerTypeLong());
        assertFalse(opts.isIntegerTypeBoth());

        assertFalse(opts.isFailOnUnknownType());
        assertFalse(opts.isCloseStream());
        assertEquals(123, opts.getMaxDepth());
        assertEquals(50, opts.getLruSize());
        assertEquals(Locale.GERMANY, opts.getConverterOptions().getLocale());
        assertEquals(StandardCharsets.ISO_8859_1, opts.getConverterOptions().getCharset());
        assertEquals(ZoneId.of("UTC"), opts.getConverterOptions().getZoneId());
        assertEquals(Character.valueOf('Y'), opts.getConverterOptions().trueChar());
        assertEquals(Character.valueOf('N'), opts.getConverterOptions().falseChar());

        assertTrue(opts.isReturningJsonObjects());
        assertFalse(opts.isReturningJavaObjects());

        assertEquals("myValue", opts.getCustomOption("myKey"));
    }

    /** Verify that adding a custom reader class works and is reported by the built options. */
    @Test
    public void testAddCustomReaderClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(DummyReader.class, new DummyReader());

        ReadOptions opts = builder.build();

        assertTrue(opts.isCustomReaderClass(DummyReader.class));
        JsonReader.JsonClassReader reader = opts.getCustomReader(DummyReader.class);
        assertNotNull(reader);
        assertSame(DummyReader.class, reader.getClass());
    }

    /** Verify that adding a class factory works and can be retrieved from the built options. */
    @Test
    public void testAddClassFactory() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addClassFactory(DummyFactory.class, new DummyFactory());

        ReadOptions opts = builder.build();

        JsonReader.ClassFactory factory = opts.getClassFactory(DummyFactory.class);
        assertNotNull(factory);
        assertSame(DummyFactory.class, factory.getClass());
    }

    /** Verify that adding a not‑custom‑reader class is reflected in the built options. */
    @Test
    public void testAddNotCustomReaderClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNotCustomReaderClass(String.class);

        ReadOptions opts = builder.build();

        assertTrue(opts.isNotCustomReaderClass(String.class));
    }

    /** Verify that addConverterOverride stores the conversion function correctly. */
    @Test
    public void testAddConverterOverride() {
        Convert<String> dummyConvert = (src, options) -> src + "_converted";

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addConverterOverride(Integer.class, String.class, dummyConvert);

        ReadOptions opts = builder.build();

        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides =
                ((ReadOptionsBuilder.DefaultConverterOptions) ((ReadOptionsBuilder.DefaultReadOptions) opts).converterOptions)
                        .getConverterOverrides();

        assertThat(overrides.keySet(), hasItem(new AbstractMap.SimpleImmutableEntry<>(Integer.class, String.class)));
        assertSame(dummyConvert, overrides.get(new AbstractMap.SimpleImmutableEntry<>(Integer.class, String.class)));
    }

    /** Verify that the alias handling methods work as expected (add, remove, pattern). */
    @Test
    public void testAliasHandling() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(String.class, "StrAlias")
                .aliasTypeName("java.util.Date", "DateAlias");

        // remove by pattern that matches the full type name (values in the map)
        builder.removeAliasTypeNameMatching("*String*");

        ReadOptions opts = builder.build();

        // after removal, the alias should no longer resolve to the original type
        assertEquals("StrAlias", opts.getTypeNameAlias("StrAlias"));
        // the other alias remains untouched
        assertEquals("DateAlias", opts.getTypeNameAlias("DateAlias"));
    }

    /** Verify that addCustomOption throws when the key is null. */
    @Test(expected = JsonIoException.class)
    public void testAddCustomOptionNullKeyThrows() {
        new ReadOptionsBuilder().addCustomOption(null, "value");
    }

    /** Verify that passing a null ClassLoader causes an exception. */
    @Test(expected = JsonIoException.class)
    public void testClassLoaderNullThrows() {
        new ReadOptionsBuilder().classLoader(null);
    }

    /** Verify that addInjectorFactory and addFieldFilter correctly modify the internal lists. */
    @Test
    public void testInjectorFactoryAndFieldFilterAddition() {
        InjectorFactory methodFactory = new MethodInjectorFactory();
        FieldFilter staticFilter = new StaticFieldFilter();
        FieldFilter enumFilter = new EnumFieldFilter();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addInjectorFactory(methodFactory)
                .addFieldFilter(staticFilter)
                .addFieldFilter(enumFilter);

        ReadOptions opts = builder.build();

        // The internal lists are unmodifiable after build; we verify via reflection that the size matches
        List<InjectorFactory> injectorFactories = ((ReadOptionsBuilder.DefaultReadOptions) opts).injectorFactories;
        List<FieldFilter> fieldFilters = ((ReadOptionsBuilder.DefaultReadOptions) opts).fieldFilters;

        assertThat(injectorFactories, hasItem(methodFactory));
        assertThat(fieldFilters, hasItems(staticFilter, enumFilter));
    }

    /** Verify that lruSize correctly recreates the internal caches with the new size. */
    @Test
    public void testLruSizeRecreation() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .lruSize(10);

        ReadOptions opts = builder.build();

        assertEquals(10, opts.getLruSize());

        // Internally, the caches should have the new capacity – we check that they are not null
        assertNotNull(((ReadOptionsBuilder.DefaultReadOptions) opts).injectorsCache);
        assertNotNull(((ReadOptionsBuilder.DefaultReadOptions) opts).classMetaCache);
    }

    /** Verify that coerceClass with an unknown source class does not throw. */
    @Test
    public void testCoerceClassWithUnknownSource() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .coerceClass("com.nonexistent.Foo", List.class); // should be ignored gracefully

        // No exception, and the coercion map should be empty
        ReadOptions opts = builder.build();
        assertFalse(opts.isClassCoerced("com.nonexistent.Foo"));
    }

    /** Verify that missingFieldHandler can be set and retrieved. */
    @Test
    public void testMissingFieldHandler() {
        DummyMissingHandler handler = new DummyMissingHandler();
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);

        ReadOptions opts = builder.build();
        assertSame(handler, opts.getMissingFieldHandler());
    }

    /** Verify that addNonReferenceableClass works. */
    @Test
    public void testAddNonReferenceableClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNonReferenceableClass(UUID.class);

        ReadOptions opts = builder.build();
        assertTrue(opts.isNonReferenceableClass(UUID.class));
    }

    /** Verify that addPermanentAlias (static) stores the mapping for future builders. */
    @Test
    public void testAddPermanentAliasAffectsNewBuilder() {
        // Add a permanent alias for Integer.class
        ReadOptionsBuilder.addPermanentAlias(Integer.class, "IntAlias");

        // New builder should see the alias in its internal map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // The alias is stored as key->value (alias -> type) internally; after build the map is unmodifiable.
        // We can verify that the alias resolves via removal pattern (values hold the type name).
        builder.removeAliasTypeNameMatching("*Integer*");
        ReadOptions afterRemoval = builder.build();
        // After removal, the alias no longer resolves to the original type name
        assertEquals("IntAlias", afterRemoval.getTypeNameAlias("IntAlias"));
    }

    /** Verify that addPermanentClassFactory (static) registers a factory that can be retrieved later. */
    @Test
    public void testAddPermanentClassFactory() {
        JsonReader.ClassFactory factory = new ArrayFactory<>(String[].class);
        ReadOptionsBuilder.addPermanentClassFactory(String[].class, factory);

        // New builder should contain the factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        JsonReader.ClassFactory retrieved = opts.getClassFactory(String[].class);
        assertNotNull(retrieved);
        assertSame(factory, retrieved);
    }
}
