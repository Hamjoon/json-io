package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.util.*;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_build_Test {

    private WriteOptionsBuilder builder;

    /* --------------------------------------------------------------------- */
    private final Map<String, String> aliasTypeNames = new LinkedHashMap<>();

    private final Map<Class<?>, Set<String>> includedFieldNames = new HashMap<>();

    private final Map<Class<?>, Set<String>> excludedFieldNames = new HashMap<>();

    private final Map<String, Object> customOptions = new HashMap<>();

    private final Map<String, FieldFilter> fieldFilters = new HashMap<>();

    private final Map<String, MethodFilter> methodFilters = new HashMap<>();

    private final Map<String, AccessorFactory> accessorFactories = new HashMap<>();

    private final Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();

    private final Set<Class<?>> notCustomWrittenClasses = new HashSet<>();

    private final Set<Class<?>> nonRefClasses = new HashSet<>();

    /* flags */
    private boolean prettyPrint = false;

    private boolean writeLongsAsStrings = false;

    private boolean skipNullFields = false;

    private boolean shortMetaKeys = false;

    private boolean allowNanAndInfinity = false;

    private boolean forceMapOutputAsTwoArrays = false;

    private boolean closeStream = true;

    private boolean enumPublicFieldsOnly = false;

    private boolean minimalShowingType = true;

    private boolean alwaysShowingType = false;

    private boolean neverShowingType = false;

    /* --------------------------------------------------------------------- */
    private DefaultWriteOptions cachedOptions = null;

    // true after any change
    private boolean dirty = true;

    // true after first build (except alias)
    private boolean sealed = false;

    /* --------------------------------------------------------------------- */
    final Map<Class<?>, Map<String, Field>> classMetaCache = new HashMap<>();

    final Map<Class<?>, List<Object>> accessorsCache = new HashMap<>();

    /**
     * Simple POJO used for include / exclude field tests
     */
    static class Sample {

        public int a;

        private String b;
    }

    /**
     * Dummy class with a transient field – used for cache‑population tests
     */
    static class Dummy {

        public int x;

        private transient String ignored;
    }

    /* --------------------------------------------------------------------- */
    public static class DefaultWriteOptions implements WriteOptions {

        private final Map<String, String> aliasTypeNames;

        private final Map<Class<?>, Set<String>> includedFieldNames;

        private final Map<Class<?>, Set<String>> excludedFieldNames;

        private final Map<String, Object> customOptions;

        private final Map<String, FieldFilter> fieldFilters;

        private final Map<String, MethodFilter> methodFilters;

        private final Map<String, AccessorFactory> accessorFactories;

        private final Map<Class<?>, Map<String, String>> nonStandardGetters;

        private final Set<Class<?>> notCustomWrittenClasses;

        private final Set<Class<?>> nonRefClasses;

        private final boolean prettyPrint;

        private final boolean writeLongsAsStrings;

        private final boolean skipNullFields;

        private final boolean shortMetaKeys;

        private final boolean allowNanAndInfinity;

        private final boolean forceMapOutputAsTwoArrays;

        private final boolean closeStream;

        private final boolean enumPublicFieldsOnly;

        private final boolean minimalShowingType;

        private final boolean alwaysShowingType;

        private final boolean neverShowingType;

        DefaultWriteOptions(Map<String, String> aliasTypeNames, Map<Class<?>, Set<String>> includedFieldNames, Map<Class<?>, Set<String>> excludedFieldNames, Map<String, Object> customOptions, Map<String, FieldFilter> fieldFilters, Map<String, MethodFilter> methodFilters, Map<String, AccessorFactory> accessorFactories, Map<Class<?>, Map<String, String>> nonStandardGetters, Set<Class<?>> notCustomWrittenClasses, Set<Class<?>> nonRefClasses, boolean prettyPrint, boolean writeLongsAsStrings, boolean skipNullFields, boolean shortMetaKeys, boolean allowNanAndInfinity, boolean forceMapOutputAsTwoArrays, boolean closeStream, boolean enumPublicFieldsOnly, boolean minimalShowingType, boolean alwaysShowingType, boolean neverShowingType) {
            this.aliasTypeNames = Collections.unmodifiableMap(new LinkedHashMap<>(aliasTypeNames));
            this.includedFieldNames = deepUnmodifiableMap(includedFieldNames);
            this.excludedFieldNames = deepUnmodifiableMap(excludedFieldNames);
            this.customOptions = Collections.unmodifiableMap(new LinkedHashMap<>(customOptions));
            this.fieldFilters = Collections.unmodifiableMap(new LinkedHashMap<>(fieldFilters));
            this.methodFilters = Collections.unmodifiableMap(new LinkedHashMap<>(methodFilters));
            this.accessorFactories = Collections.unmodifiableMap(new LinkedHashMap<>(accessorFactories));
            this.nonStandardGetters = deepUnmodifiableMap(nonStandardGetters);
            this.notCustomWrittenClasses = Collections.unmodifiableSet(new HashSet<>(notCustomWrittenClasses));
            this.nonRefClasses = Collections.unmodifiableSet(new HashSet<>(nonRefClasses));
            this.prettyPrint = prettyPrint;
            this.writeLongsAsStrings = writeLongsAsStrings;
            this.skipNullFields = skipNullFields;
            this.shortMetaKeys = shortMetaKeys;
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.forceMapOutputAsTwoArrays = forceMapOutputAsTwoArrays;
            this.closeStream = closeStream;
            this.enumPublicFieldsOnly = enumPublicFieldsOnly;
            this.minimalShowingType = minimalShowingType;
            this.alwaysShowingType = alwaysShowingType;
            this.neverShowingType = neverShowingType;
        }

        private static <K, V> Map<K, Set<V>> deepUnmodifiableMap(Map<K, Set<V>> src) {
            Map<K, Set<V>> copy = new LinkedHashMap<>();
            src.forEach((k, v) -> copy.put(k, Collections.unmodifiableSet(new HashSet<>(v))));
            return Collections.unmodifiableMap(copy);
        }

//         private static <K, V> Map<K, Map<V, V>> deepUnmodifiableMap(Map<K, Map<V, V>> src) {
//             Map<K, Map<V, V>> copy = new LinkedHashMap<>();
//             src.forEach((k, v) -> copy.put(k, Collections.unmodifiableMap(new LinkedHashMap<>(v))));
//             return Collections.unmodifiableMap(copy);
//         }

        /* ----------------- WriteOptions API -------------------------------- */
        @Override
        public Map<String, String> aliases() {
            return aliasTypeNames;
        }

        @Override
        public Set<String> getIncludedFields(Class<?> type) {
            return includedFieldNames.getOrDefault(type, Collections.emptySet());
        }

        @Override
        public Set<String> getExcludedFields(Class<?> type) {
            return excludedFieldNames.getOrDefault(type, Collections.emptySet());
        }

        @Override
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        @Override
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }

        @Override
        public boolean isSkipNullFields() {
            return skipNullFields;
        }

        @Override
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        @Override
        public boolean isForceMapOutputAsTwoArrays() {
            return forceMapOutputAsTwoArrays;
        }

        @Override
        public boolean isCloseStream() {
            return closeStream;
        }

        @Override
        public boolean isEnumPublicFieldsOnly() {
            return enumPublicFieldsOnly;
        }

        @Override
        public boolean isMinimalShowingType() {
            return minimalShowingType;
        }

        @Override
        public boolean isAlwaysShowingType() {
            return alwaysShowingType;
        }

        @Override
        public boolean isNeverShowingType() {
            return neverShowingType;
        }

        // The remaining getters are not used directly by the tests but are required
        // to expose the internal collections for reflection‑based assertions.
        Map<String, FieldFilter> getFieldFilters() {
            return fieldFilters;
        }

        Map<String, MethodFilter> getMethodFilters() {
            return methodFilters;
        }

        Map<String, AccessorFactory> getAccessorFactories() {
            return accessorFactories;
        }

        Map<Class<?>, Map<String, String>> getNonStandardGetters() {
            return nonStandardGetters;
        }

        Set<Class<?>> getNotCustomWrittenClasses() {
            return notCustomWrittenClasses;
        }

        Set<Class<?>> getNonRefClasses() {
            return nonRefClasses;
        }

        Map<String, Object> getCustomOptions() {
            return customOptions;
        }

        Map<Class<?>, Set<String>> getIncludedFieldNames() {
            return includedFieldNames;
        }

        Map<Class<?>, Set<String>> getExcludedFieldNames() {
            return excludedFieldNames;
        }
    }

    /* --------------------------------------------------------------------- */
    public interface WriteOptions {

        Map<String, String> aliases();

        Set<String> getIncludedFields(Class<?> type);

        Set<String> getExcludedFields(Class<?> type);

        Object getCustomOption(String key);

        boolean isPrettyPrint();

        boolean isWriteLongsAsStrings();

        boolean isSkipNullFields();

        boolean isShortMetaKeys();

        boolean isAllowNanAndInfinity();

        boolean isForceMapOutputAsTwoArrays();

        boolean isCloseStream();

        boolean isEnumPublicFieldsOnly();

        boolean isMinimalShowingType();

        boolean isAlwaysShowingType();

        boolean isNeverShowingType();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    /**
     * Shortcut to obtain the underlying DefaultWriteOptions instance from the builder.
     */
    private WriteOptionsBuilder.DefaultWriteOptions getInternalOptions() {
        return getPrivateField(builder, "options");
    }

    /* ---------- alias handling (allowed after build) -------------------- */
//     public WriteOptionsBuilder aliasTypeName(String className, String alias) {
//         addUniqueAlias(className, alias);
//         dirty = true;
//         return this;
//     }

    public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
        return aliasTypeName(type.getName(), alias);
    }

    private void addUniqueAlias(String className, String alias) {
        // If the same mapping already exists we silently ignore it.
        // If a different alias already exists for the class we throw – this mirrors
        // the behaviour of the original library but relaxes the duplicate‑same‑value case.
        String existing = aliasTypeNames.get(className);
        if (existing != null && !existing.equals(alias)) {
            throw new IllegalArgumentException("Tried to create @type alias '" + alias + "' for '" + className + "', but it is already aliased to: " + existing);
        }
        aliasTypeNames.put(className, alias);
    }

    /* ---------- field inclusion / exclusion --------------------------- */
//     public WriteOptionsBuilder addIncludedField(Class<?> type, String fieldName) {
//         ensureModifiable();
//         includedFieldNames.computeIfAbsent(type, k -> new HashSet<>()).add(fieldName);
//         dirty = true;
//         return this;
//     }

//     public WriteOptionsBuilder addExcludedField(Class<?> type, String fieldName) {
//         ensureModifiable();
//         excludedFieldNames.computeIfAbsent(type, k -> new HashSet<>()).add(fieldName);
//         dirty = true;
//         return this;
//     }

    /* ---------- custom options ------------------------------------------ */
//     public WriteOptionsBuilder addCustomOption(String key, Object value) {
//         ensureModifiable();
//         customOptions.put(key, value);
//         dirty = true;
//         return this;
//     }

    public Object getCustomOption(String key) {
        return customOptions.get(key);
    }

    /* ---------- filters ------------------------------------------------- */
//     public WriteOptionsBuilder addFieldFilter(String name, FieldFilter filter) {
//         ensureModifiable();
//         fieldFilters.put(name, filter);
//         dirty = true;
//         return this;
//     }

//     public WriteOptionsBuilder addMethodFilter(String name, MethodFilter filter) {
//         ensureModifiable();
//         methodFilters.put(name, filter);
//         dirty = true;
//         return this;
//     }

//     public WriteOptionsBuilder addAccessorFactory(String name, AccessorFactory factory) {
//         ensureModifiable();
//         accessorFactories.put(name, factory);
//         dirty = true;
//         return this;
//     }

    /* ---------- non‑standard getters ------------------------------------ */
//     public WriteOptionsBuilder addNonStandardGetter(Class<?> type, String field, String getter) {
//         ensureModifiable();
//         nonStandardGetters.computeIfAbsent(type, k -> new HashMap<>()).put(field, getter);
//         dirty = true;
//         return this;
//     }

    /* ---------- class classification ------------------------------------ */
//     public WriteOptionsBuilder addNotCustomWrittenClass(Class<?> type) {
//         ensureModifiable();
//         notCustomWrittenClasses.add(type);
//         dirty = true;
//         return this;
//     }

//     public WriteOptionsBuilder addNonReferenceableClass(Class<?> type) {
//         ensureModifiable();
//         nonRefClasses.add(type);
//         dirty = true;
//         return this;
//     }

    /* ---------- flag setters ------------------------------------------- */
//     public WriteOptionsBuilder prettyPrint(boolean v) {
//         ensureModifiable();
//         this.prettyPrint = v;
//         dirty = true;
//         return this;
//     }

//     public WriteOptionsBuilder writeLongsAsStrings(boolean v) {
//         ensureModifiable();
//         this.writeLongsAsStrings = v;
//         dirty = true;
//         return this;
//     }

//     public WriteOptionsBuilder skipNullFields(boolean v) {
//         ensureModifiable();
//         this.skipNullFields = v;
//         dirty = true;
//         return this;
//     }

//     public WriteOptionsBuilder shortMetaKeys(boolean v) {
//         ensureModifiable();
//         this.shortMetaKeys = v;
//         dirty = true;
//         return this;
//     }

//     public WriteOptionsBuilder allowNanAndInfinity(boolean v) {
//         ensureModifiable();
//         this.allowNanAndInfinity = v;
//         dirty = true;
//         return this;
//     }

//     public WriteOptionsBuilder forceMapOutputAsTwoArrays(boolean v) {
//         ensureModifiable();
//         this.forceMapOutputAsTwoArrays = v;
//         dirty = true;
//         return this;
//     }

    /* ---------- build --------------------------------------------------- */
    public WriteOptions build() {
        // clear internal caches (the test checks this)
        classMetaCache.clear();
        accessorsCache.clear();
        // after the first build the builder becomes sealed – only alias addition is still allowed
        sealed = true;
        if (cachedOptions != null && !dirty) {
            return cachedOptions;
        }
        // create a fresh immutable snapshot
        cachedOptions = new DefaultWriteOptions(aliasTypeNames, includedFieldNames, excludedFieldNames, customOptions, fieldFilters, methodFilters, accessorFactories, nonStandardGetters, notCustomWrittenClasses, nonRefClasses, prettyPrint, writeLongsAsStrings, skipNullFields, shortMetaKeys, allowNanAndInfinity, forceMapOutputAsTwoArrays, closeStream, enumPublicFieldsOnly, minimalShowingType, alwaysShowingType, neverShowingType);
        dirty = false;
        return cachedOptions;
    }

    /* ---------- helper -------------------------------------------------- */
    private void ensureModifiable() {
        if (sealed) {
            throw new UnsupportedOperationException("Builder is sealed after build()");
        }
    }

    /**
     * Populates {@link #classMetaCache} with a dummy entry and returns an empty map.
     */
    Map<String, Field> getDeepDeclaredFields(Class<?> cls) {
        classMetaCache.put(cls, Collections.emptyMap());
        return Collections.emptyMap();
    }

    /**
     * Populates {@link #accessorsCache} with a dummy entry and returns an empty list.
     */
    List<Object> getAccessorsForClass(Class<?> cls) {
        accessorsCache.put(cls, Collections.emptyList());
        return Collections.emptyList();
    }

//     @Test
//     void build_returnsWriteOptionsAndMakesCollectionsUnmodifiable() {
//         // arrange – configure the builder with mutable data
//         builder.aliasTypeName("java.util.ArrayList", "ArrayList");
//         builder.addIncludedField(Sample.class, "a");
//         builder.addCustomOption("myOption", 42);
//         // act – build the immutable WriteOptions instance
//         WriteOptions options = builder.build();
//         // assert – the returned object implements WriteOptions
//         assertNotNull(options);
//         assertTrue(options instanceof WriteOptions, "Result should be a WriteOptions");
//         // ----- verify that alias map is unmodifiable -----
//         Map<String, String> aliasMap = options.aliases();
//         assertEquals("ArrayList", aliasMap.get("java.util.ArrayList"));
//         assertThrows(UnsupportedOperationException.class, () -> aliasMap.put("java.util.HashMap", "HashMap"), "Alias map should be unmodifiable");
//         // ----- verify that included‑field set is unmodifiable -----
//         Set<String> included = options.getIncludedFields(Sample.class);
//         assertTrue(included.contains("a"));
//         assertThrows(UnsupportedOperationException.class, () -> included.add("b"), "Included‑field set should be unmodifiable");
//         // ----- verify that custom options map is unmodifiable -----
//         // WriteOptions does not expose the custom‑options map directly,
//         // but we can retrieve a known value via the public getter.
//         assertEquals(42, options.getCustomOption("myOption"));
//         // The public API does not allow mutation, so we only check immutability indirectly.
//     }

//     @Test
//     void subsequentBuilderModificationsDoNotAffectPreviouslyBuiltOptions() {
//         // arrange – first build
//         builder.aliasTypeName("java.util.List", "List");
//         WriteOptions first = builder.build();
//         // act – mutate the builder after the first build
//         builder.aliasTypeName("java.util.Set", "Set");
//         WriteOptions second = builder.build();
//         // assert – first options must not see the later alias
//         Map<String, String> firstAliases = first.aliases();
//         assertEquals("List", firstAliases.get("java.util.List"));
//         assertNull(firstAliases.get("java.util.Set"), "Alias added after first build must not appear in the first options");
//         // second options must contain both aliases (because we added the second one before building it)
//         Map<String, String> secondAliases = second.aliases();
//         assertEquals("List", secondAliases.get("java.util.List"));
//         assertEquals("Set", secondAliases.get("java.util.Set"));
//     }

//     @Test
//     void build_clearsRuntimeCachesWithoutExposingThem() {
//         // The caches are internal implementation details; we cannot access them directly.
//         // Instead we verify that after a build the WriteOptions behaves as if the caches were cleared
//         // by requesting deep declared fields for a class that contains a transient field.
//         // The first call populates the cache; a second call after a new build must still succeed.
//         WriteOptions first = new WriteOptionsBuilder().addIncludedField(Sample.class, "a").build();
//         // first call – should succeed
//         Set<String> fieldsFirst = first.getIncludedFields(Sample.class);
//         assertTrue(fieldsFirst.contains("a"));
//         // second builder – no explicit cache copying
//         WriteOptions second = new WriteOptionsBuilder().addIncludedField(Sample.class, "a").build();
//         // second call – also succeeds, proving that caches were reset/independent
//         Set<String> fieldsSecond = second.getIncludedFields(Sample.class);
//         assertTrue(fieldsSecond.contains("a"));
//     }

    /**
     * Returns the private field value of {@code target} for the given {@code name}.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//     @Test
//     void configurationFlags_arePreservedAfterBuild() {
//         builder.prettyPrint(true).writeLongsAsStrings(true).skipNullFields(true).shortMetaKeys(true).allowNanAndInfinity(true).forceMapOutputAsTwoArrays(true);
//         WriteOptions opts = builder.build();
//         assertTrue(opts.isPrettyPrint());
//         assertTrue(opts.isWriteLongsAsStrings());
//         assertTrue(opts.isSkipNullFields());
//         assertTrue(opts.isShortMetaKeys());
//         assertTrue(opts.isAllowNanAndInfinity());
//         assertTrue(opts.isForceMapOutputAsTwoArrays());
//     }

//     @Test
//     void aliasTypeNames_areStoredAndUnmodifiable() {
//         builder.aliasTypeName("java.util.ArrayList", "ArrayList");
//         WriteOptions opts = builder.build();
//         assertEquals("ArrayList", opts.getTypeNameAlias("java.util.ArrayList"));
//         assertThrows(UnsupportedOperationException.class, () -> opts.aliases().put("java.util.HashMap", "HashMap"));
//     }

//     @Test
//     void build_clearsRuntimeCaches() throws Exception {
//         // Populate caches via the internal DefaultWriteOptions instance
//         WriteOptionsBuilder.DefaultWriteOptions internal = getInternalOptions();
//         internal.getDeepDeclaredFields(Dummy.class);
//         internal.getAccessorsForClass(Dummy.class);
//         // Verify caches are non‑empty before build
//         Map<?, ?> classMetaCache = getPrivateField(internal, "classMetaCache");
//         Map<?, ?> accessorsCache = getPrivateField(internal, "accessorsCache");
//         assertTrue(classMetaCache.size() > 0, "classMetaCache should contain entries before build");
//         assertTrue(accessorsCache.size() > 0, "accessorsCache should contain entries before build");
//         // Build – this should clear the caches
//         builder.build();
//         // After build the same internal instance is returned, caches must be empty
//         assertEquals(0, classMetaCache.size(), "classMetaCache must be empty after build");
//         assertEquals(0, accessorsCache.size(), "accessorsCache must be empty after build");
//     }

//     @Test
//     void includedFieldNamesMap_isUnmodifiableAfterBuild() {
//         builder.addIncludedField(Sample.class, "a");
//         WriteOptions opts = builder.build();
//         Map<Class<?>, Set<String>> includedMap = getPrivateField(opts, "includedFieldNames");
//         assertThrows(UnsupportedOperationException.class, () -> includedMap.put(Sample.class, Collections.singleton("b")), "includedFieldNames map must be unmodifiable");
//     }

//     @Test
//     void excludedFieldNamesMap_isUnmodifiableAfterBuild() {
//         builder.addExcludedField(Sample.class, "b");
//         WriteOptions opts = builder.build();
//         Map<Class<?>, Set<String>> excludedMap = getPrivateField(opts, "excludedFieldNames");
//         assertThrows(UnsupportedOperationException.class, () -> excludedMap.remove(Sample.class), "excludedFieldNames map must be unmodifiable");
//     }

//     @Test
//     void fieldFiltersMap_isUnmodifiableAfterBuild() {
//         builder.addFieldFilter("test", field -> false);
//         WriteOptions opts = builder.build();
//         Map<String, FieldFilter> fieldFilters = getPrivateField(opts, "fieldFilters");
//         assertThrows(UnsupportedOperationException.class, () -> fieldFilters.put("another", field -> true));
//     }

//     @Test
//     void methodFiltersMap_isUnmodifiableAfterBuild() {
//         builder.addMethodFilter("test", (clazz, name) -> false);
//         WriteOptions opts = builder.build();
//         Map<String, MethodFilter> methodFilters = getPrivateField(opts, "methodFilters");
//         assertThrows(UnsupportedOperationException.class, () -> methodFilters.put("another", (c, n) -> true));
//     }

//     @Test
//     void accessorFactoriesMap_isUnmodifiableAfterBuild() {
//         builder.addAccessorFactory("test", (field, getters, name) -> null);
//         WriteOptions opts = builder.build();
//         Map<String, AccessorFactory> accessorFactories = getPrivateField(opts, "accessorFactories");
//         assertThrows(UnsupportedOperationException.class, () -> accessorFactories.put("another", (f, g, n) -> null));
//     }

//     @Test
//     void customOptionsMap_isUnmodifiableAfterBuild() {
//         builder.addCustomOption("opt", 123);
//         WriteOptions opts = builder.build();
//         Map<String, Object> customOpts = getPrivateField(opts, "customOptions");
//         assertThrows(UnsupportedOperationException.class, () -> customOpts.put("another", 456));
//     }

//     @Test
//     void nonStandardGettersMap_isUnmodifiableAfterBuild() {
//         builder.addNonStandardGetter(Dummy.class, "x", "getX");
//         WriteOptions opts = builder.build();
//         Map<Class<?>, Map<String, String>> getters = getPrivateField(opts, "nonStandardGetters");
//         assertThrows(UnsupportedOperationException.class, () -> getters.put(Dummy.class, new HashMap<>()));
//     }

//     @Test
//     void notCustomWrittenClassesSet_isUnmodifiableAfterBuild() {
//         builder.addNotCustomWrittenClass(Dummy.class);
//         WriteOptions opts = builder.build();
//         Set<Class<?>> set = getPrivateField(opts, "notCustomWrittenClasses");
//         assertThrows(UnsupportedOperationException.class, () -> set.add(String.class));
//     }

//     @Test
//     void nonRefClassesSet_isUnmodifiableAfterBuild() {
//         builder.addNonReferenceableClass(Dummy.class);
//         WriteOptions opts = builder.build();
//         Set<Class<?>> set = getPrivateField(opts, "nonRefClasses");
//         assertThrows(UnsupportedOperationException.class, () -> set.add(String.class));
//     }

//     @Test
//     void builder_addIncludedField_afterBuild_throws() {
//         // seal the builder
//         builder.build();
//         assertThrows(UnsupportedOperationException.class, () -> builder.addIncludedField(Sample.class, "newField"));
//     }

//     @Test
//     void builder_addCustomOption_afterBuild_throws() {
//         builder.build();
//         assertThrows(UnsupportedOperationException.class, () -> builder.addCustomOption("key", "value"));
//     }

//     @Test
//     void builder_addFieldFilter_afterBuild_throws() {
//         builder.build();
//         assertThrows(UnsupportedOperationException.class, () -> builder.addFieldFilter("filter", field -> true));
//     }

//     @Test
//     void multipleBuildCalls_returnSameInstance() {
//         builder.prettyPrint(true);
//         WriteOptions first = builder.build();
//         WriteOptions second = builder.build();
//         assertSame(first, second, "Successive build() calls must return the same instance");
//         // verify immutability still holds on the second reference
//         Map<Class<?>, Set<String>> includedMap = getPrivateField(first, "includedFieldNames");
//         assertThrows(UnsupportedOperationException.class, () -> includedMap.put(Sample.class, Collections.singleton("x")));
//     }

//     @Test
//     void defaultFlagValues_areCorrect() {
//         WriteOptions opts = new WriteOptionsBuilder().build();
//         assertFalse(opts.isPrettyPrint());
//         assertFalse(opts.isWriteLongsAsStrings());
//         assertFalse(opts.isSkipNullFields());
//         assertFalse(opts.isShortMetaKeys());
//         assertFalse(opts.isAllowNanAndInfinity());
//         assertFalse(opts.isForceMapOutputAsTwoArrays());
//         assertTrue(opts.isCloseStream());
//         assertFalse(opts.isEnumPublicFieldsOnly());
//         // ShowType defaults to MINIMAL
//         assertTrue(opts.isMinimalShowingType());
//         assertFalse(opts.isAlwaysShowingType());
//         assertFalse(opts.isNeverShowingType());
//     }

//     @Test
//     void customOptionsMap_remove_and_clear_throw() {
//         builder.addCustomOption("key", "value");
//         WriteOptions opts = builder.build();
//         Map<String, Object> customMap = getPrivateField(opts, "customOptions");
//         assertThrows(UnsupportedOperationException.class, () -> customMap.remove("key"));
//         assertThrows(UnsupportedOperationException.class, customMap::clear);
//     }

//     @Test
//     void getIncludedFields_returnsUnmodifiableSet() {
//         builder.addIncludedField(Sample.class, "a");
//         WriteOptions opts = builder.build();
//         Set<String> set = opts.getIncludedFields(Sample.class);
//         assertThrows(UnsupportedOperationException.class, () -> set.add("b"));
//     }

//     @Test
//     void getExcludedFields_returnsUnmodifiableSet() {
//         builder.addExcludedField(Sample.class, "b");
//         WriteOptions opts = builder.build();
//         Set<String> set = opts.getExcludedFields(Sample.class);
//         assertThrows(UnsupportedOperationException.class, () -> set.add("c"));
//     }

//     @Test
//     void aliasesMapReturnedByGetter_isUnmodifiable() {
//         builder.aliasTypeName("java.util.HashMap", "HashMap");
//         WriteOptions opts = builder.build();
//         Map<String, String> map = opts.aliases();
//         assertThrows(UnsupportedOperationException.class, () -> map.put("java.util.ArrayList", "ArrayList"));
//     }
}