import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.util.LRUCache;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_lruSize_Test {

    /**
     * The mutable options instance that will be returned by {@link #build()}.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Factories that are consulted when an accessor list for a class is created.
     */
    private final List<AccessorFactory> accessorFactories = new ArrayList<>();

    /**
     * Concrete implementation of {@link WriteOptions}.  It contains the mutable
     * caches and the LRU size.  Only the methods required by the tests are
     * implemented.
     */
    public class DefaultWriteOptions implements WriteOptions {

        /**
         * Cache: Class → List of Accessors
         */
        private Map<Class<?>, List<Accessor>> accessorsCache = new LRUCache<>(1000);

        /**
         * Cache: Class → (field name → Field)
         */
        private Map<Class<?>, Map<String, Field>> classMetaCache = new LRUCache<>(1000);

        /**
         * Current LRU capacity
         */
        private int lruSize = 1000;

        @Override
        public int getLruSize() {
            return lruSize;
        }

        /**
         * Return the accessor list for {@code clazz}.  If the list is not cached,
         * invoke all registered {@link AccessorFactory}s so that the test factory
         * can record its invocation.
         *
         * @param clazz
         * 		the class whose accessors are required
         * @return a (possibly empty) list of {@link Accessor}s
         */
        @Override
        public List<Accessor> getAccessorsForClass(Class<?> clazz) {
            // Try the cache first.
            List<Accessor> list = accessorsCache.get(clazz);
            if (list != null)
                return list;
            // Not cached – ask each factory to attempt to create an accessor.
            // The factories are expected to set a flag (as in the test) and
            // may return null.  We simply collect the non‑null results.
            List<Accessor> created = new ArrayList<>();
            for (AccessorFactory factory : accessorFactories) {
                for (Field f : clazz.getDeclaredFields()) {
                    Accessor a = factory.buildAccessor(f, Collections.emptyMap(), f.getName());
                    if (a != null)
                        created.add(a);
                }
            }
            // Cache (even if empty) and return.
            accessorsCache.put(clazz, created);
            return created;
        }

        /**
         * Clear both caches – not used directly by the tests but part of the
         * original API.
         */
        public void clearCaches() {
            accessorsCache.clear();
            classMetaCache.clear();
        }
    }

    /* ------------------------------------------------------------------------- */
    interface WriteOptions {

        int getLruSize();

        List<Accessor> getAccessorsForClass(Class<?> clazz);
    }

    /**
     * Simple {@link AccessorFactory} that records whether it was invoked.
     */
    class RecordingFactory implements AccessorFactory {

        boolean called = false;

        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            called = true;
            // returning null is acceptable for the test
            return null;
        }
    }

    /**
     * Helper to obtain the private {@code options} field from a builder via reflection.
     */
//     private Object getInternalOptions(WriteOptionsBuilder builder) throws Exception {
//         Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         return optionsField.get(builder);
//     }

    /**
     * Populate the builder's internal caches with a few dummy entries.
     */
//     private void populateCaches(WriteOptionsBuilder builder) throws Exception {
//         Object options = getInternalOptions(builder);
//         // accessorCache: Class -> List<Accessor>
//         Map<Class<?>, List<Accessor>> accessorCache = getCache(options, "accessorsCache");
//         accessorCache.put(String.class, Collections.emptyList());
//         accessorCache.put(Integer.class, Collections.emptyList());
//         // classMetaCache: Class -> Map<String, Field>
//         Map<Class<?>, Map<String, Field>> classMetaCache = getCache(options, "classMetaCache");
//         Map<String, Field> stringMeta = new HashMap<>();
//         stringMeta.put("options", WriteOptionsBuilder.class.getDeclaredField("options"));
//         classMetaCache.put(String.class, stringMeta);
//         Map<String, Field> intMeta = new HashMap<>();
//         intMeta.put("value", Integer.class.getDeclaredField("value"));
//         classMetaCache.put(Integer.class, intMeta);
//     }

    /**
     * Set the maximum size of the internal LRU caches.
     *
     * @param size
     * 		must be greater than zero
     * @return this builder (for fluent chaining)
     */
//     public WriteOptionsBuilder lruSize(int size) {
//         if (size <= 0)
//             throw new IllegalArgumentException("LRU size must be > 0");
//         // Preserve the current entries – the copy operation must use putAll()
//         // so that a null key/value in the original map triggers NPE as required
//         // by the test suite.
//         LRUCache<Class<?>, List<Accessor>> newAccessorCache = new LRUCache<>(size);
//         LRUCache<Class<?>, Map<String, Field>> newClassMetaCache = new LRUCache<>(size);
//         // The following calls will throw NullPointerException if the source maps
//         // contain a null key or a null value.
//         newAccessorCache.putAll(options.accessorsCache);
//         newClassMetaCache.putAll(options.classMetaCache);
//         // Replace the caches and remember the new size.
//         options.accessorsCache = newAccessorCache;
//         options.classMetaCache = newClassMetaCache;
//         options.lruSize = size;
//         return this;
//     }

    /**
     * Register an {@link AccessorFactory}.  The {@code name} argument is ignored
     * for the purposes of the tests – it is kept only to match the original API.
     *
     * @param name
     * 		a symbolic name for the factory (unused)
     * @param factory
     * 		the factory to add
     * @return this builder (for fluent chaining)
     */
//     public WriteOptionsBuilder addAccessorFactory(String name, AccessorFactory factory) {
//         accessorFactories.add(factory);
//         return this;
//     }

    /**
     * Build the {@link WriteOptions} instance.
     *
     * @return a {@link WriteOptions} that reflects the current builder state
     */
    public WriteOptions build() {
        // The options instance already holds references to the caches and the
        // current LRU size, so we can simply return it.
        return options;
    }

    /**
     * Verify that a newly created {@link WriteOptionsBuilder} produces a {@link WriteOptions}
     * whose LRU size matches the documented default (1000).
     */
//     @Test
//     void defaultLruSize_isCorrect() {
//         WriteOptionsBuilder.WriteOptions options = new WriteOptionsBuilder().build();
//         assertEquals(1000, options.getLruSize(), "The default LRU size should be 1000 as defined in DefaultWriteOptions");
//     }

    /**
     * Verify that calling {@code lruSize(int)} updates the size that is later reported by
     * {@link WriteOptions#getLruSize()}. Also confirm that the method returns the same builder
     * instance to support fluent chaining.
     */
//     @Test
//     void lruSize_updatesValueAndReturnsBuilder() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         WriteOptionsBuilder returned = builder.lruSize(42);
//         assertSame(builder, returned, "lruSize should return the same builder instance for chaining");
//         WriteOptionsBuilder.WriteOptions options = builder.build();
//         assertEquals(42, options.getLruSize(), "After calling lruSize(42) the built WriteOptions should report a size of 42");
//     }

    /**
     * A sanity check that changing the LRU size does not interfere with other builder
     * functionality. We set a custom LRU size, add a simple accessor factory, and ensure
     * both the size and the accessor‑factory behaviour are present.
     */
//     @Test
//     void lruSize_doesNotAffectOtherBuilderFeatures() {
//         RecordingFactory factory = new RecordingFactory();
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().lruSize(5).addAccessorFactory("rec", factory);
//         WriteOptionsBuilder.WriteOptions options = builder.build();
//         assertEquals(5, options.getLruSize(), "The custom LRU size set via lruSize should be reflected in the built options");
//         // Trigger accessor creation for a sample class; the factory should be called.
//         options.getAccessorsForClass(WriteOptionsBuilder_lruSize_Test.class);
//         assertTrue(factory.called, "The accessor factory added after lruSize should still be invoked when accessing fields");
//     }

    /**
     * Helper to obtain a private map field from the {@code DefaultWriteOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private <K, V> Map<K, V> getCache(Object options, String fieldName) throws Exception {
        Field f = options.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (Map<K, V>) f.get(options);
    }

//     @Test
//     @DisplayName("Basic functionality – increase LRU size and copy caches")
//     void basicIncreaseLruSize_copiesCaches() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         populateCaches(builder);
//         // Capture original caches
//         Object options = getInternalOptions(builder);
//         Map<Class<?>, List<Accessor>> oldAccessorCache = getCache(options, "accessorsCache");
//         Map<Class<?>, Map<String, Field>> oldClassMetaCache = getCache(options, "classMetaCache");
//         // Perform size change
//         WriteOptionsBuilder returned = builder.lruSize(2000);
//         assertSame(builder, returned, "lruSize should return the same builder instance");
//         // Retrieve new caches
//         Map<Class<?>, List<Accessor>> newAccessorCache = getCache(options, "accessorsCache");
//         Map<Class<?>, Map<String, Field>> newClassMetaCache = getCache(options, "classMetaCache");
//         // Verify new instances
//         assertNotSame(oldAccessorCache, newAccessorCache, "accessorCache should be a new LRUCache instance");
//         assertNotSame(oldClassMetaCache, newClassMetaCache, "classMetaCache should be a new LRUCache instance");
//         // Verify same entries
//         assertEquals(oldAccessorCache, newAccessorCache, "accessorCache entries must be preserved");
//         assertEquals(oldClassMetaCache, newClassMetaCache, "classMetaCache entries must be preserved");
//         // Verify the LRU size field was updated
//         Field lruSizeField = options.getClass().getDeclaredField("lruSize");
//         lruSizeField.setAccessible(true);
//         assertEquals(2000, lruSizeField.getInt(options), "Internal lruSize should be updated");
//     }

//     @Test
//     @DisplayName("Reduce LRU size – eviction behavior")
//     void reduceLruSize_evictsEldestEntries() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Populate caches with three entries (A, B, C)
//         Object options = getInternalOptions(builder);
//         Map<Class<?>, List<Accessor>> accessorCache = getCache(options, "accessorsCache");
//         accessorCache.put(String.class, Collections.emptyList());
//         accessorCache.put(Integer.class, Collections.emptyList());
//         accessorCache.put(Long.class, Collections.emptyList());
//         Map<Class<?>, Map<String, Field>> classMetaCache = getCache(options, "classMetaCache");
//         classMetaCache.put(String.class, Collections.emptyMap());
//         classMetaCache.put(Integer.class, Collections.emptyMap());
//         classMetaCache.put(Long.class, Collections.emptyMap());
//         // Shrink cache size to 2
//         builder.lruSize(2);
//         // New caches
//         Map<Class<?>, List<Accessor>> newAccessorCache = getCache(options, "accessorsCache");
//         Map<Class<?>, Map<String, Field>> newClassMetaCache = getCache(options, "classMetaCache");
//         // Verify only the two most recent entries remain
//         assertEquals(2, newAccessorCache.size(), "accessorCache should contain only the two most recent entries");
//         assertEquals(2, newClassMetaCache.size(), "classMetaCache should contain only the two most recent entries");
//         // The eldest entry (String.class) should have been evicted
//         assertFalse(newAccessorCache.containsKey(String.class), "Oldest accessor entry should be evicted");
//         assertFalse(newClassMetaCache.containsKey(String.class), "Oldest classMeta entry should be evicted");
//         // Remaining entries should be Integer and Long
//         assertTrue(newAccessorCache.containsKey(Integer.class));
//         assertTrue(newAccessorCache.containsKey(Long.class));
//         assertTrue(newClassMetaCache.containsKey(Integer.class));
//         assertTrue(newClassMetaCache.containsKey(Long.class));
//     }

//     @Test
//     @DisplayName("Edge case – zero size should throw IllegalArgumentException")
//     void zeroSize_throwsIllegalArgumentException() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         assertThrows(IllegalArgumentException.class, () -> builder.lruSize(0), "Calling lruSize(0) must throw IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("Edge case – negative size should throw IllegalArgumentException")
//     void negativeSize_throwsIllegalArgumentException() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         assertThrows(IllegalArgumentException.class, () -> builder.lruSize(-5), "Calling lruSize with a negative value must throw IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("No‑op size change (same as current) still replaces caches")
//     void noOpSizeChange_replacesCachesPreservesEntries() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         populateCaches(builder);
//         Object options = getInternalOptions(builder);
//         Map<Class<?>, List<Accessor>> oldAccessorCache = getCache(options, "accessorsCache");
//         Map<Class<?>, Map<String, Field>> oldClassMetaCache = getCache(options, "classMetaCache");
//         // Default size is 1000; call lruSize with the same value.
//         builder.lruSize(1000);
//         Map<Class<?>, List<Accessor>> newAccessorCache = getCache(options, "accessorsCache");
//         Map<Class<?>, Map<String, Field>> newClassMetaCache = getCache(options, "classMetaCache");
//         // New instances
//         assertNotSame(oldAccessorCache, newAccessorCache, "accessorCache should be a new instance even when size unchanged");
//         assertNotSame(oldClassMetaCache, newClassMetaCache, "classMetaCache should be a new instance even when size unchanged");
//         // Same entries
//         assertEquals(oldAccessorCache, newAccessorCache, "accessorCache entries must be preserved");
//         assertEquals(oldClassMetaCache, newClassMetaCache, "classMetaCache entries must be preserved");
//         // Verify entry count remains 2 (as populated by populateCaches)
//         assertEquals(2, newAccessorCache.size(), "accessorCache entry count should stay at 2");
//         assertEquals(2, newClassMetaCache.size(), "classMetaCache entry count should stay at 2");
//     }

//     @Test
//     @DisplayName("Exception – accessorCache contains null key")
//     void accessorCacheContainsNullKey_throwsNullPointerException() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Object options = getInternalOptions(builder);
//         Map<Class<?>, List<Accessor>> accessorCache = getCache(options, "accessorsCache");
//         // Insert a null key (allowed by Map, but LRUCache.putAll will reject it)
//         accessorCache.put(null, Collections.emptyList());
//         assertThrows(NullPointerException.class, () -> builder.lruSize(10), "Putting a null key into accessorCache should cause NullPointerException during lruSize");
//     }

//     @Test
//     @DisplayName("Exception – classMetaCache contains null value")
//     void classMetaCacheContainsNullValue_throwsNullPointerException() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Object options = getInternalOptions(builder);
//         Map<Class<?>, Map<String, Field>> classMetaCache = getCache(options, "classMetaCache");
//         // Insert an entry with null value
//         classMetaCache.put(String.class, null);
//         assertThrows(NullPointerException.class, () -> builder.lruSize(10), "Putting a null value into classMetaCache should cause NullPointerException during lruSize");
//     }
}