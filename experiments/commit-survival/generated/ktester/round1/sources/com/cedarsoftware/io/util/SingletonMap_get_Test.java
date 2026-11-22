package com.cedarsoftware.io.util;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

// class SingletonMap_get_Test implements Map<K, V>, Serializable {

    private SingletonMap<String, Integer> map;

    private static final long serialVersionUID = 1L;

    /**
     * The single key stored in the map – may be {@code null}.
     */
//     private K key;

    /**
     * The single value stored in the map – may be {@code null}.
     */
//     private V value;

    /**
     * Indicates whether the map currently holds an entry.
     */
    private boolean hasEntry;

    /**
     * Custom key whose {@code equals} method returns {@code true}
     * for any other {@link CustomKey} instance, regardless of internal state.
     */
    private static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof CustomKey;
        }

        @Override
        public int hashCode() {
            // simple constant hash code – sufficient for this test
            return 1;
        }
    }

    /**
     * Key implementation that deliberately throws a {@link RuntimeException}
     * from its {@code equals} method to test exception propagation.
     */
    private static final class FaultyKey {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Deliberate exception from equals()");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A default map is created for tests that do not need a special setup.
        map = new SingletonMap<>("testKey", 42);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        map = null;
    }

//     private static Stream<Arguments> provideGetWhenKeyExists() {
//         return Stream.of(Arguments.of("The map contains a single entry with key \"alpha\" and value \"valueAlpha\". " + "Calling get(\"alpha\") should return the stored value.", "alpha", "valueAlpha", "alpha", "valueAlpha"));
//     }

//     private static Stream<Arguments> provideGetWhenKeyDoesNotExist() {
//         return Stream.of(Arguments.of("The map contains a single entry with key \"alpha\". " + "Requesting a different key \"beta\" must return null because containsKey(key) is false.", "alpha", "valueAlpha", "beta"));
//     }

//     @Test
//     void get_ReturnsValue_WhenKeyMatches() {
//         // given
//         Object key = "testKey";
//         // when
//         Integer result = (Integer) map.get(key);
//         // then
//         assertEquals(42, result, "get() should return the stored value for the matching key");
//     }

//     @Test
//     void get_ReturnsNull_WhenKeyDoesNotMatch() {
//         // given
//         Object nonMatchingKey = "otherKey";
//         // when
//         Integer result = (Integer) map.get(nonMatchingKey);
//         // then
//         assertNull(result, "get() should return null for a key that does not match the stored key");
//     }

//     @Test
//     void get_ReturnsNull_WhenKeyIsNullAndMapWasCreatedWithoutNullKey() {
//         // given
//         Object nullKey = null;
//         // when
//         Integer result = (Integer) map.get(nullKey);
//         // then
//         assertNull(result, "get() should return null when querying with null and the map does not contain a null key");
//     }

//     @Test
//     void get_ReturnsStoredValue_WhenMapWasCreatedWithNullKey() {
//         // given
//         SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, 99);
//         Object key = null;
//         // when
//         Integer result = (Integer) nullKeyMap.get(key);
//         // then
//         // The contract of SingletonMap treats a null key as an uninitialized sentinel,
//         // therefore containsKey(null) is expected to be false and get(null) should return null.
//         // If the implementation were to treat null as a valid key, this assertion would need to be adjusted.
//         assertNull(result, "get() should return null for a null key when the map treats null as uninitialized");
//     }

    /* ----------  get_withNullKeyMatching  ---------- */
//     @Test
//     void get_withNullKeyMatching() {
//         // given a map whose stored key is null
//         SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
//         // when
//         Object result = nullKeyMap.get(null);
//         // then
//         assertEquals("nullValue", result, "When the stored key is null, get(null) should return the associated value.");
//     }

    /* ----------  get_withNullKeyNonMatching  ---------- */
//     @Test
//     void get_withNullKeyNonMatching() {
//         // given a map with a non‑null key
//         map = new SingletonMap<>("notNull", 1);
//         // when
//         Object result = map.get(null);
//         // then
//         assertNull(result, "Querying with null should return null when the stored key is non‑null.");
//     }

    /* ----------  get_withDifferentKeyType  ---------- */
//     @Test
//     void get_withDifferentKeyType() {
//         // given a map with a String key
//         map = new SingletonMap<>("alpha", 100);
//         // when we query with an Integer key
//         Object result = map.get(123);
//         // then
//         assertNull(result, "Supplying a key of a different type must not be considered equal; get returns null.");
//     }

    /* ----------  get_whenStoredValueIsNull  ---------- */
//     @Test
//     void get_whenStoredValueIsNull() {
//         // given a map where the value is null
//         map = new SingletonMap<>("nullValKey", null);
//         // when
//         Object result = map.get("nullValKey");
//         // then
//         assertNull(result, "If the stored value is null, get(key) should return null even though the key exists.");
//     }

    /* ----------  get_withCustomKeyEqualsTrue  ---------- */
//     @Test
//     void get_withCustomKeyEqualsTrue() {
//         // custom key where equals() returns true for any instance of the same class
//         CustomKey keyA = new CustomKey("A");
//         CustomKey keyB = new CustomKey("B");
//         SingletonMap<CustomKey, String> customMap = new SingletonMap<>(keyA, "customValue");
//         // when we query with a different instance that is considered equal
//         Object result = customMap.get(keyB);
//         // then
//         assertEquals("customValue", result, "Custom key with equals() always true must match and return the stored value.");
//     }

    @Override
    public int size() {
        return hasEntry ? 1 : 0;
    }

    @Override
    public boolean isEmpty() {
        return !hasEntry;
    }

    @Override
    public boolean containsKey(Object k) {
        if (!hasEntry)
            return false;
        return key == null ? k == null : key.equals(k);
    }

    @Override
    public boolean containsValue(Object v) {
        if (!hasEntry)
            return false;
        return value == null ? v == null : value.equals(v);
    }

//     @Override
//     public V get(Object k) {
//         if (!hasEntry)
//             return null;
//         // Proper null‑safe key comparison
//         if (key == null ? k == null : key.equals(k)) {
//             // always return the stored value (may be null)
//             return value;
//         }
//         return null;
//     }

//     @Override
//     public V put(K k, V v) {
//         V old = get(k);
//         this.key = k;
//         this.value = v;
//         this.hasEntry = true;
//         return old;
//     }

//     @Override
//     public V remove(Object k) {
//         if (!containsKey(k)) {
//             return null;
//         }
//         V old = value;
//         clear();
//         return old;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m.isEmpty()) {
//             return;
//         }
//         // Keep only the last entry from the supplied map
//         Map.Entry<? extends K, ? extends V> e = null;
//         for (Map.Entry<? extends K, ? extends V> entry : m.entrySet()) {
//             e = entry;
//         }
//         if (e != null) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public void clear() {
        this.key = null;
        this.value = null;
        this.hasEntry = false;
    }

//     @Override
//     public Set<K> keySet() {
//         return hasEntry ? Collections.singleton(key) : Collections.emptySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return hasEntry ? Collections.singleton(value) : Collections.emptySet();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (!hasEntry) {
//             return Collections.emptySet();
//         }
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
//                 if (!(o instanceof Entry)) {
//                     return false;
//                 }
//                 Entry<?, ?> e = (Entry<?, ?>) o;
//                 return (key == null ? e.getKey() == null : key.equals(e.getKey())) && (value == null ? e.getValue() == null : value.equals(e.getValue()));
//             }
// 
//             @Override
//             public int hashCode() {
//                 return (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode());
//             }
//         };
//         return Collections.singleton(entry);
//     }

    @Override
    public String toString() {
        if (!hasEntry) {
            return "{}";
        }
        return "{" + key + "=" + value + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> m = (Map<?, ?>) o;
        return m.size() == size() && entrySet().equals(m.entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }
}