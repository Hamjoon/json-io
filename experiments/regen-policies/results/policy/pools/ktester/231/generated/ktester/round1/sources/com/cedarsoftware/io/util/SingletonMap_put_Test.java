package com.cedarsoftware.io.util;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class SingletonMap_put_Test extends AbstractMap<K, V> {

    private SingletonMap<String, Integer> map;

    private SingletonMap<String, String> nullKeyMap;

    private SingletonMap<String, String> nullValueMap;

    /**
     * sentinel object that marks an un‑initialised map
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * holds the single key – may be {@code null}
     */
    private Object key = UNINITIALIZED;

    /**
     * holds the single value – may be {@code null}
     */
//     private V value;

//     @BeforeEach
    void setupBeforeEach() {
        map = new SingletonMap<>();
        nullKeyMap = new SingletonMap<>();
        nullValueMap = new SingletonMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required.
        map = null;
        nullKeyMap = null;
        nullValueMap = null;
    }

    /**
     * Provides a stream of arguments representing the three core scenarios
     * from the JSON test‑case group {@code SingletonMap.put}.
     *
     * <ul>
     *   <li>first insertion – expects {@code null}</li>
     *   <li>same key replacement – expects the previous value</li>
     *   <li>different key – expects {@link UnsupportedOperationException}</li>
     * </ul>
     */
//     private static Stream<Arguments> putBasicScenarios() {
//         return Stream.of(// first insertion
//         Arguments.of("firstKey", 100, null, null), // same key replacement (previous value 100)
//         Arguments.of("firstKey", 200, 100, null), // different key (exception)
//         Arguments.of("secondKey", 300, null, UnsupportedOperationException.class));
//     }

    /**
     * Provides scenarios for {@code SingletonMap.put_nullKey} where the
     * implementation throws {@link NullPointerException} on a second
     * insertion with a null key (because {@code this.key.equals(key)} is
     * invoked on a {@code null} reference).
     */
//     private static Stream<Arguments> putNullKeyScenarios() {
//         return Stream.of(// first insertion – succeeds, returns null
//         Arguments.of(null, "123", null, null), // second insertion with same null key – NPE
//         Arguments.of(null, "456", null, NullPointerException.class), // insertion of a non‑null key after a null key – also NPE (equals on null)
//         Arguments.of("differentKey", "789", null, NullPointerException.class));
//     }

//     @Test
//     void putFirstEntryReturnsNullAndStoresValue() {
//         assertNull(map.put("alpha", 10), "First insertion should return null");
//         assertEquals(Integer.valueOf(10), map.get("alpha"));
//         assertEquals(1, map.size());
//     }

//     @Test
//     void putSameKeyReturnsOldValueAndUpdates() {
//         map.put("beta", 20);
//         Integer old = map.put("beta", 30);
//         assertEquals(Integer.valueOf(20), old, "Old value should be returned");
//         assertEquals(Integer.valueOf(30), map.get("beta"), "Value should be updated");
//         assertEquals(1, map.size());
//     }

//     @Test
//     void putDifferentKeyThrowsUnsupportedOperationException() {
//         map.put("key1", 1);
//         assertThrows(UnsupportedOperationException.class, () -> map.put("key2", 2), "Adding a second distinct key must throw");
//     }

//     @Test
//     void putNullKeyFirstTimeIsAccepted() {
//         assertNull(nullKeyMap.put(null, "value"), "First put with null key should return null");
//         assertEquals("value", nullKeyMap.get(null));
//         assertEquals(1, nullKeyMap.size());
//     }

//     @Test
//     void putNullKeySecondTimeThrowsNullPointerException() {
//         nullKeyMap.put(null, "first");
//         // The second put attempts to call this.key.equals(key) where this.key is null.
//         assertThrows(NullPointerException.class, () -> nullKeyMap.put(null, "second"), "Second put with null key triggers NPE due to equals call");
//     }

//     @Test
//     void putNullValueIsHandledCorrectly() {
//         assertNull(nullValueMap.put("k", null), "First insertion with null value returns null");
//         assertNull(nullValueMap.get("k"), "Stored value should be null");
//         assertEquals(1, nullValueMap.size());
//         // Replace null with a non‑null value
//         String old = nullValueMap.put("k", "new");
//         assertNull(old, "Old value was null");
//         assertEquals("new", nullValueMap.get("k"));
//     }

//     @Test
//     void putAfterClearIsNotSupported() {
//         map.put("c", 100);
//         // clear() is unsupported, but we can still call it to verify the exception path.
//         assertThrows(UnsupportedOperationException.class, map::clear);
//         // After attempting clear (which throws), the map should still contain the original entry.
//         assertEquals(Integer.valueOf(100), map.get("c"));
//     }

//     @Test
//     void putAfterNullKeyThenNonNullKeyThrowsUnsupportedOperationException() {
//         nullKeyMap.put(null, "111");
//         assertThrows(UnsupportedOperationException.class, () -> nullKeyMap.put("nonNullKey", "222"), "After a null key is stored, a different non‑null key must be rejected");
//     }

//     @Test
//     void putKeyEqualityWithDifferentStringInstances() {
//         String key1 = new String("same");
//         // distinct object but equal content
//         String key2 = new String("same");
//         // First insertion – should succeed and return null.
//         assertNull(map.put(key1, 1), "First insertion with distinct String instance should return null");
//         assertEquals(Integer.valueOf(1), map.get(key1));
//         // Second insertion – same logical key, different instance.
//         Integer old = map.put(key2, 2);
//         assertEquals(Integer.valueOf(1), old, "Old value should be returned because keys are equal");
//         assertEquals(Integer.valueOf(2), map.get(key2));
//     }

//     @ParameterizedTest(name = "put({0}, {1}) – expected: {2}")
//     @MethodSource("putBasicScenarios")
//     void putBasicScenariosParameterized(String key, Integer value, Integer expectedReturn, Class<? extends Throwable> expectedException) {
//         // Each scenario uses a fresh map to avoid cross‑contamination.
//         SingletonMap<String, Integer> localMap = new SingletonMap<>();
//         // For the "same key replacement" scenario we need to perform the first insertion manually.
//         if (expectedReturn != null) {
//             // Insert the original value first.
//             localMap.put(key, expectedReturn);
//         }
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> localMap.put(key, value), () -> "Putting key \"" + key + "\" with value " + value + " should throw " + expectedException.getSimpleName());
//         } else {
//             Integer returned = localMap.put(key, value);
//             assertEquals(expectedReturn, returned, () -> "Putting key \"" + key + "\" with value " + value + " should return " + expectedReturn);
//             assertEquals(value, localMap.get(key), () -> "Map should contain the newly put value for key \"" + key + "\"");
//             assertEquals(1, localMap.size(), "Map size must remain 1 after put operation");
//         }
//     }

//     @ParameterizedTest(name = "nullKey put({0}, {1}) – expect {3}")
//     @MethodSource("putNullKeyScenarios")
//     void putNullKeyScenariosParameterized(Object key, String value, String expectedReturn, Class<? extends Throwable> expectedException) {
//         SingletonMap<String, String> localMap = new SingletonMap<>();
//         // First insertion (if any) is always performed.
//         if (localMap.size() == 0 && expectedException == null) {
//             // No exception expected – this is the first put.
//             assertNull(localMap.put((String) key, value));
//             return;
//         }
//         // For the second/third insertion we first need a map that already contains a null key.
//         localMap.put(null, "initial");
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> localMap.put((String) key, value));
//         } else {
//             assertEquals(expectedReturn, localMap.put((String) key, value));
//         }
//     }

//     @Override
//     public V put(K k, V v) {
//         // first insertion – accept any key (including null)
//         if (key == UNINITIALIZED) {
//             // may be null
//             key = k;
//             value = v;
//             return null;
//         }
//         // same key – replace the value and return the old one
//         if (Objects.equals(key, k)) {
//             V old = value;
//             value = v;
//             return old;
//         }
//         // different key – not allowed
//         throw new UnsupportedOperationException("SingletonMap can contain only one distinct key");
//     }

//     @Override
//     public V get(Object k) {
//         return containsKey(k) ? value : null;
//     }

    @Override
    public boolean containsKey(Object k) {
        if (key == UNINITIALIZED) {
            return false;
        }
        return Objects.equals(key, k);
    }

    @Override
    public int size() {
        return (key == UNINITIALIZED) ? 0 : 1;
    }

    @Override
    public void clear() {
        // The original library declares clear as unsupported – keep the same
        // contract for compatibility with the existing tests.
        throw new UnsupportedOperationException("clear is not supported");
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (key == UNINITIALIZED) {
//             return Collections.emptySet();
//         }
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return Collections.singleton(new SimpleEntry<>(k, value));
//     }
}