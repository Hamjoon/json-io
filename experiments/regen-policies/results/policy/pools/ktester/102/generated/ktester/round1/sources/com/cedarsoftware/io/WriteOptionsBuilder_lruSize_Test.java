import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.util.LRUCache;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_lruSize_Test {

//     private WriteOptionsBuilder builder;

    // used to populate the accessor cache
    @Mock
    private Accessor mockAccessor;

    class DummyClass {

        public int dummyField;
    }

    /**
     * Simple dummy class used in a few tests.
     */
    static class Dummy {

        public int dummyField;
    }

//     class DummyClass {

        public int dummyField;
    }

    /**
     * Simple dummy class used in a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
//         builder = new WriteOptionsBuilder();
    }

    /**
     * Returns the private {@code options} field from the builder.
     */
//     private static Object getOptions(WriteOptionsBuilder b) throws Exception {
//         Field f = WriteOptionsBuilder.class.getDeclaredField("options");
//         f.setAccessible(true);
//         return f.get(b);
//     }

    /**
     * Returns a private field value from the given target object.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Sets a private field value on the given target object.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

//     @Test
//     void lruSize_returnsSameBuilderInstance() {
//         WriteOptionsBuilder returned = builder.lruSize(2000);
//         assertSame(builder, returned, "lruSize should return the same builder instance for chaining");
//     }

//     @Test
//     void lruSize_updatesLruSizeInBuiltOptions() {
//         int newSize = 2500;
//         builder.lruSize(newSize);
//         WriteOptions options = builder.build();
//         // The WriteOptions interface (implemented by DefaultWriteOptions) exposes getLruSize()
//         assertEquals(newSize, options.getLruSize(), "The LRU size set via the builder should be reflected in the built options");
//     }

//     @Test
//     void lruSize_canBeCalledMultipleTimes_andKeepsLastValue() {
//         builder.lruSize(1500);
//         // overwrite previous value
//         builder.lruSize(3000);
//         WriteOptions options = builder.build();
//         assertEquals(3000, options.getLruSize(), "When lruSize is called multiple times, the last value should win");
//     }

//     @Test
//     void lruSize_doesNotAffectOtherOptionDefaults() {
//         // Capture a couple of defaults before changing LRU size
//         WriteOptions before = builder.build();
//         // should be the default (1000)
//         int defaultLru = before.getLruSize();
//         // Change only the LRU size
//         builder.lruSize(4000);
//         WriteOptions after = builder.build();
//         // Verify LRU size changed
//         assertEquals(4000, after.getLruSize());
//         // Verify a few unrelated defaults remain unchanged
//         assertEquals(before.isPrettyPrint(), after.isPrettyPrint(), "PrettyPrint default should remain unchanged");
//         assertEquals(before.isShortMetaKeys(), after.isShortMetaKeys(), "ShortMetaKeys default should remain unchanged");
//         assertEquals(before.isWriteLongsAsStrings(), after.isWriteLongsAsStrings(), "WriteLongsAsStrings default should remain unchanged");
//     }

//     @ParameterizedTest(name = "[{index}] size={0}")
//     @CsvSource({ "10", "1" })
//     void lruSize_positiveSize_replacesCachesAndTransfersEntries(int size) throws Exception {
//         // -----------------------------------------------------------------
//         // 1. Prepare the original caches with dummy data
//         // -----------------------------------------------------------------
//         Object options = getOptions(builder);
//         // accessorsCache: Map<Class<?>, List<Accessor>>
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, List<Accessor>> originalAccessorCache = (Map<Class<?>, List<Accessor>>) getPrivateField(options, "accessorsCache");
//         // Ensure we have a mutable map (the default is a ClassValueMap, which is mutable)
//         List<Accessor> accessorList = new ArrayList<>(Collections.singletonList(mockAccessor));
//         originalAccessorCache.put(String.class, accessorList);
//         // classMetaCache: Map<Class<?>, Map<String, Field>>
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, Map<String, Field>> originalClassMetaCache = (Map<Class<?>, Map<String, Field>>) getPrivateField(options, "classMetaCache");
//         // create a simple test class with a field to store in the cache
//         class DummyClass {
// 
//             public int dummyField;
//         }
//         Field dummyField = DummyClass.class.getDeclaredField("dummyField");
//         Map<String, Field> fieldMap = new HashMap<>();
//         fieldMap.put("dummyField", dummyField);
//         originalClassMetaCache.put(DummyClass.class, fieldMap);
//         // Keep references to the original cache objects for later comparison
//         Object originalAccessorCacheObj = originalAccessorCache;
//         Object originalClassMetaCacheObj = originalClassMetaCache;
//         // -----------------------------------------------------------------
//         // 2. Invoke the method under test
//         // -----------------------------------------------------------------
//         builder.lruSize(size);
//         // -----------------------------------------------------------------
//         // 3. Verify internal state after the call
//         // -----------------------------------------------------------------
//         // a) LRU size is stored
//         assertEquals(size, ((WriteOptionsBuilder.DefaultWriteOptions) options).getLruSize(), "Builder should store the supplied LRU size");
//         // b) New cache instances are created and are of type LRUCache
//         Object newAccessorCache = getPrivateField(options, "accessorsCache");
//         Object newClassMetaCache = getPrivateField(options, "classMetaCache");
//         assertNotSame(originalAccessorCacheObj, newAccessorCache, "accessorsCache should be replaced with a new instance");
//         assertNotSame(originalClassMetaCacheObj, newClassMetaCache, "classMetaCache should be replaced with a new instance");
//         assertTrue(newAccessorCache instanceof LRUCache, "accessorsCache should be an instance of LRUCache");
//         assertTrue(newClassMetaCache instanceof LRUCache, "classMetaCache should be an instance of LRUCache");
//         // c) Existing entries are transferred unchanged
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, List<Accessor>> transferredAccessorCache = (Map<Class<?>, List<Accessor>>) newAccessorCache;
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, Map<String, Field>> transferredClassMetaCache = (Map<Class<?>, Map<String, Field>>) newClassMetaCache;
//         assertTrue(transferredAccessorCache.containsKey(String.class), "Accessor cache must contain the previously stored key");
//         assertEquals(accessorList, transferredAccessorCache.get(String.class), "Accessor list should be transferred unchanged");
//         assertTrue(transferredClassMetaCache.containsKey(DummyClass.class), "Class meta cache must contain the previously stored key");
//         assertEquals(fieldMap, transferredClassMetaCache.get(DummyClass.class), "Field map should be transferred unchanged");
//     }

    @ParameterizedTest(name = "[{index}] invalid size={0}")
    @CsvSource({ "0", "-1", "-2147483648" })
    void lruSize_invalidSize_throwsIllegalArgumentException(int invalidSize) {
        assertThrows(IllegalArgumentException.class, () -> builder.lruSize(invalidSize), "Calling lruSize with non‑positive size should throw IllegalArgumentException");
    }
}