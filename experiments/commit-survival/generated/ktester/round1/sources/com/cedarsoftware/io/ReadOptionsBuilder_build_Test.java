import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.util.convert.Convert;
import org.mockito.Mockito;

class ReadOptionsBuilder_build_Test {

//     private ReadOptionsBuilder builder;

    class Sample {
    }

//     class Sample {
    }

//     class Sample {
    }

    @BeforeEach
    void setupBeforeEach() {
//         builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the builder to help GC; not strictly required.
        builder = null;
    }

    /**
     * Returns the private {@code options} field (DefaultReadOptions) from the builder.
     */
//     private Object getInternalOptions() throws Exception {
//         Field f = ReadOptionsBuilder.class.getDeclaredField("options");
//         f.setAccessible(true);
//         return f.get(builder);
//     }

    /**
     * Returns a private field from the given target object.
     */
    private static Field getPrivateField(Class<?> clazz, String name) throws Exception {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static Stream<String> nullCollectionFields() {
        // inside converterOptions
        // customOptions inside converterOptions
        return Stream.of("aliasTypeNames", "coercedTypes", "notCustomReadClasses", "customReaderClasses", "classFactoryMap", "nonRefClasses", "converterOverrides", "converterCustomOptions", "excludedFieldNames", "fieldsNotImported", "fieldFilters", "injectorFactories", "nonStandardSetters", "customOptions");
    }

    /**
     * Verify that {@code build()} returns a non‑null {@link ReadOptions}
     * and that the builder becomes immutable after the call.
     */
//     @Test
//     void testBuildReturnsReadOptionsAndMakesBuilderImmutable() {
//         // Arrange – add some mutable state before building.
//         builder.addCustomOption("key1", "value1");
//         builder.addCustomReaderClass(String.class, (jsonReader, jsonObject, type) -> null);
//         // a dummy filter
//         builder.addFieldFilter(field -> false);
//         // Act – build the options.
//         ReadOptions readOptions = builder.build();
//         // Assert – the result is not null and is an instance of ReadOptions.
//         assertNotNull(readOptions, "build() should return a non‑null ReadOptions instance");
//         assertTrue(readOptions instanceof ReadOptions, "Returned object must implement ReadOptions");
//         // After build, any further mutating builder calls must fail with
//         // UnsupportedOperationException because the underlying collections are now
//         // unmodifiable.
//         assertThrows(UnsupportedOperationException.class, () -> builder.addCustomOption("key2", "value2"), "Adding a custom option after build() should throw UnsupportedOperationException");
//         assertThrows(UnsupportedOperationException.class, () -> builder.addCustomReaderClass(Integer.class, (jsonReader, jsonObject, type) -> null), "Adding a custom reader after build() should throw UnsupportedOperationException");
//         assertThrows(UnsupportedOperationException.class, () -> builder.addFieldFilter(f -> true), "Adding a field filter after build() should throw UnsupportedOperationException");
//     }

    /**
     * Verify that collections inside the built {@link ReadOptions} are
     * unmodifiable.  The test accesses the collections indirectly via the
     * builder after the build step (the builder holds the same underlying
     * instance).
     */
//     @Test
//     void testBuiltOptionsCollectionsAreUnmodifiable() {
//         // Arrange – populate a few collections.
//         builder.aliasTypeName(String.class, "StringAlias");
//         builder.addNonReferenceableClass(Long.class);
//         builder.addCustomOption("opt", 123);
//         // Act – build the options.
//         ReadOptions ro = builder.build();
//         // The builder now holds unmodifiable collections.  Any attempt to modify
//         // them through the builder should result in UnsupportedOperationException.
//         assertThrows(UnsupportedOperationException.class, () -> builder.aliasTypeName(String.class, "AnotherAlias"), "Alias map should be unmodifiable after build()");
//         assertThrows(UnsupportedOperationException.class, () -> builder.addNonReferenceableClass(Double.class), "Non‑referenceable class set should be unmodifiable after build()");
//         assertThrows(UnsupportedOperationException.class, () -> builder.addCustomOption("newOpt", "value"), "Custom options map should be unmodifiable after build()");
//     }

    /**
     * Ensure that calling {@code build()} multiple times does not change the
     * immutability guarantee and always returns the same underlying options
     * instance.
     */
//     @Test
//     void testMultipleBuildCallsReturnSameInstanceAndStayImmutable() {
//         // First build.
//         ReadOptions first = builder.build();
//         assertNotNull(first);
//         // Second build – should return the same instance (the builder keeps the
//         // same DefaultReadOptions object) and still be immutable.
//         ReadOptions second = builder.build();
//         assertSame(first, second, "Multiple calls to build() should return the same ReadOptions instance");
//         // Mutating after the second build must still fail.
//         assertThrows(UnsupportedOperationException.class, () -> builder.addCustomOption("afterSecond", "value"), "Builder must remain immutable after subsequent build() calls");
//     }

//     @Test
//     void unmodifiableAliasTypeNames() throws Exception {
//         builder.aliasTypeName(String.class, "S");
//         ReadOptions ro = builder.build();
//         // attempt via builder – should throw
//         assertThrows(UnsupportedOperationException.class, () -> builder.aliasTypeName(Integer.class, "I"));
//         // attempt via direct map obtained through reflection
//         Object opts = getInternalOptions();
//         Field mapField = getPrivateField(opts.getClass(), "aliasTypeNames");
//         @SuppressWarnings("unchecked")
//         Map<String, String> map = (Map<String, String>) mapField.get(opts);
//         assertThrows(UnsupportedOperationException.class, () -> map.put("X", "Y"));
//     }

    @Test
    void unmodifiableCoercedTypes() throws Exception {
        builder.coerceClass("java.lang.Integer", BigInteger.class);
        builder.build();
        Object opts = getInternalOptions();
        Field mapField = getPrivateField(opts.getClass(), "coercedTypes");
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> map = (Map<Class<?>, Class<?>>) mapField.get(opts);
        assertThrows(UnsupportedOperationException.class, () -> map.put(String.class, Long.class));
    }

    @Test
    void unmodifiableNotCustomReadClasses() throws Exception {
        builder.addNotCustomReaderClass(String.class);
        builder.build();
        Object opts = getInternalOptions();
        Field setField = getPrivateField(opts.getClass(), "notCustomReadClasses");
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) setField.get(opts);
        assertThrows(UnsupportedOperationException.class, () -> set.add(Integer.class));
    }

//     @Test
//     void unmodifiableCustomReaderClasses() throws Exception {
//         JsonReader.JsonClassReader dummy = Mockito.mock(JsonReader.JsonClassReader.class);
//         builder.addCustomReaderClass(String.class, dummy);
//         builder.build();
//         Object opts = getInternalOptions();
//         Field mapField = getPrivateField(opts.getClass(), "customReaderClasses");
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, JsonReader.JsonClassReader> map = (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(opts);
//         assertThrows(UnsupportedOperationException.class, () -> map.put(Integer.class, dummy));
//     }

//     @Test
//     void unmodifiableClassFactoryMap() throws Exception {
//         JsonReader.ClassFactory factory = Mockito.mock(JsonReader.ClassFactory.class);
//         builder.addClassFactory(String.class, factory);
//         builder.build();
//         Object opts = getInternalOptions();
//         Field mapField = getPrivateField(opts.getClass(), "classFactoryMap");
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, JsonReader.ClassFactory> map = (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(opts);
//         assertThrows(UnsupportedOperationException.class, () -> map.put(Integer.class, factory));
//     }

    @Test
    void unmodifiableNonRefClasses() throws Exception {
        builder.addNonReferenceableClass(String.class);
        builder.build();
        Object opts = getInternalOptions();
        Field setField = getPrivateField(opts.getClass(), "nonRefClasses");
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) setField.get(opts);
        assertThrows(UnsupportedOperationException.class, () -> set.add(Integer.class));
    }

//     @Test
//     void unmodifiableConverterOverrides() throws Exception {
//         Convert<String, Integer> conv = Mockito.mock(Convert.class);
//         builder.addConverterOverride(String.class, Integer.class, conv);
//         builder.build();
//         Object opts = getInternalOptions();
//         Field convOptsField = getPrivateField(opts.getClass(), "converterOptions");
//         Object convOpts = convOptsField.get(opts);
//         Field overridesField = getPrivateField(convOpts.getClass(), "converterOverrides");
//         @SuppressWarnings("unchecked")
//         Map<Map.Entry<Class<?>, Class<?>>, Convert<?, ?>> map = (Map<Map.Entry<Class<?>, Class<?>>, Convert<?, ?>>) overridesField.get(convOpts);
//         Map.Entry<Class<?>, Class<?>> key = new AbstractMap.SimpleEntry<>(Long.class, Double.class);
//         assertThrows(UnsupportedOperationException.class, () -> map.put(key, conv));
//     }

    @Test
    void unmodifiableConverterCustomOptions() throws Exception {
        builder.addCustomOption("k", "v");
        builder.build();
        Object opts = getInternalOptions();
        Field convOptsField = getPrivateField(opts.getClass(), "converterOptions");
        Object convOpts = convOptsField.get(opts);
        Field customField = getPrivateField(convOpts.getClass(), "customOptions");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) customField.get(convOpts);
        assertThrows(UnsupportedOperationException.class, () -> map.put("new", "val"));
    }

    @Test
    void unmodifiableExcludedFieldNames() throws Exception {
        // simulate an excluded field name via reflection (builder does not expose a direct API)
        Object opts = getInternalOptions();
        Field excludedMap = getPrivateField(opts.getClass(), "excludedFieldNames");
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) excludedMap.get(opts);
        map.put(String.class, new HashSet<>(Collections.singletonList("dummy")));
        builder.build();
        Object after = getInternalOptions();
        Field afterMapField = getPrivateField(after.getClass(), "excludedFieldNames");
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> afterMap = (Map<Class<?>, Set<String>>) afterMapField.get(after);
        assertThrows(UnsupportedOperationException.class, () -> afterMap.put(Integer.class, new HashSet<>()));
    }

    @Test
    void unmodifiableFieldsNotImported() throws Exception {
        Object opts = getInternalOptions();
        Field fieldsNotImported = getPrivateField(opts.getClass(), "fieldsNotImported");
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) fieldsNotImported.get(opts);
        map.put(String.class, new HashSet<>(Collections.singletonList("x")));
        builder.build();
        Object after = getInternalOptions();
        Field afterMapField = getPrivateField(after.getClass(), "fieldsNotImported");
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> afterMap = (Map<Class<?>, Set<String>>) afterMapField.get(after);
        assertThrows(UnsupportedOperationException.class, () -> afterMap.put(Integer.class, new HashSet<>()));
    }

    @Test
    void unmodifiableFieldFilters() throws Exception {
        builder.addFieldFilter(f -> false);
        builder.build();
        Object opts = getInternalOptions();
        Field listField = getPrivateField(opts.getClass(), "fieldFilters");
        @SuppressWarnings("unchecked")
        List<FieldFilter> list = (List<FieldFilter>) listField.get(opts);
        assertThrows(UnsupportedOperationException.class, () -> list.add(f -> true));
    }

    @Test
    void unmodifiableInjectorFactories() throws Exception {
        InjectorFactory dummyFactory = Mockito.mock(InjectorFactory.class);
        builder.addInjectorFactory(dummyFactory);
        builder.build();
        Object opts = getInternalOptions();
        Field listField = getPrivateField(opts.getClass(), "injectorFactories");
        @SuppressWarnings("unchecked")
        List<InjectorFactory> list = (List<InjectorFactory>) listField.get(opts);
        assertThrows(UnsupportedOperationException.class, () -> list.add(dummyFactory));
    }

    @Test
    void unmodifiableNonStandardSetters() throws Exception {
        // just to have a builder call before build
        builder.addNonReferenceableClass(String.class);
        // manually inject a mapping
        Object opts = getInternalOptions();
        Field nsField = getPrivateField(opts.getClass(), "nonStandardSetters");
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) nsField.get(opts);
        map.put(String.class, new HashMap<>(Map.of("field", "alias")));
        builder.build();
        Object after = getInternalOptions();
        Field afterNsField = getPrivateField(after.getClass(), "nonStandardSetters");
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> afterMap = (Map<Class<?>, Map<String, String>>) afterNsField.get(after);
        assertThrows(UnsupportedOperationException.class, () -> afterMap.put(Integer.class, new HashMap<>()));
    }

    @Test
    void unmodifiableTopLevelCustomOptions() throws Exception {
        builder.addCustomOption("a", "b");
        builder.build();
        Object opts = getInternalOptions();
        Field customField = getPrivateField(opts.getClass(), "customOptions");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) customField.get(opts);
        assertThrows(UnsupportedOperationException.class, () -> map.put("c", "d"));
    }

//     @Test
//     void cachesAreClearedAfterBuild() throws Exception {
//         // Populate caches
//         class Sample {
//         }
//         ((ReadOptions) (builder.build())).getClass().getMethod("getDeepDeclaredFields", Class.class).invoke(builder.build(), Sample.class);
//         ((ReadOptions) (builder.build())).getClass().getMethod("getDeepInjectorMap", Class.class).invoke(builder.build(), Sample.class);
//         // Ensure caches have entries before build
//         Object opts = getInternalOptions();
//         Field classMetaCacheField = getPrivateField(opts.getClass(), "classMetaCache");
//         Field injectorsCacheField = getPrivateField(opts.getClass(), "injectorsCache");
//         @SuppressWarnings("unchecked")
//         Map<?, ?> classMetaCache = (Map<?, ?>) classMetaCacheField.get(opts);
//         @SuppressWarnings("unchecked")
//         Map<?, ?> injectorsCache = (Map<?, ?>) injectorsCacheField.get(opts);
//         assertFalse(classMetaCache.isEmpty(), "classMetaCache should contain entries before build");
//         assertFalse(injectorsCache.isEmpty(), "injectorsCache should contain entries before build");
//         // Call build (which clears caches)
//         builder.build();
//         // After build caches must be empty
//         assertEquals(0, classMetaCache.size(), "classMetaCache must be cleared by build()");
//         assertEquals(0, injectorsCache.size(), "injectorsCache must be cleared by build()");
//     }

//     @Test
//     void contentPreservedInBuiltReadOptions() throws Exception {
//         // alias
//         builder.aliasTypeName(ArrayList.class, "ALIAS_LIST");
//         // coerced type
//         builder.coerceClass("java.lang.Integer", BigInteger.class);
//         // non‑referenceable class
//         builder.addNonReferenceableClass(Instant.class);
//         // custom option
//         builder.addCustomOption("myOption", 42);
//         // converter override
//         Convert<String, Integer> conv = Mockito.mock(Convert.class);
//         builder.addConverterOverride(String.class, Integer.class, conv);
//         ReadOptions ro = builder.build();
//         // alias verification via public API
//         assertEquals("ALIAS_LIST", ((ReadOptionsBuilder.DefaultReadOptions) ro).getTypeNameAlias(ArrayList.class.getName()));
//         // coerced type verification
//         assertTrue(((ReadOptionsBuilder.DefaultReadOptions) ro).isClassCoerced("java.lang.Integer"));
//         assertEquals(BigInteger.class, ((ReadOptionsBuilder.DefaultReadOptions) ro).getCoercedClass(Integer.class));
//         // non‑referenceable verification
//         assertTrue(((ReadOptionsBuilder.DefaultReadOptions) ro).isNonReferenceableClass(Instant.class));
//         // custom option verification
//         assertEquals(42, ((ReadOptionsBuilder.DefaultReadOptions) ro).getCustomOption("myOption"));
//         // converter override verification via reflection
//         Field convOptsField = getPrivateField(ro.getClass(), "converterOptions");
//         Object convOpts = convOptsField.get(ro);
//         Field overridesField = getPrivateField(convOpts.getClass(), "converterOverrides");
//         @SuppressWarnings("unchecked")
//         Map<Map.Entry<Class<?>, Class<?>>, Convert<?, ?>> overrides = (Map<Map.Entry<Class<?>, Class<?>>, Convert<?, ?>>) overridesField.get(convOpts);
//         Map.Entry<Class<?>, Class<?>> key = new AbstractMap.SimpleEntry<>(String.class, Integer.class);
//         assertSame(conv, overrides.get(key));
//     }

//     @Test
//     void fieldFiltersAndInjectorFactoriesPreserved() throws Exception {
//         FieldFilter dummyFilter = f -> true;
//         InjectorFactory dummyFactory = Mockito.mock(InjectorFactory.class);
//         builder.addFieldFilter(dummyFilter);
//         builder.addInjectorFactory(dummyFactory);
//         ReadOptions ro = builder.build();
//         // fieldFilters list
//         Field filtersField = getPrivateField(ro.getClass(), "fieldFilters");
//         @SuppressWarnings("unchecked")
//         List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(ro);
//         assertEquals(1, filters.size());
//         assertSame(dummyFilter, filters.get(0));
//         // injectorFactories list
//         Field factoriesField = getPrivateField(ro.getClass(), "injectorFactories");
//         @SuppressWarnings("unchecked")
//         List<InjectorFactory> factories = (List<InjectorFactory>) factoriesField.get(ro);
//         assertEquals(1, factories.size());
//         assertSame(dummyFactory, factories.get(0));
//     }

//     @Test
//     void builtReadOptionsIsSnapshotAndNotAffectedByLaterBuilderChanges() {
//         builder.aliasTypeName(HashMap.class, "MAP_ALIAS");
//         ReadOptions first = builder.build();
//         // modify builder after first build
//         builder.aliasTypeName(TreeMap.class, "TREE_ALIAS");
//         // first instance must still contain only MAP_ALIAS
//         assertEquals("MAP_ALIAS", ((ReadOptionsBuilder.DefaultReadOptions) first).getTypeNameAlias(HashMap.class.getName()));
//         assertNull(((ReadOptionsBuilder.DefaultReadOptions) first).getTypeNameAlias(TreeMap.class.getName()));
//     }

//     @Test
//     void customOptionSnapshotIsolation() {
//         builder.addCustomOption("first", "A");
//         ReadOptions first = builder.build();
//         builder.addCustomOption("second", "B");
//         assertEquals("A", ((ReadOptionsBuilder.DefaultReadOptions) first).getCustomOption("first"));
//         assertNull(((ReadOptionsBuilder.DefaultReadOptions) first).getCustomOption("second"));
//     }

//     @Test
//     void multipleBuildCallsReturnSameInstanceAndPreserveState() {
//         builder.addNonReferenceableClass(BigDecimal.class);
//         ReadOptions first = builder.build();
//         ReadOptions second = builder.build();
//         assertSame(first, second, "Both builds should return the same instance");
//         assertTrue(((ReadOptionsBuilder.DefaultReadOptions) first).isNonReferenceableClass(BigDecimal.class));
//     }

//     @Test
//     void successiveBuildsCaptureBuilderMutations() {
//         JsonReader.JsonClassReader dateReader = Mockito.mock(JsonReader.JsonClassReader.class);
//         JsonReader.JsonClassReader calReader = Mockito.mock(JsonReader.JsonClassReader.class);
//         builder.addCustomReaderClass(Date.class, dateReader);
//         ReadOptions first = builder.build();
//         builder.addCustomReaderClass(Calendar.class, calReader);
//         ReadOptions second = builder.build();
//         // first should contain only Date reader
//         Field customReaderField = getPrivateField(first.getClass(), "customReaderClasses");
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, JsonReader.JsonClassReader> firstMap = (Map<Class<?>, JsonReader.JsonClassReader>) customReaderField.get(first);
//         assertEquals(1, firstMap.size());
//         assertSame(dateReader, firstMap.get(Date.class));
//         // second should contain both
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, JsonReader.JsonClassReader> secondMap = (Map<Class<?>, JsonReader.JsonClassReader>) customReaderField.get(second);
//         assertEquals(2, secondMap.size());
//         assertSame(dateReader, secondMap.get(Date.class));
//         assertSame(calReader, secondMap.get(Calendar.class));
//     }

//     @Test
//     void defaultCollectionsAreEmptyAndImmutable() throws Exception {
//         ReadOptions ro = builder.build();
//         // alias map – the public API returns a non‑null map (may be empty)
//         assertTrue(((ReadOptionsBuilder.DefaultReadOptions) ro).getTypeNameAlias("any") != null);
//         // but internal map is empty
//         Object opts = getInternalOptions();
//         Field aliasMapField = getPrivateField(opts.getClass(), "aliasTypeNames");
//         @SuppressWarnings("unchecked")
//         Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(opts);
//         assertTrue(aliasMap.isEmpty());
//         // verify immutability of a few collections via reflection
//         Field notCustomSetField = getPrivateField(opts.getClass(), "notCustomReadClasses");
//         @SuppressWarnings("unchecked")
//         Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(opts);
//         assertThrows(UnsupportedOperationException.class, () -> notCustomSet.add(String.class));
//         Field fieldFiltersField = getPrivateField(opts.getClass(), "fieldFilters");
//         @SuppressWarnings("unchecked")
//         List<FieldFilter> filters = (List<FieldFilter>) fieldFiltersField.get(opts);
//         assertTrue(filters.isEmpty());
//         assertThrows(UnsupportedOperationException.class, () -> filters.add(f -> true));
//     }

//     @Test
//     void converterOptionsValuesPropagated() throws Exception {
//         builder.setCharset(StandardCharsets.ISO_8859_1);
//         builder.setLocale(Locale.FRANCE);
//         builder.setZoneId(ZoneId.of("Europe/Paris"));
//         ReadOptions ro = builder.build();
//         // Access converter options via reflection
//         Field convOptsField = getPrivateField(ro.getClass(), "converterOptions");
//         Object convOpts = convOptsField.get(ro);
//         Field charsetField = getPrivateField(convOpts.getClass(), "charset");
//         Field localeField = getPrivateField(convOpts.getClass(), "locale");
//         Field zoneIdField = getPrivateField(convOpts.getClass(), "zoneId");
//         assertEquals(StandardCharsets.ISO_8859_1, charsetField.get(convOpts));
//         assertEquals(Locale.FRANCE, localeField.get(convOpts));
//         assertEquals(ZoneId.of("Europe/Paris"), zoneIdField.get(convOpts));
//     }

    @ParameterizedTest
    @MethodSource("nullCollectionFields")
    void buildThrowsNPEWhenInternalCollectionIsNull(String fieldName) throws Exception {
        // Prepare builder and force a null on the targeted collection
        Object opts = getInternalOptions();
        // Some fields are inside converterOptions; handle that case
        if (fieldName.startsWith("converter")) {
            Field convOptsField = getPrivateField(opts.getClass(), "converterOptions");
            Object convOpts = convOptsField.get(opts);
            String inner = (fieldName.equals("converterOverrides")) ? "converterOverrides" : "customOptions";
            Field target = getPrivateField(convOpts.getClass(), inner);
            target.set(convOpts, null);
        } else {
            Field target = getPrivateField(opts.getClass(), fieldName);
            target.set(opts, null);
        }
        // Expect NPE from build()
        assertThrows(NullPointerException.class, () -> builder.build(), ("Expected NullPointerException when " + fieldName) + " is null");
    }
}