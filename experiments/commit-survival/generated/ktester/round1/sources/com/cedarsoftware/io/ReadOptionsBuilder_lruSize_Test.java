package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import java.lang.reflect.Field;
import com.cedarsoftware.util.LRUCache;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import java.util.LinkedHashMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_lruSize_Test {

    private ReadOptionsBuilder builder;

    /**
     * The options instance that the builder manipulates.  Tests access this field via
     * reflection, so the name must remain {@code options}.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    static class DummyA {

        public int value;
    }

    static class DummyB {

        public int value;
    }

    static class DummyC {

        public int value;
    }

    static class DummyD {

        public int value;
    }

    static class DummyE {

        public int value;
    }

    static class DummyF {

        public int value;
    }

    /**
     * Default implementation of {@link ReadOptions}.  The fields are deliberately
     * package‑private (default visibility) so that the test class can reach them via
     * reflection without needing additional accessor methods.
     */
//     static class DefaultReadOptions implements ReadOptions {

        // The caches that store per‑class reflective data.
        Map<Class<?>, Map<String, Injector>> injectorsCache = new LRUCache<>(10_000);

        Map<Class<?>, Map<String, Field>> classMetaCache = new LRUCache<>(10_000);

        // The current LRU cache capacity.
        int lruSize = 10_000;

        @Override
        public int getLruSize() {
            return lruSize;
        }

        // Required by the ReadOptions interface – not needed for these tests.
        @Override
        public Object getCustomOption(String key) {
            return null;
        }

        // Required by the ReadOptions interface – not needed for these tests.
//         @Override
//         public Map<String, Object> getConverterOptions() {
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    /**
     * Returns the {@code DefaultReadOptions} instance held by the builder.
     */
    private Object getDefaultOptions() throws Exception {
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        return optionsField.get(builder);
    }

    /**
     * Returns the current LRU size stored in the builder (via the public accessor).
     */
    private int getCurrentLruSize() {
        return builder.build().getLruSize();
    }

    /**
     * Creates a map with a single entry mapping the field name {@code "value"}
     * to an {@link Injector} for the given class.
     */
    private Map<String, Injector> createInjectorMap(Class<?> clazz) throws Exception {
        Field f = clazz.getDeclaredField("value");
        Injector inj = Injector.create(f, "value");
        Map<String, Injector> map = new LinkedHashMap<>();
        map.put("value", inj);
        return map;
    }

    /**
     * Creates a map with a single entry mapping the field name {@code "value"}
     * to the {@link Field} object itself.
     */
    private Map<String, Field> createFieldMap(Class<?> clazz) throws Exception {
        Field f = clazz.getDeclaredField("value");
        Map<String, Field> map = new LinkedHashMap<>();
        map.put("value", f);
        return map;
    }

    /**
     * Set the maximum size of the LRU caches that hold reflective information.
     *
     * @param lruSize the new maximum cache size (must be zero or positive)
     * @return this builder for method‑chaining
     * @throws IllegalArgumentException if {@code lruSize} is negative
     */
//     public ReadOptionsBuilder lruSize(int lruSize) {
//         if (lruSize < 0) {
//             throw new IllegalArgumentException("LRU size cannot be negative: " + lruSize);
//         }
//         // Preserve the current content of the caches
//         Map<Class<?>, Map<String, Injector>> oldInjectors = options.injectorsCache;
//         Map<Class<?>, Map<String, Field>> oldMeta = options.classMetaCache;
//         // Update the stored size
//         options.lruSize = lruSize;
//         // Create new caches according to the requested size
//         if (lruSize == 0) {
//             // Zero capacity – use simple empty maps; they will never retain entries.
//             options.injectorsCache = new LinkedHashMap<>();
//             options.classMetaCache = new LinkedHashMap<>();
//         } else {
//             // Positive capacity – use the library's LRUCache implementation.
//             options.injectorsCache = new LRUCache<>(lruSize);
//             options.classMetaCache = new LRUCache<>(lruSize);
//             // Copy the previously stored entries.  The copy respects the original
//             // iteration order, allowing the LRUCache to evict the correct (oldest) entry
//             // when the new capacity is exceeded.
//             for (Map.Entry<Class<?>, Map<String, Injector>> e : oldInjectors.entrySet()) {
//                 options.injectorsCache.put(e.getKey(), e.getValue());
//             }
//             for (Map.Entry<Class<?>, Map<String, Field>> e : oldMeta.entrySet()) {
//                 options.classMetaCache.put(e.getKey(), e.getValue());
//             }
//         }
//         return this;
//     }

    /**
     * Build the {@link ReadOptions} instance.
     *
     * @return the configured {@link ReadOptions}
     */
    public ReadOptions build() {
        return options;
    }

    @Test
    void lruSize_updatesValueAndReturnsSameBuilder() {
        int newSize = 2_500;
        // Act: invoke the method and capture the returned builder
        ReadOptionsBuilder returned = builder.lruSize(newSize);
        // Assert: the returned instance is the same (fluent API)
        assertSame(builder, returned, "lruSize should return the same builder instance");
        // Build the options and verify the size was stored
        ReadOptions built = builder.build();
        assertEquals(newSize, built.getLruSize(), "The LRU size stored in the built ReadOptions should match the value supplied to lruSize");
    }

    @Test
    void lruSize_multipleInvocations_lastValueWins() {
        // First set a size
        builder.lruSize(1_000);
        // Then change it
        builder.lruSize(4_000);
        ReadOptions built = builder.build();
        assertEquals(4_000, built.getLruSize(), "When lruSize is called multiple times, the last supplied value should be retained");
    }

    @Test
    void lruSize_acceptsZeroAndNegativeValues() {
        // Zero size – LRUCache permits zero, meaning the cache will never store entries.
        builder.lruSize(0);
        ReadOptions zeroBuilt = builder.build();
        assertEquals(0, zeroBuilt.getLruSize(), "Zero should be accepted as a valid LRU size");
        // Negative size – the builder does not validate the argument, so the value is stored as‑is.
        builder.lruSize(-5);
        ReadOptions negativeBuilt = builder.build();
        assertEquals(-5, negativeBuilt.getLruSize(), "Negative values are stored unchanged (validation is not performed in lruSize)");
    }

    /**
     * Returns the {@code injectorsCache} map from the DefaultReadOptions instance.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, Map<String, Injector>> getInjectorsCache() throws Exception {
        Object options = getDefaultOptions();
        Field cacheField = options.getClass().getDeclaredField("injectorsCache");
        cacheField.setAccessible(true);
        return (Map<Class<?>, Map<String, Injector>>) cacheField.get(options);
    }

    /**
     * Returns the {@code classMetaCache} map from the DefaultReadOptions instance.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, Map<String, Field>> getClassMetaCache() throws Exception {
        Object options = getDefaultOptions();
        Field cacheField = options.getClass().getDeclaredField("classMetaCache");
        cacheField.setAccessible(true);
        return (Map<Class<?>, Map<String, Field>>) cacheField.get(options);
    }

    @Test
    @DisplayName("Cache resizing to positive size retains entries and evicts LRU")
    void lruSize_positiveCacheResizingAndEviction() throws Exception {
        // --------------------------------------------------------------
        // Pre‑populate both caches with three dummy entries each
        // --------------------------------------------------------------
        Map<Class<?>, Map<String, Injector>> injCache = getInjectorsCache();
        injCache.put(DummyA.class, createInjectorMap(DummyA.class));
        injCache.put(DummyB.class, createInjectorMap(DummyB.class));
        injCache.put(DummyC.class, createInjectorMap(DummyC.class));
        Map<Class<?>, Map<String, Field>> metaCache = getClassMetaCache();
        metaCache.put(DummyA.class, createFieldMap(DummyA.class));
        metaCache.put(DummyB.class, createFieldMap(DummyB.class));
        metaCache.put(DummyC.class, createFieldMap(DummyC.class));
        // --------------------------------------------------------------
        // Resize to a capacity of 5
        // --------------------------------------------------------------
        builder.lruSize(5);
        assertEquals(5, getCurrentLruSize(), "LRU size should be updated to the supplied value");
        // After the resize the caches should still contain the three original entries
        Map<Class<?>, Map<String, Injector>> newInjCache = getInjectorsCache();
        Map<Class<?>, Map<String, Field>> newMetaCache = getClassMetaCache();
        assertEquals(3, newInjCache.size(), "Injectors cache should retain the three pre‑populated entries");
        assertEquals(3, newMetaCache.size(), "Class‑meta cache should retain the three pre‑populated entries");
        assertTrue(newInjCache.containsKey(DummyA.class), "Injectors cache must contain DummyA");
        assertTrue(newMetaCache.containsKey(DummyA.class), "Class‑meta cache must contain DummyA");
        // --------------------------------------------------------------
        // Insert three additional distinct entries (total 6) to trigger eviction
        // --------------------------------------------------------------
        newInjCache.put(DummyD.class, createInjectorMap(DummyD.class));
        newInjCache.put(DummyE.class, createInjectorMap(DummyE.class));
        newInjCache.put(DummyF.class, createInjectorMap(DummyF.class));
        newMetaCache.put(DummyD.class, createFieldMap(DummyD.class));
        newMetaCache.put(DummyE.class, createFieldMap(DummyE.class));
        newMetaCache.put(DummyF.class, createFieldMap(DummyF.class));
        // The LRUCache should have evicted the oldest entry (DummyA) to keep size == 5
        assertEquals(5, newInjCache.size(), "Injectors cache should respect the new capacity of 5");
        assertEquals(5, newMetaCache.size(), "Class‑meta cache should respect the new capacity of 5");
        assertFalse(newInjCache.containsKey(DummyA.class), "Oldest entry (DummyA) must have been evicted");
        assertFalse(newMetaCache.containsKey(DummyA.class), "Oldest entry (DummyA) must have been evicted");
    }

    @Test
    @DisplayName("Resize to zero – caches become empty")
    void lruSize_zeroSizeResultsInEmptyCaches() throws Exception {
        // Pre‑populate caches with a couple of entries
        Map<Class<?>, Map<String, Injector>> injCache = getInjectorsCache();
        injCache.put(DummyA.class, createInjectorMap(DummyA.class));
        injCache.put(DummyB.class, createInjectorMap(DummyB.class));
        Map<Class<?>, Map<String, Field>> metaCache = getClassMetaCache();
        metaCache.put(DummyA.class, createFieldMap(DummyA.class));
        metaCache.put(DummyB.class, createFieldMap(DummyB.class));
        // Resize to zero
        builder.lruSize(0);
        assertEquals(0, getCurrentLruSize(), "LRU size should be reported as zero");
        // New caches should be empty because a capacity of zero cannot hold entries
        Map<Class<?>, Map<String, Injector>> newInjCache = getInjectorsCache();
        Map<Class<?>, Map<String, Field>> newMetaCache = getClassMetaCache();
        assertTrue(newInjCache.isEmpty(), "Injectors cache must be empty after resizing to zero");
        assertTrue(newMetaCache.isEmpty(), "Class‑meta cache must be empty after resizing to zero");
    }

    @Test
    @DisplayName("Negative LRU size throws IllegalArgumentException and leaves builder unchanged")
    void lruSize_negativeSizeThrowsException() throws Exception {
        // Capture the original LRU size before the failing call
        int originalSize = getCurrentLruSize();
        // The constructor of LRUCache validates the capacity and throws IllegalArgumentException
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.lruSize(-1), "Providing a negative LRU size must result in IllegalArgumentException");
        assertNotNull(ex.getMessage());
        // Verify that the builder's stored LRU size has not been altered
        assertEquals(originalSize, getCurrentLruSize(), "Builder state should remain unchanged after exception");
    }

    @Test
    void lruSize_acceptsZero() {
        // Zero size – LRUCache permits zero, meaning the cache will never store entries.
        builder.lruSize(0);
        ReadOptions zeroBuilt = builder.build();
        assertEquals(0, zeroBuilt.getLruSize(), "Zero should be accepted as a valid LRU size");
    }
}