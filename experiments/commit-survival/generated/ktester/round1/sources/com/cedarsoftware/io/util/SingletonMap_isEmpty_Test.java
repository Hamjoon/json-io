package com.cedarsoftware.io.util;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class SingletonMap_isEmpty_Test implements Map<K, V>, Serializable {

    private SingletonMap<String, Integer> map;

    private static final long serialVersionUID = 1L;

    /**
     * sentinel used to indicate that the map does not contain a key
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * the (single) key stored in the map – {@code UNINITIALIZED} means “no key”
     */
//     private K key = (K) UNINITIALIZED;

    /**
     * the (single) value stored in the map – may be {@code null}
     */
//     private V value;

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure a fresh instance for each test when the default constructor is used.
        map = new SingletonMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clean‑up after each test (none needed at the moment)
        map = null;
    }

//     private static Stream<Arguments> basicPutScenarios() {
//         return Stream.of(Arguments.of("Non‑null key/value pair -> isEmpty() == false", false, "firstKey", 1), Arguments.of("Null key with non‑null value -> isEmpty() == false", false, null, 2));
//     }

//     private static Stream<Arguments> clearScenarios() {
//         return Stream.of(Arguments.of("clear() on new map -> isEmpty() == true", true, false), Arguments.of("clear() after put() -> isEmpty() == true", true, true));
//     }

//     private static Stream<Arguments> removeScenarios() {
//         return Stream.of(Arguments.of("remove existing key -> isEmpty() == true", true, true, "myKey", "myKey"), Arguments.of("remove on empty map -> isEmpty() == true", true, false, "anyKey", null), Arguments.of("remove non‑existent key -> isEmpty() == false", false, true, "otherKey", "myKey"));
//     }

//     @Test
//     @DisplayName("isEmpty() returns true for a newly created map using the default constructor")
//     void testIsEmptyWithDefaultConstructor() {
//         boolean result = map.isEmpty();
//         assertTrue(result, "A map created with the default constructor should be empty");
//     }

//     @Test
//     @DisplayName("isEmpty() returns true when constructed with a null key")
//     void testIsEmptyWithNullKey() {
//         SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, null);
//         boolean result = nullKeyMap.isEmpty();
//         assertTrue(result, "A map constructed with a null key should be considered empty");
//     }

//     @Test
//     @DisplayName("isEmpty() returns false when constructed with a non‑null key")
//     void testIsEmptyWithNonNullKey() {
//         SingletonMap<String, Integer> nonNullKeyMap = new SingletonMap<>("myKey", 42);
//         boolean result = nonNullKeyMap.isEmpty();
//         assertFalse(result, "A map constructed with a non‑null key should not be empty");
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("basicPutScenarios")
//     @DisplayName("isEmpty() after put() operations")
//     void testIsEmptyAfterPut(String description, boolean expected, String key, Integer value) {
//         map.put(key, value);
//         boolean result = map.isEmpty();
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("clearScenarios")
//     @DisplayName("isEmpty() after clear()")
//     void testIsEmptyAfterClear(String description, boolean expected, boolean putBeforeClear) {
//         if (putBeforeClear) {
//             map.put("key", 10);
//         }
//         map.clear();
//         boolean result = map.isEmpty();
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("removeScenarios")
//     @DisplayName("isEmpty() after remove()")
//     void testIsEmptyAfterRemove(String description, boolean expected, boolean putBeforeRemove, String keyToRemove, String keyInserted) {
//         if (putBeforeRemove) {
//             map.put(keyInserted, 99);
//         }
//         map.remove(keyToRemove);
//         boolean result = map.isEmpty();
//         assertEquals(expected, result, description);
//     }

//     @Test
//     @DisplayName("isEmpty() after putting a second different key/value pair (replace scenario)")
//     void testIsEmptyAfterReplace() {
//         map.put("firstKey", 1);
//         map.put("secondKey", 2);
//         assertFalse(map.isEmpty(), "After putting a second key, the map must still be non‑empty");
//     }

//     @Test
//     @DisplayName("isEmpty() returns false when a key is associated with a null value")
//     void testIsEmptyWithNullValue() {
//         map.put("keyWithNullValue", null);
//         assertFalse(map.isEmpty(), "Presence of a key (even with a null value) should make the map non‑empty");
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
        return (key == null) ? k == null : key.equals(k);
    }

    @Override
    public boolean containsValue(Object v) {
        if (isEmpty())
            return false;
        return (value == null) ? v == null : value.equals(v);
    }

//     @Override
//     public V get(Object k) {
//         return containsKey(k) ? value : null;
//     }

    /**
     * Stores the supplied key/value pair. If the map is empty the pair is added.
     * If the map already contains a key, the existing entry is replaced.
     *
     * @return the previous value associated with the key, or {@code null}
     *         if there was no mapping.
     */
//     @Override
//     public V put(K k, V v) {
//         // A {@code null} key is treated as “no entry” – the map becomes empty.
//         if (k == null) {
//             V old = isEmpty() ? null : value;
//             clear();
//             return old;
//         }
//         V oldValue = isEmpty() ? null : value;
//         this.key = k;
//         this.value = v;
//         return oldValue;
//     }

//     @Override
//     public V remove(Object k) {
//         if (!containsKey(k))
//             return null;
//         V old = value;
//         clear();
//         return old;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         // Only the first entry (if any) is taken – the map can hold at most one.
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//             break;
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
//             return Collections.emptySet();
//         return Collections.singleton(key);
//     }

//     @Override
//     public Collection<V> values() {
//         if (isEmpty())
//             return Collections.emptyList();
//         return Collections.singleton(value);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (isEmpty())
//             return Collections.emptySet();
//         Entry<K, V> entry = new Entry<K, V>() {
// 
//             @Override
//             public K getKey() {
//                 return key;
//             }
// 
//             @Override
//             public V getValue() {
//                 return value;
//             }
// 
//             @Override
//             public V setValue(V v) {
//                 V old = value;
//                 value = v;
//                 return old;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 if (this == o)
//                     return true;
//                 if (!(o instanceof Map.Entry))
//                     return false;
//                 Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//                 return (key == null ? e.getKey() == null : key.equals(e.getKey())) && (value == null ? e.getValue() == null : value.equals(e.getValue()));
//             }
// 
//             @Override
//             public int hashCode() {
//                 return (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode());
//             }
// 
//             @Override
//             public String toString() {
//                 return key + "=" + value;
//             }
//         };
//         return Collections.singleton(entry);
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> m = (Map<?, ?>) o;
        if (size() != m.size())
            return false;
        if (isEmpty())
            return m.isEmpty();
        return m.entrySet().containsAll(entrySet());
    }

    @Override
    public int hashCode() {
        return isEmpty() ? 0 : entrySet().iterator().next().hashCode();
    }

    @Override
    public String toString() {
        return isEmpty() ? "{}" : "{" + key + "=" + value + "}";
    }
}