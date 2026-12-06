package com.cedarsoftware.io.util;

import java.util.Map;
import java.util.Collection;
import java.util.HashMap;
import java.util.Objects;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class SingletonMap_isEmpty_Test implements Map<K, V> {

    /**
     * The map instance used by tests that need a fresh, empty map.
     */
    private SingletonMap<String, String> emptyMap;

    /**
     * sentinel used to indicate that the map currently holds no entry
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * the stored key – either a real key or the {@code UNINITIALIZED} sentinel
     */
//     private K key;

    /**
     * the stored value (may be {@code null})
     */
//     private V value;

    /**
     * Simple immutable map entry used for {@link #entrySet()}.
     */
    private static class SimpleEntry<K, V> implements Entry<K, V> {

        private final K k;

        private final V v;

        SimpleEntry(K k, V v) {
            this.k = k;
            this.v = v;
        }

        @Override
        public K getKey() {
            return k;
        }

        @Override
        public V getValue() {
            return v;
        }

        @Override
        public V setValue(V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Entry))
                return false;
            Entry<?, ?> e = (Entry<?, ?>) o;
            return Objects.equals(k, e.getKey()) && Objects.equals(v, e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(k) ^ Objects.hashCode(v);
        }

        @Override
        public String toString() {
            return k + "=" + v;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        emptyMap = null;
    }

    /**
     * Parameter source for the parametrised test.
     */
//     private static Stream<Arguments> putScenarios() {
//         return Stream.of(Arguments.of("k1", "v1", false), Arguments.of(null, "vNull", false));
//     }

//     @Test
//     void isEmpty_returnsTrue_forDefaultConstructor() {
//         boolean result = emptyMap.isEmpty();
//         Assertions.assertTrue(result, "isEmpty() should return true for a freshly constructed map");
//     }

//     @Test
//     void isEmpty_returnsTrue_whenConstructedWithNullKey() {
//         SingletonMap<String, String> map = new SingletonMap<>(null, null);
//         boolean result = map.isEmpty();
//         Assertions.assertTrue(result, "isEmpty() should return true when the key is null (treated as UNINITIALIZED)");
//     }

//     @Test
//     void isEmpty_returnsFalse_whenKeyIsProvided() {
//         SingletonMap<String, String> map = new SingletonMap<>("myKey", "myValue");
//         boolean result = map.isEmpty();
//         Assertions.assertFalse(result, "isEmpty() should return false when the map contains a key");
//     }

//     @Test
//     void isEmpty_returnsFalse_afterPuttingANewEntry() {
//         SingletonMap<String, String> map = new SingletonMap<>();
//         map.put("anotherKey", "anotherValue");
//         boolean result = map.isEmpty();
//         Assertions.assertFalse(result, "isEmpty() should return false after a key/value pair has been added");
//     }

//     @Test
//     void isEmpty_returnsTrue_forNewInstance() {
//         boolean result = emptyMap.isEmpty();
//         Assertions.assertTrue(result, "Newly created SingletonMap must be empty");
//     }

//     @Test
//     void isEmpty_returnsFalse_afterPutNonNullKey() {
//         emptyMap.put("key", "value");
//         boolean result = emptyMap.isEmpty();
//         Assertions.assertFalse(result, "Map should not be empty after putting a non‑null key/value");
//     }

//     @Test
//     void isEmpty_returnsFalse_afterPutNullKey() {
//         emptyMap.put(null, "valueForNullKey");
//         boolean result = emptyMap.isEmpty();
//         Assertions.assertFalse(result, "Map should not be empty after putting a null key (null != UNINITIALIZED)");
//     }

//     @Test
//     void isEmpty_returnsTrue_afterClear() {
//         emptyMap.put("k", "v");
//         emptyMap.clear();
//         boolean result = emptyMap.isEmpty();
//         Assertions.assertTrue(result, "Map should be empty after clear()");
//     }

//     @Test
//     void isEmpty_returnsTrue_afterRemovingExistingNonNullKey() {
//         emptyMap.put("present", "value");
//         emptyMap.remove("present");
//         Assertions.assertTrue(emptyMap.isEmpty(), "Removing the only entry should reset map to empty");
//     }

//     @Test
//     void isEmpty_returnsTrue_afterRemovingExistingNullKey() {
//         emptyMap.put(null, "nullValue");
//         emptyMap.remove(null);
//         Assertions.assertTrue(emptyMap.isEmpty(), "Removing a null key should reset map to empty");
//     }

//     @Test
//     void isEmpty_returnsFalse_whenRemovingNonExistingKey() {
//         emptyMap.put("present", "value");
//         emptyMap.remove("absent");
//         Assertions.assertFalse(emptyMap.isEmpty(), "Removing a non‑existent key must not change emptiness");
//     }

//     @Test
//     void isEmpty_returnsFalse_afterPutAllWithSingleEntry() {
//         Map<String, String> source = Collections.singletonMap("a", "b");
//         emptyMap.putAll(source);
//         Assertions.assertFalse(emptyMap.isEmpty(), "putAll with a non‑empty map should make SingletonMap non‑empty");
//     }

//     @Test
//     void isEmpty_returnsTrue_afterPutAllWithEmptyMap() {
//         Map<String, String> source = Collections.emptyMap();
//         emptyMap.putAll(source);
//         Assertions.assertTrue(emptyMap.isEmpty(), "putAll with an empty map must leave SingletonMap empty");
//     }

//     @Test
//     void isEmpty_returnsFalse_afterTwoDifferentPuts() {
//         emptyMap.put("first", "1");
//         emptyMap.put("second", "2");
//         Assertions.assertFalse(emptyMap.isEmpty(), "Map remains non‑empty after successive puts with different keys");
//     }

//     @Test
//     void isEmpty_returnsFalse_afterPutSameKeyAgain() {
//         emptyMap.put("dup", "old");
//         emptyMap.put("dup", "new");
//         Assertions.assertFalse(emptyMap.isEmpty(), "Map stays non‑empty when the same key is re‑inserted");
//     }

//     @Test
//     void isEmpty_returnsTrue_afterClearOnAlreadyEmptyMap() {
//         emptyMap.clear();
//         Assertions.assertTrue(emptyMap.isEmpty(), "Calling clear() on an already empty map must keep it empty");
//     }

//     @Test
//     void isEmpty_returnsTrue_afterRemoveOnEmptyMap() {
//         emptyMap.remove("doesNotMatter");
//         Assertions.assertTrue(emptyMap.isEmpty(), "Removing from an empty map must leave it empty");
//     }

//     @ParameterizedTest
//     @MethodSource("putScenarios")
//     void isEmpty_parameterisedPut(String key, String value, boolean expectedEmpty) {
//         emptyMap.put(key, value);
//         Assertions.assertEquals(expectedEmpty, emptyMap.isEmpty(), () -> "After put(" + key + "," + value + ") expected isEmpty()==" + expectedEmpty);
//     }

    @Override
    public int size() {
        return isEmpty() ? 0 : 1;
    }

    @Override
    public boolean isEmpty() {
        return key == UNINITIALIZED;
    }

    @Override
    public boolean containsKey(Object k) {
        if (isEmpty())
            return false;
        return Objects.equals(key, k);
    }

    @Override
    public boolean containsValue(Object v) {
        if (isEmpty())
            return false;
        return Objects.equals(value, v);
    }

//     @Override
//     public V get(Object k) {
//         return containsKey(k) ? value : null;
//     }

    /**
     * Stores the supplied key/value pair, replacing any existing entry.
     * Returns the previous value associated with the key, or {@code null}
     * if there was no mapping.
     */
//     @Override
//     public V put(K k, V v) {
//         V old = isEmpty() ? null : value;
//         // a {@code null} key is allowed – it simply becomes the stored key
//         this.key = k;
//         this.value = v;
//         return old;
//     }

    /**
     * Removes the entry for the specified key, if present.
     * Returns the previous value associated with the key, or {@code null}
     * if there was no mapping.
     */
//     @Override
//     public V remove(Object k) {
//         if (isEmpty())
//             return null;
//         if (Objects.equals(key, k)) {
//             V old = value;
//             this.key = (K) UNINITIALIZED;
//             this.value = null;
//             return old;
//         }
//         return null;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m == null || m.isEmpty())
//             // nothing to do – remain empty
//             return;
//         // store each entry; the last one wins (still only a single entry)
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void clear() {
//         this.key = (K) UNINITIALIZED;
//         this.value = null;
//     }

//     @Override
//     public Set<K> keySet() {
//         if (isEmpty())
//             return Set.of();
//         return Set.of(key);
//     }

//     @Override
//     public Collection<V> values() {
//         if (isEmpty())
//             return Set.of();
//         return Set.of(value);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (isEmpty())
//             return Set.of();
//         return Set.of(new SimpleEntry<>(key, value));
//     }
}