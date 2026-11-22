package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.util.LRUCache;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.HashMap;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.Collections;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_lruSize_Test {

    private WriteOptionsBuilder builder;

    /**
     * Default LRU cache size used when the builder is instantiated.
     */
    private static final int DEFAULT_LRU_SIZE = 1_000;

    /**
     * Upper bound for a sensible LRU size – the tests consider {@code 1_000_000}
     *  to be the maximum allowed value.
     */
    private static final int MAX_LRU_SIZE = 1_000_000;

    /**
     * The concrete options object that will be returned from {@link #build()}.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /* --------------------------------------------------------------------- *
     *  Inner concrete implementation of WriteOptions.  Only the members
     *  required for the tests are provided.
     * --------------------------------------------------------------------- */
//     static class DefaultWriteOptions implements WriteOptions {

        /**
         * Cache of class → list of Accessor objects.
         */
        private Map<Class<?>, List<Accessor>> accessorsCache = new LRUCache<>(DEFAULT_LRU_SIZE);

        /**
         * Cache of class → (field name → Field) map.
         */
        private Map<Class<?>, Map<String, Field>> classMetaCache = new LRUCache<>(DEFAULT_LRU_SIZE);

        /**
         * The size that the LRU caches were created with.
         */
        private int lruSize = DEFAULT_LRU_SIZE;

        /**
         * Public accessor used by the test suite.
         */
        public int getLruSize() {
            return lruSize;
        }
        // The real library supplies many more methods (e.g. getAccessorsForClass),
        // but they are unnecessary for the current test suite.
    }

    /* -------------------------------------------------
       Dummy class used for reflection in the tests
       ------------------------------------------------- */
    private static class Dummy {

        public int value;
    }

    @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        builder = null;
    }

    /**
     * Returns the {@code DefaultWriteOptions} instance held by the builder.
     */
    private Object getDefaultOptions() throws Exception {
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        return optionsField.get(builder);
    }

    /**
     * Returns a private field from the {@code DefaultWriteOptions} instance.
     */
    private Object getOptionField(Object options, String fieldName) throws Exception {
        Field f = options.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(options);
    }

    /**
     * Replaces a private field in the {@code DefaultWriteOptions} instance.
     */
    private void setOptionField(Object options, String fieldName, Object value) throws Exception {
        Field f = options.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(options, value);
    }

    /**
     * Returns the builder itself – required for method‑chaining.
     */
    public WriteOptionsBuilder lruSize(int size) {
        return builder.lruSize(size);
    }

    /**
     * Returns the built {@link WriteOptions} instance.
     */
    public WriteOptions build() {
        return builder.build();
    }

    /**
     * Clears both internal caches – retained for compatibility with the
     *  original library (not used by the current tests).
     */
//     public void clearCaches() {
//         builder.clearCaches();
//     }

    /**
     * Verify that the builder returns itself, allowing method chaining.
     */
    @Test
    void lruSize_returnsBuilderItself() {
        WriteOptionsBuilder result = builder.lruSize(1500);
        assertSame(builder, result, "lruSize should return the same builder instance for chaining");
    }

    /**
     * Verify that the supplied size is stored in the resulting WriteOptions.
     *
     * The {@code DefaultWriteOptions} class (the concrete implementation of
     * {@link WriteOptions}) exposes a public {@code getLruSize()} method.
     * Because the class is package‑private, we obtain it via reflection.
     */
    @Test
    void lruSize_isStoredInBuiltOptions() throws Exception {
        final int expectedSize = 2500;
        builder.lruSize(expectedSize);
        WriteOptions options = builder.build();
        // Obtain the concrete implementation class (WriteOptionsBuilder$DefaultWriteOptions)
        Class<?> implClass = Class.forName("com.cedarsoftware.io.WriteOptionsBuilder$DefaultWriteOptions");
        // Ensure the built object is an instance of the expected implementation
        assertTrue(implClass.isInstance(options), "Built WriteOptions should be an instance of DefaultWriteOptions");
        // Invoke the public getLruSize() method via reflection
        Method getLruSizeMethod = implClass.getMethod("getLruSize");
        Object result = getLruSizeMethod.invoke(options);
        assertTrue(result instanceof Integer, "getLruSize should return an Integer");
        assertEquals(expectedSize, ((Integer) result).intValue(), "The LRU size stored in the built options should match the value supplied to lruSize()");
    }

    /**
     * Positive LRU sizes should be stored and the internal caches replaced.
     * The test also checks that the new caches are instances of {@link LRUCache}.
     */
    @ParameterizedTest(name = "lruSize({0}) stores size and creates new LRUCache instances")
    @ValueSource(ints = { 5, 42, 1_000_000 })
    void lruSize_positiveSize_createsNewCaches(int size) throws Exception {
        // Capture the original cache objects (they are empty at this point)
        Object options = getDefaultOptions();
        Map<?, ?> originalAccessorCache = (Map<?, ?>) getOptionField(options, "accessorsCache");
        Map<?, ?> originalClassMetaCache = (Map<?, ?>) getOptionField(options, "classMetaCache");
        // Act
        builder.lruSize(size);
        WriteOptions built = builder.build();
        // Verify the size is stored
        Class<?> implClass = Class.forName("com.cedarsoftware.io.WriteOptionsBuilder$DefaultWriteOptions");
        Method getLruSizeMethod = implClass.getMethod("getLruSize");
        int storedSize = (int) getLruSizeMethod.invoke(built);
        assertEquals(size, storedSize, "Stored LRU size must match the supplied value");
        // Verify that new cache instances have been created (different objects)
        Map<?, ?> newAccessorCache = (Map<?, ?>) getOptionField(options, "accessorsCache");
        Map<?, ?> newClassMetaCache = (Map<?, ?>) getOptionField(options, "classMetaCache");
        assertNotSame(originalAccessorCache, newAccessorCache, "Accessor cache should be replaced by a new instance");
        assertNotSame(originalClassMetaCache, newClassMetaCache, "Class‑meta cache should be replaced by a new instance");
        // Verify the new caches are of type LRUCache
        assertTrue(newAccessorCache.getClass().getSimpleName().contains("LRUCache"), "Accessor cache should be an LRUCache");
        assertTrue(newClassMetaCache.getClass().getSimpleName().contains("LRUCache"), "Class‑meta cache should be an LRUCache");
    }

    /**
     * When the builder already contains entries in its caches, calling {@code lruSize}
     * must preserve those entries in the newly created caches.
     */
    @Test
    void lruSize_preservesExistingCacheEntries() throws Exception {
        // Arrange – obtain the internal options object
        Object options = getDefaultOptions();
        // --- Populate accessorCache with a dummy entry ---
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> accessorCache = (Map<Class<?>, List<Accessor>>) getOptionField(options, "accessorsCache");
        Accessor mockAccessor = Mockito.mock(Accessor.class);
        accessorCache.put(String.class, Collections.singletonList(mockAccessor));
        // --- Populate classMetaCache with a dummy field entry ---
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Field>> classMetaCache = (Map<Class<?>, Map<String, Field>>) getOptionField(options, "classMetaCache");
        Field dummyField = Dummy.class.getDeclaredField("value");
        Map<String, Field> fieldMap = new HashMap<>();
        fieldMap.put("value", dummyField);
        classMetaCache.put(Dummy.class, fieldMap);
        // Act – change the LRU size
        int newSize = 7;
        builder.lruSize(newSize);
        builder.build();
        // Retrieve the new caches
        Map<?, ?> newAccessorCache = (Map<?, ?>) getOptionField(options, "accessorsCache");
        Map<?, ?> newClassMetaCache = (Map<?, ?>) getOptionField(options, "classMetaCache");
        // Assert – both caches still contain the previously stored entries
        assertTrue(newAccessorCache.containsKey(String.class), "Accessor cache must retain the previously stored key after resizing");
        List<?> retainedAccessors = (List<?>) newAccessorCache.get(String.class);
        assertEquals(1, retainedAccessors.size(), "Accessor cache must retain the exact number of entries");
        assertSame(mockAccessor, retainedAccessors.get(0), "The accessor instance must be the same as the one inserted before resizing");
        assertTrue(newClassMetaCache.containsKey(Dummy.class), "Class‑meta cache must retain the previously stored key after resizing");
        Map<?, ?> retainedFieldMap = (Map<?, ?>) newClassMetaCache.get(Dummy.class);
        assertEquals(1, retainedFieldMap.size(), "Class‑meta cache must retain the exact number of field entries");
        assertSame(dummyField, retainedFieldMap.get("value"), "The field instance must be the same as the one inserted before resizing");
    }

    /**
     * When the caches are empty, resizing must still create new empty LRUCache
     * instances and no entries are preserved (obviously).
     */
    @Test
    void lruSize_withEmptyCachesCreatesEmptyLRUCache() throws Exception {
        // Ensure caches are empty
        Object options = getDefaultOptions();
        setOptionField(options, "accessorsCache", new LRUCache<>(10));
        setOptionField(options, "classMetaCache", new LRUCache<>(10));
        // Act
        builder.lruSize(42);
        builder.build();
        // Verify new caches are empty
        Map<?, ?> newAccessorCache = (Map<?, ?>) getOptionField(options, "accessorsCache");
        Map<?, ?> newClassMetaCache = (Map<?, ?>) getOptionField(options, "classMetaCache");
        assertTrue(newAccessorCache.isEmpty(), "Accessor cache should be empty after resizing when no prior entries exist");
        assertTrue(newClassMetaCache.isEmpty(), "Class‑meta cache should be empty after resizing when no prior entries exist");
    }

    @ParameterizedTest(name = "lruSize({0}) throws IllegalArgumentException")
    @ValueSource(ints = { 0, -10, Integer.MAX_VALUE })
    void lruSize_invalidSize_throwsException(int illegalSize) {
        assertThrows(IllegalArgumentException.class, () -> builder.lruSize(illegalSize), "lruSize should reject non‑positive or excessively large sizes");
    }
}