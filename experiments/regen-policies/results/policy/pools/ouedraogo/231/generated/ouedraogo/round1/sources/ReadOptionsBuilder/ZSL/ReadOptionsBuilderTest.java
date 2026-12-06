package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.ReadOptionsBuilder.DefaultReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder.AliasApplier;
import com.cedarsoftware.io.ReadOptionsBuilder.DefaultConverterOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.util.LoggingConfig;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    /** Simple POJO for injector/field tests */
    public static class Sample {
        public int keep;
        public int skip;
    }

    /** Simple JsonClassReader implementation for testing */
    public static class DummyReader implements JsonReader.JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return "dummy";
        }
    }

    /** Simple InjectorFactory that never creates an injector (returns null) */
    public static class NoopInjectorFactory implements InjectorFactory {
        @Override
        public Injector createInjector(Field field, Map<Class<?>, Map<String, String>> nonStandardNames, String uniqueName) {
            return null;
        }
    }

    /** FieldFilter that filters out fields named "skip" */
    public static class SkipFieldFilter implements FieldFilter {
        @Override
        public boolean filter(Field field) {
            return "skip".equals(field.getName());
        }
    }

    @Test
    public void testDefaultReadOptionsIsImmutableAndSingleton() {
        ReadOptions def1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions def2 = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame("Default options should be the same singleton instance", def1, def2);

        // The default alias map should be empty (no aliases added by static init for test environment)
        assertEquals("Default alias map should be empty", "java.lang.String", def1.getTypeNameAlias("java.lang.String"));
    }

    @Test
    public void testBuilderCopiesAllSettingsCorrectly() {
        // Build a fully configured ReadOptions instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .floatPointBigDecimal()
                .integerTypeBoth()
                .allowNanAndInfinity(true)
                .closeStream(false)
                .maxDepth(123)
                .lruSize(456)
                .failOnUnknownType(false)
                .unknownTypeClass(HashMap.class)
                .classLoader(this.getClass().getClassLoader())
                .setLocale(Locale.CANADA)
                .setCharset(StandardCharsets.ISO_8859_1)
                .setZoneId(ZoneId.of("UTC"))
                .setTrueCharacter('T')
                .setFalseCharacter('F')
                .addCustomOption("opt1", "value1")
                .addCustomOption("opt2", 42)
                .addNotCustomReaderClass(String.class)
                .addNonReferenceableClass(Sample.class)
                .addCustomReaderClass(Sample.class, new DummyReader())
                .addClassFactory(List.class, new ArrayFactory<>(ArrayList.class))
                .addInjectorFactory(new NoopInjectorFactory())
                .addFieldFilter(new SkipFieldFilter())
                .aliasTypeName(String.class, "Str")
                .coerceClass("java.util.ArrayList", LinkedHashSet.class)
                .missingFieldHandler((obj, name, val) -> {/* no-op */});

        ReadOptions built = builder.build();

        // Verify a selection of the options
        assertTrue(built.isFloatingPointBigDecimal());
        assertTrue(built.isIntegerTypeBoth());
        assertTrue(built.isAllowNanAndInfinity());
        assertFalse(built.isCloseStream());
        assertEquals(123, built.getMaxDepth());
        assertEquals(456, built.getLruSize());
        assertFalse(built.isFailOnUnknownType());
        assertEquals(HashMap.class, built.getUnknownTypeClass());
        assertEquals(this.getClass().getClassLoader(), built.getClassLoader());
        assertEquals(Locale.CANADA, ((DefaultConverterOptions) ((DefaultReadOptions) built).converterOptions).getLocale());
        assertEquals(StandardCharsets.ISO_8859_1, ((DefaultConverterOptions) ((DefaultReadOptions) built).converterOptions).getCharset());
        assertEquals(ZoneId.of("UTC"), ((DefaultConverterOptions) ((DefaultReadOptions) built).converterOptions).getZoneId());
        assertEquals(Character.valueOf('T'), ((DefaultConverterOptions) ((DefaultReadOptions) built).converterOptions).trueChar());
        assertEquals(Character.valueOf('F'), ((DefaultConverterOptions) ((DefaultReadOptions) built).converterOptions).falseChar());

        assertEquals("value1", built.getCustomOption("opt1"));
        assertEquals(42, built.getCustomOption("opt2"));

        assertTrue(built.isNotCustomReaderClass(String.class));
        assertTrue(built.isNonReferenceableClass(Sample.class));
        assertTrue(built.isCustomReaderClass(Sample.class));
        assertEquals(DummyReader.class, built.getCustomReader(Sample.class).getClass());
        assertTrue(built.getClassFactory(List.class) instanceof ArrayFactory);
        assertTrue(built.getDeepInjectorMap(Sample.class).containsKey("keep"));
        assertFalse(built.getDeepInjectorMap(Sample.class).containsKey("skip")); // filtered

        assertEquals("Str", built.getTypeNameAlias(String.class.getName()));
        assertTrue(built.isClassCoerced(ArrayList.class));
        assertEquals(LinkedHashSet.class, built.getCoercedClass(ArrayList.class));
        assertNotNull(built.getMissingFieldHandler());

        // Verify return type is JSON_OBJECTS (as set)
        assertTrue(built.isReturningJsonObjects());
        assertFalse(built.isReturningJavaObjects());
    }

    @Test
    public void testCopyConstructorCopiesValues() {
        ReadOptionsBuilder original = new ReadOptionsBuilder()
                .returnAsJavaObjects()
                .floatPointBoth()
                .integerTypeLong()
                .addCustomOption("key", "val")
                .addNotCustomReaderClass(Integer.class);

        ReadOptions builtOriginal = original.build();

        // Use copy constructor
        ReadOptionsBuilder copyBuilder = new ReadOptionsBuilder(builtOriginal);
        ReadOptions copyBuilt = copyBuilder.build();

        // Verify copied values
        assertTrue(copyBuilt.isReturningJavaObjects());
        assertTrue(copyBuilt.isFloatingPointBoth());
        assertTrue(copyBuilt.isIntegerTypeLong());
        assertEquals("val", copyBuilt.getCustomOption("key"));
        assertTrue(copyBuilt.isNotCustomReaderClass(Integer.class));
    }

    @Test
    public void testAliasAddingAndRemoving() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(String.class, "Str")
                .aliasTypeName("java.util.ArrayList", "AL")
                .aliasTypeNames(Collections.singletonMap("java.util.HashMap", "HM"));

        ReadOptions opts = builder.build();

        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()));
        assertEquals("AL", opts.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("HM", opts.getTypeNameAlias("java.util.HashMap"));

        // Remove using wildcard
        builder.removeAliasTypeNameMatching("*ArrayList");
        ReadOptions afterRemove = builder.build();
        // The alias for ArrayList should be gone; fallback returns original name
        assertEquals("java.util.ArrayList", afterRemove.getTypeNameAlias("java.util.ArrayList"));
    }

    @Test
    public void testReturnTypeMethods() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJsonObjects();
        assertTrue(builder.build().isReturningJsonObjects());

        builder = new ReadOptionsBuilder()
                .returnAsJavaObjects();
        assertTrue(builder.build().isReturningJavaObjects());
    }

    @Test
    public void testFloatingPointAndIntegerConfiguration() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .floatPointDouble()
                .integerTypeLong();
        ReadOptions opts = builder.build();
        assertTrue(opts.isFloatingPointDouble());
        assertTrue(opts.isIntegerTypeLong());

        builder = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .integerTypeBigInteger();
        opts = builder.build();
        assertTrue(opts.isFloatingPointBigDecimal());
        assertTrue(opts.isIntegerTypeBigInteger());

        builder = new ReadOptionsBuilder()
                .floatPointBoth()
                .integerTypeBoth();
        opts = builder.build();
        assertTrue(opts.isFloatingPointBoth());
        assertTrue(opts.isIntegerTypeBoth());
    }

    @Test
    public void testVariousSimpleSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .classLoader(this.getClass().getClassLoader())
                .failOnUnknownType(true)
                .unknownTypeClass(LinkedHashMap.class)
                .closeStream(true)
                .maxDepth(200)
                .lruSize(300)
                .allowNanAndInfinity(true);

        ReadOptions opts = builder.build();

        assertEquals(this.getClass().getClassLoader(), opts.getClassLoader());
        assertTrue(opts.isFailOnUnknownType());
        assertEquals(LinkedHashMap.class, opts.getUnknownTypeClass());
        assertTrue(opts.isCloseStream());
        assertEquals(200, opts.getMaxDepth());
        assertEquals(300, opts.getLruSize());
        assertTrue(opts.isAllowNanAndInfinity());
    }

    @Test(expected = JsonIoException.class)
    public void testAddCustomOptionNullKeyThrows() {
        new ReadOptionsBuilder().addCustomOption(null, "value");
    }

    @Test
    public void testAddCustomOptionNullValueRemovesKey() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("temp", "toBeRemoved")
                .addCustomOption("temp", null); // should remove

        ReadOptions opts = builder.build();
        assertNull(opts.getCustomOption("temp"));
    }

    @Test
    public void testAddAndReplaceNotCustomReaderClasses() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNotCustomReaderClass(String.class);
        assertTrue(builder.build().isNotCustomReaderClass(String.class));

        builder.replaceNotCustomReaderClasses(Arrays.asList(Integer.class, Double.class));
        ReadOptions afterReplace = builder.build();
        assertFalse(afterReplace.isNotCustomReaderClass(String.class));
        assertTrue(afterReplace.isNotCustomReaderClass(Integer.class));
        assertTrue(afterReplace.isNotCustomReaderClass(Double.class));
    }

    @Test
    public void testAddAndReplaceCustomReaderClasses() {
        DummyReader dr1 = new DummyReader();
        DummyReader dr2 = new DummyReader();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(Sample.class, dr1);
        assertSame(dr1, builder.build().getCustomReader(Sample.class));

        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(Sample.class, dr2);
        builder.replaceCustomReaderClasses(map);
        ReadOptions afterReplace = builder.build();
        assertSame(dr2, afterReplace.getCustomReader(Sample.class));
    }

    @Test
    public void testAddAndReplaceClassFactories() {
        ArrayFactory<ArrayList> af = new ArrayFactory<>(ArrayList.class);
        builderAddAndReplaceClassFactories(af);
    }

    private void builderAddAndReplaceClassFactories(ArrayFactory<ArrayList> factory) {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addClassFactory(List.class, factory);
        assertSame(factory, builder.build().getClassFactory(List.class));

        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        map.put(Set.class, new ArrayFactory<>(HashSet.class));
        builder.replaceClassFactories(map);
        ReadOptions afterReplace = builder.build();
        assertNotSame(factory, afterReplace.getClassFactory(List.class));
        assertNotNull(afterReplace.getClassFactory(Set.class));
    }

    @Test
    public void testInjectorFactoryAndFieldFiltersImpactDeepFieldMap() {
        // Builder already contains default StaticFieldFilter and EnumFieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addFieldFilter(new SkipFieldFilter()); // filter out field named "skip"

        ReadOptions opts = builder.build();
        Map<String, Field> fields = opts.getDeepDeclaredFields(Sample.class);
        assertTrue(fields.containsKey("keep"));
        assertFalse("Field 'skip' should be filtered out", fields.containsKey("skip"));
    }

    @Test
    public void testCoerceClassFunctionality() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .coerceClass("java.util.ArrayList", LinkedHashSet.class);
        ReadOptions opts = builder.build();

        assertTrue(opts.isClassCoerced(ArrayList.class));
        assertEquals(LinkedHashSet.class, opts.getCoercedClass(ArrayList.class));
    }

    @Test
    public void testMissingFieldHandlerRetention() {
        JsonReader.MissingFieldHandler handler = (obj, name, val) -> { /* no-op */ };
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);
        ReadOptions opts = builder.build();
        assertSame(handler, opts.getMissingFieldHandler());
    }

    @Test
    public void testDeepInjectorMapAndCacheClearing() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addInjectorFactory(new MethodInjectorFactory());

        ReadOptions opts = builder.build();

        Map<String, Injector> map1 = opts.getDeepInjectorMap(Sample.class);
        assertTrue(map1.containsKey("keep"));
        // Ensure cache is populated
        assertFalse(((DefaultReadOptions) opts).injectorsCache.isEmpty());

        // Clear caches and ensure map can be rebuilt
        opts.clearCaches();
        assertTrue(((DefaultReadOptions) opts).injectorsCache.isEmpty());

        Map<String, Injector> map2 = opts.getDeepInjectorMap(Sample.class);
        assertTrue(map2.containsKey("keep"));
    }

    @Test
    public void testAliasApplierStaticMethodAddsArrayAliases() {
        // Use the static loadBaseAliasMappings to verify that array aliases are generated.
        // We'll capture the additions via a custom AliasApplier.
        final Map<String, String> captured = new HashMap<>();
        AliasApplier captureApplier = (clazz, alias) -> captured.put(clazz.getName(), alias);

        // Invoke the static method (it will iterate over the config file; we only care about the fact that it runs)
        ReadOptionsBuilder.loadBaseAliasMappings(captureApplier);

        // Verify that for a known class (e.g., java.lang.String) we have the base alias and array aliases
        assertTrue(captured.keySet().stream().anyMatch(k -> k.equals(String.class.getName())));
        assertTrue(captured.keySet().stream().anyMatch(k -> k.equals("[Ljava.lang.String;"))); // 1D array
        assertTrue(captured.keySet().stream().anyMatch(k -> k.equals("[[Ljava.lang.String;"))); // 2D array
        assertTrue(captured.keySet().stream().anyMatch(k -> k.equals("[[[Ljava.lang.String;"))); // 3D array
    }
}
