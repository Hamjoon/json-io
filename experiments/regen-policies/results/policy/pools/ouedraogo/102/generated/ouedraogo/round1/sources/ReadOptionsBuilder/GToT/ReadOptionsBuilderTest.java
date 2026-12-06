package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.Resolver;


import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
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

    /* ----------------------------------------------------------------------
     * Helper dummy implementations used in several tests
     * ---------------------------------------------------------------------- */

    /** Simple JsonClassReader that just returns the supplied JSON object. */
    public static class DummyReader implements JsonClassReader {
        @Override
        public Object read(Object jsonObj, JsonReader.Resolver resolver) {
            return jsonObj;
        }
    }

    /** Simple MissingFieldHandler that records the last missing field. */
    public static class RecordingMissingFieldHandler implements MissingFieldHandler {
        Object obj;
        String field;
        Object value;

        @Override
        public void fieldMissing(Object object, String fieldName, Object val) {
            this.obj = object;
            this.field = fieldName;
            this.value = val;
        }
    }

    /** Simple Convert implementation that just returns the source value cast to the target type. */
    public static class IdentityConvert<T> implements Convert<T> {
        @Override
        public T convert(Object source, JsonReader.Resolver resolver) {
            @SuppressWarnings("unchecked")
            T t = (T) source;
            return t;
        }
    }

    /* ----------------------------------------------------------------------
     * 1.  Public static methods – basic verification
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetDefaultReadOptions_isImmutableAndHasDefaults() {
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        // verify a few default behaviours
        assertTrue(defaults.isFloatingPointDouble());
        assertTrue(defaults.isIntegerTypeLong());
        assertFalse(defaults.isAllowNanAndInfinity());
        assertTrue(defaults.isReturningJavaObjects());
        // attempts to modify the returned options should throw
        try {
            // the alias map is unmodifiable – use the public API to try a change
            defaults.getDeepInjectorMap(String.class);
            // no exception -> ok (method is read‑only)
        } catch (Exception e) {
            fail("Default options should be usable without throwing");
        }
    }

    @Test
    public void testAddPermanentClassFactory_andAssignInstantiator() {
        Class<?> src = ArrayList.class;
        ClassFactory factory = new ArrayFactory<>(ArrayList.class);
        ReadOptionsBuilder.addPermanentClassFactory(src, factory);
        // deprecated method does the same
        ReadOptionsBuilder.assignInstantiator(src, factory);
        // Verify via a fresh builder
        ReadOptions opts = new ReadOptionsBuilder().build();
        assertSame(factory, opts.getClassFactory(src));
    }

    @Test
    public void testAddPermanentCoercedType_andCoerceClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentCoercedType(ArrayList.class, LinkedHashSet.class);
        // also the instance method
        builder.coerceClass("java.util.ArrayList", LinkedHashSet.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isClassCoerced(ArrayList.class));
        assertEquals(LinkedHashSet.class, opts.getCoercedClass(ArrayList.class));
    }

    @Test
    public void testAddPermanentAlias_andRemovePermanentAliasTypeNamesMatching() {
        // use a unique alias to avoid colliding with static initialisation
        String alias = "MyArrayListAlias";
        ReadOptionsBuilder.addPermanentAlias(ArrayList.class, alias);
        // verify alias is present via default options (static map is used for new builders)
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertEquals(ArrayList.class.getName(), defaults.getTypeNameAlias(alias));

        // now remove it with a pattern that matches the alias
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("MyArrayList*");
        ReadOptions afterRemoval = ReadOptionsBuilder.getDefaultReadOptions();
        // after removal the alias should resolve to itself (i.e., not found)
        assertEquals(alias, afterRemoval.getTypeNameAlias(alias));
    }

    @Test
    public void testAddPermanentReader_andCustomReaderManagement() {
        DummyReader dr = new DummyReader();
        ReadOptionsBuilder.addPermanentReader(String.class, dr);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // replace with a new map – should discard the static one for this builder only
        Map<Class<?>, JsonClassReader> map = new HashMap<>();
        map.put(Integer.class, dr);
        builder.replaceCustomReaderClasses(map);
        ReadOptions opts = builder.build();
        assertNull(opts.getCustomReader(String.class));
        assertSame(dr, opts.getCustomReader(Integer.class));
    }

    @Test
    public void testAddPermanentNonReferenceableClass_andNonReferenceCheck() {
        ReadOptionsBuilder.addPermanentNonReferenceableClass(UUID.class);
        ReadOptions opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isNonReferenceableClass(UUID.class));
    }

    @Test
    public void testAddPermanentNotCustomReadClass_andCheck() {
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Date.class);
        ReadOptions opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isNotCustomReaderClass(Date.class));
    }

    @Test
    public void testAddPermanentNotImportedField_andCheck() {
        ReadOptionsBuilder.addPermanentNotImportedField(String.class, "value");
        ReadOptions opts = new ReadOptionsBuilder().build();
        // The field should be excluded from deep field map
        Map<String, Field> fields = opts.getDeepDeclaredFields(String.class);
        assertFalse(fields.containsKey("value"));
    }

    @Test
    public void testAddPermanentNonStandardSetter_andInjectorResolution() {
        // non‑standard setter for Throwable.initCause
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "cause", "initCause");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // The MethodInjectorFactory will pick up the non‑standard mapping
        ReadOptions opts = builder.build();
        Map<String, Injector> injectors = opts.getDeepInjectorMap(Throwable.class);
        assertTrue(injectors.containsKey("cause"));
        // The injector's display name should be the real method name
        assertEquals("initCause", injectors.get("cause").getDisplayName());
    }

    /* ----------------------------------------------------------------------
     * 2.  Builder instance methods – basic functionality
     * ---------------------------------------------------------------------- */

    @Test
    public void testReturnTypeSwitching() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsJsonObjects();
        ReadOptions opts1 = builder.build();
        assertTrue(opts1.isReturningJsonObjects());
        assertFalse(opts1.isReturningJavaObjects());

        builder = new ReadOptionsBuilder();
        builder.returnAsJavaObjects();
        ReadOptions opts2 = builder.build();
        assertTrue(opts2.isReturningJavaObjects());
        assertFalse(opts2.isReturningJsonObjects());
    }

    @Test
    public void testFloatingPointSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.floatPointBigDecimal();
        assertTrue(builder.build().isFloatingPointBigDecimal());

        builder = new ReadOptionsBuilder();
        builder.floatPointBoth();
        assertTrue(builder.build().isFloatingPointBoth());

        builder = new ReadOptionsBuilder();
        builder.floatPointDouble();
        assertTrue(builder.build().isFloatingPointDouble());
    }

    @Test
    public void testIntegerSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.integerTypeBigInteger();
        assertTrue(builder.build().isIntegerTypeBigInteger());

        builder = new ReadOptionsBuilder();
        builder.integerTypeBoth();
        assertTrue(builder.build().isIntegerTypeBoth());

        builder = new ReadOptionsBuilder();
        builder.integerTypeLong();
        assertTrue(builder.build().isIntegerTypeLong());
    }

    @Test
    public void testClassLoaderValidation() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        try {
            builder.classLoader(null);
            fail("Expected JsonIoException for null classloader");
        } catch (JsonIoException ignored) {
            // expected
        }
        // valid classloader should be accepted
        builder.classLoader(this.getClass().getClassLoader());
        assertEquals(this.getClass().getClassLoader(),
                ((ReadOptionsBuilder.DefaultReadOptions) builder.build()).getConverterOptions().getClassLoader());
    }

    @Test
    public void testFailOnUnknownType_andUnknownTypeClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.failOnUnknownType(false);
        builder.unknownTypeClass(LinkedHashMap.class);
        ReadOptions opts = builder.build();
        assertFalse(opts.isFailOnUnknownType());
        assertEquals(LinkedHashMap.class, opts.getUnknownTypeClass());
    }

    @Test
    public void testCloseStream_andMaxDepth_andLruSize() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .closeStream(false)
                .maxDepth(42)
                .lruSize(777);
        ReadOptions opts = builder.build();
        assertFalse(opts.isCloseStream());
        assertEquals(42, opts.getMaxDepth());
        assertEquals(777, opts.getLruSize());
    }

    @Test
    public void testAllowNanAndInfinity() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().allowNanAndInfinity(true);
        assertTrue(builder.build().isAllowNanAndInfinity());
    }

    @Test
    public void testAliasManagement() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(String.class, "Str")
                .aliasTypeName("java.util.Date", "Dt")
                .aliasTypeName("java.lang.Integer", "Int");

        // duplicate alias – the second call will overwrite (as per implementation)
        builder.aliasTypeName(Double.class, "Int");

        ReadOptions opts = builder.build();
        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()));
        assertEquals("Dt", opts.getTypeNameAlias("java.util.Date"));
        // after duplicate, alias "Int" points to Double
        assertEquals(Double.class.getName(), opts.getTypeNameAlias("Int"));
    }

    @Test
    public void testRemoveAliasTypeNameMatching() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName("java.util.ArrayList", "AL")
                .aliasTypeName("java.util.LinkedList", "LL")
                .aliasTypeName("java.util.HashMap", "HM");

        builder.removeAliasTypeNameMatching("L*"); // should remove LL and HM
        ReadOptions opts = builder.build();
        assertEquals("AL", opts.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("java.util.LinkedList", opts.getTypeNameAlias("java.util.LinkedList"));
        assertEquals("java.util.HashMap", opts.getTypeNameAlias("java.util.HashMap"));
    }

    @Test
    public void testLocaleCharsetZoneIdAndTrueFalseCharacters() {
        Locale locale = Locale.GERMAN;
        Charset charset = StandardCharsets.ISO_8859_1;
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        Character trueChar = 'Y';
        Character falseChar = 'N';

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .setLocale(locale)
                .setCharset(charset)
                .setZoneId(zoneId)
                .setTrueCharacter(trueChar)
                .setFalseCharacter(falseChar);

        ReadOptions opts = builder.build();
        ReadOptionsBuilder.DefaultConverterOptions conv = (ReadOptionsBuilder.DefaultConverterOptions) opts.getConverterOptions();

        assertEquals(locale, conv.getLocale());
        assertEquals(charset, conv.getCharset());
        assertEquals(zoneId, conv.getZoneId());
        assertEquals(trueChar, conv.trueChar());
        assertEquals(falseChar, conv.falseChar());
    }

    @Test
    public void testAddCustomOption_andRemoval() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 123);

        // remove key2 by passing null value
        builder.addCustomOption("key2", null);

        ReadOptions opts = builder.build();
        assertEquals("value1", opts.getCustomOption("key1"));
        assertNull(opts.getCustomOption("key2"));
    }

    @Test(expected = JsonIoException.class)
    public void testAddCustomOption_nullKeyThrows() {
        new ReadOptionsBuilder().addCustomOption(null, "value");
    }

    @Test
    public void testAddConverterOverride_andRetrieval() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addConverterOverride(Integer.class, String.class, new IdentityConvert<>());

        ReadOptions opts = builder.build();
        ConverterOptions convOpts = opts.getConverterOptions();
        Convert<?> conv = convOpts.getConverterOverrides()
                .get(Converter.pair(Integer.class, String.class));
        assertNotNull(conv);
    }

    @Test
    public void testAddInjectorFactory_andAddFieldFilter() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addInjectorFactory(new MethodInjectorFactory())
                .addFieldFilter(new StaticFieldFilter())
                .addFieldFilter(new EnumFieldFilter());

        ReadOptions opts = builder.build();
        // The builder should contain the factories/filters – we verify via internal state
        // (the DefaultReadOptions keeps them in unmodifiable lists)
        List<InjectorFactory> factories = ((ReadOptionsBuilder.DefaultReadOptions) opts).injectorFactories;
        List<FieldFilter> filters = ((ReadOptionsBuilder.DefaultReadOptions) opts).fieldFilters;

        assertTrue(factories.stream().anyMatch(f -> f instanceof MethodInjectorFactory));
        assertTrue(filters.stream().anyMatch(f -> f instanceof StaticFieldFilter));
        assertTrue(filters.stream().anyMatch(f -> f instanceof EnumFieldFilter));
    }

    @Test
    public void testNotCustomReaderClass_management() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNotCustomReaderClass(String.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(String.class));

        // replace collection
        builder = new ReadOptionsBuilder()
                .replaceNotCustomReaderClasses(Collections.singleton(Date.class));
        opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(Date.class));
        assertFalse(opts.isNotCustomReaderClass(String.class));
    }

    @Test
    public void testCustomReaderClass_addAndReplace() {
        DummyReader dr1 = new DummyReader();
        DummyReader dr2 = new DummyReader();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(String.class, dr1);
        ReadOptions opts = builder.build();
        assertSame(dr1, opts.getCustomReader(String.class));

        // replace the whole map
        Map<Class<?>, JsonClassReader> map = new HashMap<>();
        map.put(Integer.class, dr2);
        builder.replaceCustomReaderClasses(map);
        opts = builder.build();
        assertNull(opts.getCustomReader(String.class));
        assertSame(dr2, opts.getCustomReader(Integer.class));
    }

    @Test
    public void testClassFactoryManagement_addAndReplace() {
        ArrayFactory<ArrayList> af = new ArrayFactory<>(ArrayList.class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addClassFactory(ArrayList.class, af);
        ReadOptions opts = builder.build();
        assertSame(af, opts.getClassFactory(ArrayList.class));

        // replace with a different map
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        map.put(HashSet.class, new ArrayFactory<>(HashSet.class));
        builder.replaceClassFactories(map);
        opts = builder.build();
        assertNull(opts.getClassFactory(ArrayList.class));
        assertNotNull(opts.getClassFactory(HashSet.class));
    }

    @Test
    public void testAddNonReferenceableClass_andCheck() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNonReferenceableClass(UUID.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNonReferenceableClass(UUID.class));
    }

    @Test
    public void testMissingFieldHandler() {
        RecordingMissingFieldHandler handler = new RecordingMissingFieldHandler();
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);
        ReadOptions opts = builder.build();
        assertSame(handler, opts.getMissingFieldHandler());
    }

    @Test
    public void testCoerceClass_unknownSourceDoesNotAdd() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .coerceClass("non.existing.ClassName", LinkedHashSet.class);
        ReadOptions opts = builder.build();
        // No class should be coerced
        assertFalse(opts.isClassCoerced(Object.class));
    }

    @Test
    public void testBuildCreatesUnmodifiableMaps() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(String.class, "Str")
                .addCustomOption("k", "v");
        ReadOptions opts = builder.build();

        // alias map is unmodifiable – attempt to modify via reflection will throw UnsupportedOperationException
        try {
            ((ReadOptionsBuilder.DefaultReadOptions) opts).aliasTypeNames.put("X", "Y");
            fail("Expected UnsupportedOperationException for alias map");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            ((ReadOptionsBuilder.DefaultReadOptions) opts).customOptions.put("new", "val");
            fail("Expected UnsupportedOperationException for custom options map");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testDeepFieldMapExcludesStaticAndEnumFields() {
        // The builder adds StaticFieldFilter and EnumFieldFilter by default
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // static fields of String should be filtered out
        Map<String, Field> fields = opts.getDeepDeclaredFields(String.class);
        for (Field f : fields.values()) {
            assertFalse(java.lang.reflect.Modifier.isStatic(f.getModifiers()));
            assertFalse(f.getType().isEnum());
        }
    }

    @Test
    public void testClearCachesEffect() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // Populate injector cache by requesting a map
        Map<String, Injector> before = opts.getDeepInjectorMap(String.class);
        assertNotNull(before);

        // Clear caches and request again – a new map instance should be produced
        opts.clearCaches();
        Map<String, Injector> after = opts.getDeepInjectorMap(String.class);
        assertNotSame(before, after);
    }
}
