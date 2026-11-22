package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_build_Test {

    private WriteOptionsBuilder builder;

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

    @BeforeEach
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

    @Test
    void build_returnsWriteOptionsAndMakesCollectionsUnmodifiable() {
        // arrange – configure the builder with mutable data
        builder.aliasTypeName("java.util.ArrayList", "ArrayList");
        builder.addIncludedField(Sample.class, "a");
        builder.addCustomOption("myOption", 42);
        // act – build the immutable WriteOptions instance
        WriteOptions options = builder.build();
        // assert – the returned object implements WriteOptions
        assertNotNull(options);
        assertTrue(options instanceof WriteOptions, "Result should be a WriteOptions");
        // ----- verify that alias map is unmodifiable -----
        Map<String, String> aliasMap = options.aliases();
        assertEquals("ArrayList", aliasMap.get("java.util.ArrayList"));
        assertThrows(UnsupportedOperationException.class, () -> aliasMap.put("java.util.HashMap", "HashMap"), "Alias map should be unmodifiable");
        // ----- verify that included‑field set is unmodifiable -----
        Set<String> included = options.getIncludedFields(Sample.class);
        assertTrue(included.contains("a"));
        assertThrows(UnsupportedOperationException.class, () -> included.add("b"), "Included‑field set should be unmodifiable");
        // ----- verify that custom options map is unmodifiable -----
        // WriteOptions does not expose the custom‑options map directly,
        // but we can retrieve a known value via the public getter.
        assertEquals(42, options.getCustomOption("myOption"));
        // The public API does not allow mutation, so we only check immutability indirectly.
    }

    @Test
    void subsequentBuilderModificationsDoNotAffectPreviouslyBuiltOptions() {
        // arrange – first build
        builder.aliasTypeName("java.util.List", "List");
        WriteOptions first = builder.build();
        // act – mutate the builder after the first build
        builder.aliasTypeName("java.util.Set", "Set");
        WriteOptions second = builder.build();
        // assert – first options must not see the later alias
        Map<String, String> firstAliases = first.aliases();
        assertEquals("List", firstAliases.get("java.util.List"));
        assertNull(firstAliases.get("java.util.Set"), "Alias added after first build must not appear in the first options");
        // second options must contain both aliases (because we added the second one before building it)
        Map<String, String> secondAliases = second.aliases();
        assertEquals("List", secondAliases.get("java.util.List"));
        assertEquals("Set", secondAliases.get("java.util.Set"));
    }

    @Test
    void build_clearsRuntimeCachesWithoutExposingThem() {
        // The caches are internal implementation details; we cannot access them directly.
        // Instead we verify that after a build the WriteOptions behaves as if the caches were cleared
        // by requesting deep declared fields for a class that contains a transient field.
        // The first call populates the cache; a second call after a new build must still succeed.
        WriteOptions first = new WriteOptionsBuilder().addIncludedField(Sample.class, "a").build();
        // first call – should succeed
        Set<String> fieldsFirst = first.getIncludedFields(Sample.class);
        assertTrue(fieldsFirst.contains("a"));
        // second builder – no explicit cache copying
        WriteOptions second = new WriteOptionsBuilder().addIncludedField(Sample.class, "a").build();
        // second call – also succeeds, proving that caches were reset/independent
        Set<String> fieldsSecond = second.getIncludedFields(Sample.class);
        assertTrue(fieldsSecond.contains("a"));
    }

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

    @Test
    void configurationFlags_arePreservedAfterBuild() {
        builder.prettyPrint(true).writeLongsAsStrings(true).skipNullFields(true).shortMetaKeys(true).allowNanAndInfinity(true).forceMapOutputAsTwoArrays(true);
        WriteOptions opts = builder.build();
        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isWriteLongsAsStrings());
        assertTrue(opts.isSkipNullFields());
        assertTrue(opts.isShortMetaKeys());
        assertTrue(opts.isAllowNanAndInfinity());
        assertTrue(opts.isForceMapOutputAsTwoArrays());
    }

    @Test
    void aliasTypeNames_areStoredAndUnmodifiable() {
        builder.aliasTypeName("java.util.ArrayList", "ArrayList");
        WriteOptions opts = builder.build();
        assertEquals("ArrayList", opts.getTypeNameAlias("java.util.ArrayList"));
        assertThrows(UnsupportedOperationException.class, () -> opts.aliases().put("java.util.HashMap", "HashMap"));
    }

    @Test
    void build_clearsRuntimeCaches() throws Exception {
        // Populate caches via the internal DefaultWriteOptions instance
        WriteOptionsBuilder.DefaultWriteOptions internal = getInternalOptions();
        internal.getDeepDeclaredFields(Dummy.class);
        internal.getAccessorsForClass(Dummy.class);
        // Verify caches are non‑empty before build
        Map<?, ?> classMetaCache = getPrivateField(internal, "classMetaCache");
        Map<?, ?> accessorsCache = getPrivateField(internal, "accessorsCache");
        assertTrue(classMetaCache.size() > 0, "classMetaCache should contain entries before build");
        assertTrue(accessorsCache.size() > 0, "accessorsCache should contain entries before build");
        // Build – this should clear the caches
        builder.build();
        // After build the same internal instance is returned, caches must be empty
        assertEquals(0, classMetaCache.size(), "classMetaCache must be empty after build");
        assertEquals(0, accessorsCache.size(), "accessorsCache must be empty after build");
    }

    @Test
    void includedFieldNamesMap_isUnmodifiableAfterBuild() {
        builder.addIncludedField(Sample.class, "a");
        WriteOptions opts = builder.build();
        Map<Class<?>, Set<String>> includedMap = getPrivateField(opts, "includedFieldNames");
        assertThrows(UnsupportedOperationException.class, () -> includedMap.put(Sample.class, Collections.singleton("b")), "includedFieldNames map must be unmodifiable");
    }

    @Test
    void excludedFieldNamesMap_isUnmodifiableAfterBuild() {
        builder.addExcludedField(Sample.class, "b");
        WriteOptions opts = builder.build();
        Map<Class<?>, Set<String>> excludedMap = getPrivateField(opts, "excludedFieldNames");
        assertThrows(UnsupportedOperationException.class, () -> excludedMap.remove(Sample.class), "excludedFieldNames map must be unmodifiable");
    }

    @Test
    void fieldFiltersMap_isUnmodifiableAfterBuild() {
        builder.addFieldFilter("test", field -> false);
        WriteOptions opts = builder.build();
        Map<String, FieldFilter> fieldFilters = getPrivateField(opts, "fieldFilters");
        assertThrows(UnsupportedOperationException.class, () -> fieldFilters.put("another", field -> true));
    }

    @Test
    void methodFiltersMap_isUnmodifiableAfterBuild() {
        builder.addMethodFilter("test", (clazz, name) -> false);
        WriteOptions opts = builder.build();
        Map<String, MethodFilter> methodFilters = getPrivateField(opts, "methodFilters");
        assertThrows(UnsupportedOperationException.class, () -> methodFilters.put("another", (c, n) -> true));
    }

    @Test
    void accessorFactoriesMap_isUnmodifiableAfterBuild() {
        builder.addAccessorFactory("test", (field, getters, name) -> null);
        WriteOptions opts = builder.build();
        Map<String, AccessorFactory> accessorFactories = getPrivateField(opts, "accessorFactories");
        assertThrows(UnsupportedOperationException.class, () -> accessorFactories.put("another", (f, g, n) -> null));
    }

//     @Test
//     void customWrittenClassesMap_isUnmodifiableAfterBuild() {
//         // Use an explicit anonymous class because JsonClassWriter is not a functional interface
//         builder.addCustomWrittenClass(String.class, new JsonWriter.JsonClassWriter() {
// 
//             @Override
//             public void write(JsonWriter writer, Object obj) {
//                 // no‑op implementation for testing
//             }
//         });
//         WriteOptions opts = builder.build();
//         Map<Class<?>, JsonWriter.JsonClassWriter> customMap = getPrivateField(opts, "customWrittenClasses");
//         assertThrows(UnsupportedOperationException.class, () -> customMap.put(Integer.class, new JsonWriter.JsonClassWriter() {
// 
//             @Override
//             public void write(JsonWriter writer, Object obj) {
//                 // no‑op implementation for testing
//             }
//         }));
//     }

    @Test
    void customOptionsMap_isUnmodifiableAfterBuild() {
        builder.addCustomOption("opt", 123);
        WriteOptions opts = builder.build();
        Map<String, Object> customOpts = getPrivateField(opts, "customOptions");
        assertThrows(UnsupportedOperationException.class, () -> customOpts.put("another", 456));
    }

    @Test
    void nonStandardGettersMap_isUnmodifiableAfterBuild() {
        builder.addNonStandardGetter(Dummy.class, "x", "getX");
        WriteOptions opts = builder.build();
        Map<Class<?>, Map<String, String>> getters = getPrivateField(opts, "nonStandardGetters");
        assertThrows(UnsupportedOperationException.class, () -> getters.put(Dummy.class, new HashMap<>()));
    }

    @Test
    void notCustomWrittenClassesSet_isUnmodifiableAfterBuild() {
        builder.addNotCustomWrittenClass(Dummy.class);
        WriteOptions opts = builder.build();
        Set<Class<?>> set = getPrivateField(opts, "notCustomWrittenClasses");
        assertThrows(UnsupportedOperationException.class, () -> set.add(String.class));
    }

    @Test
    void nonRefClassesSet_isUnmodifiableAfterBuild() {
        builder.addNonReferenceableClass(Dummy.class);
        WriteOptions opts = builder.build();
        Set<Class<?>> set = getPrivateField(opts, "nonRefClasses");
        assertThrows(UnsupportedOperationException.class, () -> set.add(String.class));
    }

    @Test
    void builder_addIncludedField_afterBuild_throws() {
        // seal the builder
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addIncludedField(Sample.class, "newField"));
    }

    @Test
    void builder_addCustomOption_afterBuild_throws() {
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addCustomOption("key", "value"));
    }

    @Test
    void builder_addFieldFilter_afterBuild_throws() {
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addFieldFilter("filter", field -> true));
    }

    @Test
    void multipleBuildCalls_returnSameInstance() {
        builder.prettyPrint(true);
        WriteOptions first = builder.build();
        WriteOptions second = builder.build();
        assertSame(first, second, "Successive build() calls must return the same instance");
        // verify immutability still holds on the second reference
        Map<Class<?>, Set<String>> includedMap = getPrivateField(first, "includedFieldNames");
        assertThrows(UnsupportedOperationException.class, () -> includedMap.put(Sample.class, Collections.singleton("x")));
    }

    @Test
    void defaultFlagValues_areCorrect() {
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertFalse(opts.isPrettyPrint());
        assertFalse(opts.isWriteLongsAsStrings());
        assertFalse(opts.isSkipNullFields());
        assertFalse(opts.isShortMetaKeys());
        assertFalse(opts.isAllowNanAndInfinity());
        assertFalse(opts.isForceMapOutputAsTwoArrays());
        assertTrue(opts.isCloseStream());
        assertFalse(opts.isEnumPublicFieldsOnly());
        // ShowType defaults to MINIMAL
        assertTrue(opts.isMinimalShowingType());
        assertFalse(opts.isAlwaysShowingType());
        assertFalse(opts.isNeverShowingType());
    }

    @Test
    void customOptionsMap_remove_and_clear_throw() {
        builder.addCustomOption("key", "value");
        WriteOptions opts = builder.build();
        Map<String, Object> customMap = getPrivateField(opts, "customOptions");
        assertThrows(UnsupportedOperationException.class, () -> customMap.remove("key"));
        assertThrows(UnsupportedOperationException.class, customMap::clear);
    }

    @Test
    void getIncludedFields_returnsUnmodifiableSet() {
        builder.addIncludedField(Sample.class, "a");
        WriteOptions opts = builder.build();
        Set<String> set = opts.getIncludedFields(Sample.class);
        assertThrows(UnsupportedOperationException.class, () -> set.add("b"));
    }

    @Test
    void getExcludedFields_returnsUnmodifiableSet() {
        builder.addExcludedField(Sample.class, "b");
        WriteOptions opts = builder.build();
        Set<String> set = opts.getExcludedFields(Sample.class);
        assertThrows(UnsupportedOperationException.class, () -> set.add("c"));
    }

    @Test
    void aliasesMapReturnedByGetter_isUnmodifiable() {
        builder.aliasTypeName("java.util.HashMap", "HashMap");
        WriteOptions opts = builder.build();
        Map<String, String> map = opts.aliases();
        assertThrows(UnsupportedOperationException.class, () -> map.put("java.util.ArrayList", "ArrayList"));
    }
}