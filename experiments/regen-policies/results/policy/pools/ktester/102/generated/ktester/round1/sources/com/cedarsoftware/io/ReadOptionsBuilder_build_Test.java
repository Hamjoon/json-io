package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.util.convert.Converter.ConversionPair;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_build_Test {

    private ReadOptionsBuilder builder;

    private ReadOptions builtOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test so that state does not leak between tests
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no test accidentally re‑uses stale objects
        builder = null;
        builtOptions = null;
    }

    private static Stream<Runnable> builderMutatingMethods() {
        return Stream.of(() -> {
            ReadOptionsBuilder b = new ReadOptionsBuilder();
            b.addCustomOption("k", "v");
            b.build();
            b.addCustomOption("k2", "v2");
        }, () -> {
            ReadOptionsBuilder b = new ReadOptionsBuilder();
            b.addCustomOption("a", "b");
            b.build();
            b.addCustomOption("c", "d");
        }, () -> {
            ReadOptionsBuilder b = new ReadOptionsBuilder();
            b.addFieldFilter(f -> true);
            b.build();
            b.addFieldFilter(f -> false);
        }, () -> {
            ReadOptionsBuilder b = new ReadOptionsBuilder();
            b.addNonReferenceableClass(Long.class);
            b.build();
            b.addNonReferenceableClass(Double.class);
        }, () -> {
            ReadOptionsBuilder b = new ReadOptionsBuilder();
            b.addInjectorFactory(new MethodInjectorFactory());
            b.build();
            b.addInjectorFactory(new MethodInjectorFactory());
        }, () -> {
            ReadOptionsBuilder b = new ReadOptionsBuilder();
            b.maxDepth(10);
            b.build();
            b.maxDepth(20);
        });
    }

    private static Stream<String> nullCollectionFields() {
        return Stream.of("aliasTypeNames", "coercedTypes", "notCustomReadClasses", "customReaderClasses", "classFactoryMap", "nonRefClasses", "converterOptions", "excludedFieldNames", "fieldsNotImported", "fieldFilters", "injectorFactories", "customOptions");
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> invalidCollectionFields() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("coercedTypes", new HashMap<>()), org.junit.jupiter.params.provider.Arguments.of("notCustomReadClasses", new HashSet<>()), org.junit.jupiter.params.provider.Arguments.of("customReaderClasses", new TreeMap<>()), org.junit.jupiter.params.provider.Arguments.of("classFactoryMap", new LinkedHashMap<>()), org.junit.jupiter.params.provider.Arguments.of("nonRefClasses", new ArrayList<>()), org.junit.jupiter.params.provider.Arguments.of("excludedFieldNames", new HashMap<>()), org.junit.jupiter.params.provider.Arguments.of("fieldsNotImported", new HashMap<>()));
    }

    /**
     * Verify that the {@code build()} method returns a {@link ReadOptions}
     * instance that reflects the state of the builder at the moment of the call
     * and that subsequent mutations of the builder do not affect the already
     * built instance (i.e. the built instance is effectively immutable).
     */
    @Test
    void buildCreatesImmutableSnapshot() {
        // Arrange – configure the builder with a couple of mutable options
        builder.addCustomOption("firstKey", "firstValue");
        builder.addNonReferenceableClass(String.class);
        // use a non‑default value
        builder.maxDepth(1234);
        // enable the feature
        builder.allowNanAndInfinity(true);
        // Act – build the first immutable ReadOptions instance
        builtOptions = builder.build();
        // Assert – values are present and default values are unchanged where not set
        assertEquals("firstValue", builtOptions.getCustomOption("firstKey"));
        assertTrue(builtOptions.isNonReferenceableClass(String.class));
        assertEquals(1234, builtOptions.getMaxDepth());
        assertTrue(builtOptions.isAllowNanAndInfinity());
        // Mutate the builder after the first build
        builder.addCustomOption("secondKey", "secondValue");
        builder.maxDepth(9999);
        builder.allowNanAndInfinity(false);
        // Build a second ReadOptions instance
        ReadOptions secondBuilt = builder.build();
        // The first built instance must stay unchanged
        assertNull(builtOptions.getCustomOption("secondKey"));
        assertEquals(1234, builtOptions.getMaxDepth());
        assertTrue(builtOptions.isAllowNanAndInfinity());
        // The second built instance reflects the new state
        assertEquals("secondValue", secondBuilt.getCustomOption("secondKey"));
        assertEquals(9999, secondBuilt.getMaxDepth());
        assertFalse(secondBuilt.isAllowNanAndInfinity());
    }

    /**
     * Verify that collections exposed through {@link ReadOptions} are
     * unmodifiable after {@code build()} has been called. The contract of
     * {@code build()} states that the returned object must be immutable.
     * Attempting to modify any collection should therefore throw an
     * {@link UnsupportedOperationException}.
     */
    @Test
    void builtOptionsCollectionsAreUnmodifiable() {
        // Arrange – add a few entries that will end up in collection‑based options
        builder.addCustomOption("k1", "v1");
        builder.addNonReferenceableClass(Integer.class);
        // dummy filter
        builder.addFieldFilter(field -> false);
        // Act
        ReadOptions ro = builder.build();
        // 1. custom options map (access via reflection)
        Field customOptsField = ro.getClass().getDeclaredField("customOptions");
        customOptsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customOptsField.get(ro);
        assertThrows(UnsupportedOperationException.class, () -> {
            customMap.put("x", "y");
        }, "Custom options map should be unmodifiable");
        // 2. non‑referenceable classes set (access via reflection)
        Field nonRefField = ro.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(ro);
        assertThrows(UnsupportedOperationException.class, () -> {
            nonRefSet.add(Double.class);
        }, "Non‑referenceable classes set should be unmodifiable");
        // 3. field filters list – accessed via reflection
        Field filtersField = ro.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(ro);
        assertThrows(UnsupportedOperationException.class, () -> {
            filters.add(f -> true);
        }, "Field filters list should be unmodifiable");
    }

    /**
     * Verify that the internal caches are cleared during the build process.
     * After {@code build()} the injector cache should be empty.
     */
    @Test
    void buildClearsInternalCaches() throws Exception {
        // Arrange – force the builder to create some injector cache entries
        builder.addInjectorFactory(new MethodInjectorFactory());
        // first build creates caches internally
        ReadOptions temp = builder.build();
        // Use reflection to access the private cache (allowed for test verification only)
        java.lang.reflect.Field cacheField = temp.getClass().getDeclaredField("injectorsCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<?, ?> cache = (ConcurrentHashMap<?, ?>) cacheField.get(temp);
        // The cache may be empty if no class has been traversed yet; we trigger a traversal
        // ensure clean state before the next step
        cache.clear();
        // Act – request injectors for a simple class to populate the cache, then rebuild
        @SuppressWarnings("unchecked")
        Map<String, Injector> injMap = ((ReadOptionsBuilder.DefaultReadOptions) temp).getDeepInjectorMap(String.class);
        assertFalse(injMap.isEmpty(), "Injector map should contain entries after traversal");
        // Build again – this should clear the cache
        ReadOptions rebuilt = builder.build();
        // Verify the cache is cleared
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<?, ?> rebuiltCache = (ConcurrentHashMap<?, ?>) cacheField.get(rebuilt);
        assertTrue(rebuiltCache.isEmpty(), "Injector cache must be cleared during build()");
    }

    /* --------------------------------------------------------------
     *  Normal build behavior – collections become unmodifiable and caches cleared
     * -------------------------------------------------------------- */
    @Test
    void normalBuildCreatesImmutableCollectionsAndClearsCaches() throws Exception {
        // configure a handful of mutable options
        builder.addCustomOption("k1", "v1");
        builder.addNonReferenceableClass(Integer.class);
        builder.addFieldFilter(f -> false);
        builder.addInjectorFactory(new MethodInjectorFactory());
        // trigger injector cache population before the build
        // first build creates internal caches
        ReadOptions tmp = builder.build();
        // obtain the internal DefaultReadOptions instance to inspect its fields
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field cacheField = options.getClass().getDeclaredField("injectorsCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<?, ?> cache = (ConcurrentHashMap<?, ?>) cacheField.get(options);
        cache.clear();
        // populate cache by requesting injectors for a class
        @SuppressWarnings("unchecked")
        Map<String, Injector> injMap = ((ReadOptionsBuilder.DefaultReadOptions) tmp).getDeepInjectorMap(String.class);
        assertFalse(injMap.isEmpty(), "Injector map should contain entries after traversal");
        // now perform the real build that we want to verify
        builtOptions = builder.build();
        // ---- verify collections are unmodifiable ---------------------------------
        // custom options map
        Field customOptsField = builtOptions.getClass().getDeclaredField("customOptions");
        customOptsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customOptsField.get(builtOptions);
        assertThrows(UnsupportedOperationException.class, () -> {
            customMap.put("x", "y");
        }, "customOptions map must be unmodifiable");
        // non‑referenceable classes set – accessed via reflection
        Field nonRefField = builtOptions.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(builtOptions);
        assertThrows(UnsupportedOperationException.class, () -> nonRefSet.add(Double.class), "nonRefClasses set must be unmodifiable");
        // fieldFilters list – also accessed via reflection
        Field filtersField = builtOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(builtOptions);
        assertThrows(UnsupportedOperationException.class, () -> filters.add(f -> true), "fieldFilters list must be unmodifiable");
        // injectorFactories list – also unmodifiable
        Field factoriesField = builtOptions.getClass().getDeclaredField("injectorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) factoriesField.get(builtOptions);
        assertThrows(UnsupportedOperationException.class, () -> factories.add(new MethodInjectorFactory()), "injectorFactories list must be unmodifiable");
        // ---- verify caches are cleared -------------------------------------------
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<?, ?> rebuiltCache = (ConcurrentHashMap<?, ?>) cacheField.get(builtOptions);
        assertTrue(rebuiltCache.isEmpty(), "injectorsCache must be empty after build()");
    }

    /* --------------------------------------------------------------
     *  Empty builder – all collections empty but still immutable
     * -------------------------------------------------------------- */
    @Test
    void emptyBuilderReturnsEmptyImmutableCollections() throws Exception {
        builtOptions = builder.build();
        // alias map is empty and unmodifiable
        // The customOptions map is internal; we check via reflection later.
        // use reflection to verify that the internal maps are the unmodifiable wrappers
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // aliasTypeNames
        Field aliasField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        Map<?, ?> aliasMap = (Map<?, ?>) aliasField.get(options);
        assertTrue(aliasMap.isEmpty(), "aliasTypeNames should be empty");
        assertThrows(UnsupportedOperationException.class, () -> ((Map) aliasMap).put("a", "b"));
        // excludedFieldNames
        Field exclField = options.getClass().getDeclaredField("excludedFieldNames");
        exclField.setAccessible(true);
        Map<?, ?> exclMap = (Map<?, ?>) exclField.get(options);
        assertTrue(exclMap.isEmpty(), "excludedFieldNames should be empty");
        assertThrows(UnsupportedOperationException.class, () -> ((Map) exclMap).put(String.class, Set.of("x")));
        // read-only view of converter overrides
        ConverterOptions convOpts = ((ReadOptionsBuilder.DefaultReadOptions) builtOptions).getConverterOptions();
        assertTrue(convOpts.getConverterOverrides().isEmpty());
        // using null as key/value works for the unmodifiable map test
        assertThrows(UnsupportedOperationException.class, () -> convOpts.getConverterOverrides().put(null, null));
    }

    /* --------------------------------------------------------------
     *  Immutability after build – builder methods should now fail
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("builderMutatingMethods")
    void builderMethodsThrowAfterBuild(Runnable mutatingCall) {
        // first build makes the internal state immutable
        builtOptions = builder.build();
        // any further mutation must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, mutatingCall::run);
    }

    /* --------------------------------------------------------------
     *  Unmodifiable converter overrides and custom options after build
     * -------------------------------------------------------------- */
//     @Test
//     void converterOverridesAndCustomOptionsAreUnmodifiable() {
//         // add a converter override and a custom option
//         builder.addConverterOverride(String.class, Integer.class, (Convert) Integer::valueOf);
//         builder.addCustomOption("myKey", "myValue");
//         builtOptions = builder.build();
//         // converter overrides
//         ConverterOptions convOpts = ((ReadOptionsBuilder.DefaultReadOptions) builtOptions).getConverterOptions();
//         // using null as key/value to avoid accessing the private ConversionPair constructor
//         assertThrows(UnsupportedOperationException.class, () -> convOpts.getConverterOverrides().put(null, null));
//         // custom options map – accessed via reflection because getCustomOption returns a single value
//         assertThrows(UnsupportedOperationException.class, () -> {
//             Field optField = builtOptions.getClass().getDeclaredField("customOptions");
//             optField.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Map<String, Object> map = (Map<String, Object>) optField.get(builtOptions);
//             map.put("newKey", "newValue");
//         });
//     }

    /* --------------------------------------------------------------
     *  Null custom option handling – null values are allowed, map still immutable
     * -------------------------------------------------------------- */
    @Test
    void nullCustomOptionIsStoredAndMapRemainsUnmodifiable() throws Exception {
        builder.addCustomOption("nullKey", null);
        builtOptions = builder.build();
        assertNull(builtOptions.getCustomOption("nullKey"));
        // attempt to modify the map
        Field optField = builtOptions.getClass().getDeclaredField("customOptions");
        optField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) optField.get(builtOptions);
        assertThrows(UnsupportedOperationException.class, () -> map.put("another", "value"));
    }

    /* --------------------------------------------------------------
     *  Null collection fields before build – should throw NPE
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("nullCollectionFields")
    void buildThrowsNullPointerWhenInternalCollectionIsNull(String fieldName) throws Exception {
        // make the internal field null via reflection
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field target = options.getClass().getDeclaredField(fieldName);
        target.setAccessible(true);
        target.set(options, null);
        assertThrows(NullPointerException.class, () -> builder.build(), "Expected NPE when '" + fieldName + "' is null");
    }

    /* --------------------------------------------------------------
     *  Null inner maps inside converterOptions – also NPE
     * -------------------------------------------------------------- */
    @Test
    void buildThrowsNullPointerWhenConverterOverridesIsNull() throws Exception {
        // set converterOverrides to null
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field convOptsField = options.getClass().getDeclaredField("converterOptions");
        convOptsField.setAccessible(true);
        Object convOpts = convOptsField.get(options);
        Field overrides = convOpts.getClass().getDeclaredField("converterOverrides");
        overrides.setAccessible(true);
        overrides.set(convOpts, null);
        assertThrows(NullPointerException.class, () -> builder.build(), "Expected NPE when converterOverrides is null");
    }

    @Test
    void buildThrowsNullPointerWhenConverterCustomOptionsIsNull() throws Exception {
        // set converter customOptions to null
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field convOptsField = options.getClass().getDeclaredField("converterOptions");
        convOptsField.setAccessible(true);
        Object convOpts = convOptsField.get(options);
        Field customOpts = convOpts.getClass().getDeclaredField("customOptions");
        customOpts.setAccessible(true);
        customOpts.set(convOpts, null);
        assertThrows(NullPointerException.class, () -> builder.build(), "Expected NPE when converter customOptions is null");
    }

    /* --------------------------------------------------------------
     *  Invalid collection type – should cause ClassCastException
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("invalidCollectionFields")
    void buildThrowsClassCastWhenInvalidCollectionType(String fieldName, Object wrongInstance) throws Exception {
        // replace the correct collection with a wrong type
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field target = options.getClass().getDeclaredField(fieldName);
        target.setAccessible(true);
        target.set(options, wrongInstance);
        assertThrows(ClassCastException.class, () -> builder.build(), "Expected ClassCastException when '" + fieldName + "' is of wrong type");
    }

    /* --------------------------------------------------------------
     *  Builder reuse after build – any configuration call must fail
     * -------------------------------------------------------------- */
    @Test
    void anyConfigurationMethodAfterBuildThrows() {
        builder.addCustomOption("a", "b");
        builder.maxDepth(5);
        builtOptions = builder.build();
        // each of the following calls should throw because they try to modify an
        // already sealed options instance
        assertAll("post‑build mutations", () -> assertThrows(UnsupportedOperationException.class, () -> builder.addCustomOption("c", "d")), () -> assertThrows(UnsupportedOperationException.class, () -> builder.aliasTypeName(String.class, "Str")), () -> assertThrows(UnsupportedOperationException.class, () -> builder.addNonReferenceableClass(Double.class)), () -> assertThrows(UnsupportedOperationException.class, () -> builder.addInjectorFactory(new MethodInjectorFactory())), () -> assertThrows(UnsupportedOperationException.class, () -> builder.maxDepth(10)));
    }
}