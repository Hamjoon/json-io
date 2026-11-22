package com.cedarsoftware.io.util;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;
import java.util.Collection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.Collections;
import java.util.AbstractMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
// class SingletonMap_size_Test implements Map<K, V>, Serializable {

    private SingletonMap<String, Integer> map;

    private static final long serialVersionUID = 1L;

    /**
     * Marker object used to indicate that the map has not been initialised.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds the sole key or the UNINITIALIZED marker when empty.
     */
    private Object key = UNINITIALIZED;

    /**
     * Holds the sole value (may be {@code null}).
     */
//     private V value;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh, empty SingletonMap instance.
//         map = new SingletonMap_size_Test<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly required but keeps the pattern clear.
        map = null;
    }

    @Test
    @DisplayName("size() returns 0 for a newly created empty SingletonMap")
    void sizeReturnsZeroWhenEmpty() {
        int actualSize = map.size();
        assertEquals(0, actualSize, "size() should be 0 when the map has not been populated");
    }

    @Test
    @DisplayName("size() returns 1 after putting a key/value pair")
    void sizeReturnsOneAfterPut() {
        map.put("key", 42);
        int actualSize = map.size();
        assertEquals(1, actualSize, "size() should be 1 after a single entry has been added");
    }

//     @Test
//     @DisplayName("size() returns 1 when constructed with a non‑null key/value")
//     void sizeReturnsOneWhenConstructedWithValues() {
//         map = new SingletonMap_size_Test<>("myKey", 100);
//         int actualSize = map.size();
//         assertEquals(1, actualSize, "size() should be 1 when the map is constructed with a valid key/value");
//     }

//     @Test
//     @DisplayName("size() returns 0 when constructed with a null key")
//     void sizeReturnsZeroWhenConstructedWithNullKey() {
//         map = new SingletonMap_size_Test<>(null, 100);
//         int actualSize = map.size();
//         assertEquals(0, actualSize, "size() should be 0 when the map is constructed with a null key (treated as UNINITIALIZED)");
//     }

    @Test
    @DisplayName("size() returns 0 after clear() is called")
    void sizeReturnsZeroAfterClear() {
        map.put("a", 1);
        assertEquals(1, map.size(), "pre‑condition: map should contain one entry before clear");
        map.clear();
        assertEquals(0, map.size(), "size() should be 0 after clear() resets the map");
    }

    @Test
    @DisplayName("size() returns 0 after remove(Object) removes the only entry")
    void sizeReturnsZeroAfterRemoveOnlyEntry() {
        map.put("onlyKey", 99);
        assertEquals(1, map.size(), "pre‑condition: map should contain one entry before remove");
        map.remove("onlyKey");
        assertEquals(0, map.size(), "size() should be 0 after the sole entry has been removed");
    }

    @ParameterizedTest(name = "[{index}] put({0}, v) then put({1}, v) → size={2}")
    @CsvSource({ // same key replacement – still size 1
    // same key replacement – still size 1
    "'first', 'second', 1", "'alpha', 'beta', 1", "'x', 'x', 1" })
    @DisplayName("size() remains 1 when the existing key is replaced")
    void sizeRemainsOneWhenKeyReplaced(String firstKey, String secondKey, int expectedSize) {
        map.put(firstKey, 10);
        assertEquals(1, map.size(), "pre‑condition: map should contain one entry after first put");
        map.put(secondKey, 20);
        assertEquals(expectedSize, map.size(), "size() should stay 1 after replacing the existing entry");
    }

    @Test
    @DisplayName("size() returns 1 when a null key is used with put")
    void sizeReturnsOneWhenNullKeyPut() {
        map.put(null, 123);
        int actualSize = map.size();
        assertEquals(1, actualSize, "SingletonMap permits null as a legitimate key; size() should be 1 after put(null, v)");
    }

    @Override
    public int size() {
        return key == UNINITIALIZED ? 0 : 1;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean containsKey(Object k) {
        return size() != 0 && Objects.equals(k, key);
    }

    @Override
    public boolean containsValue(Object v) {
        return size() != 0 && Objects.equals(v, value);
    }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object k) {
//         return containsKey(k) ? value : null;
//     }

    /**
     * Stores the supplied key/value pair. If the map already contains an entry,
     * the existing entry is replaced (the previous value is returned).
     *
     * @param k the key (may be {@code null})
     * @param v the value
     * @return the previous value, or {@code null} if there was none
     */
//     @Override
//     public V put(K k, V v) {
//         V old = null;
//         if (size() == 0) {
//             this.key = k;
//             this.value = v;
//         } else {
//             old = this.value;
//             this.key = k;
//             this.value = v;
//         }
//         return old;
//     }

    /**
     * Removes the entry only if the supplied key matches the stored key.
     *
     * @param k the key to remove
     * @return the previous value associated with the key, or {@code null}
     */
//     @SuppressWarnings("unchecked")
//     @Override
//     public V remove(Object k) {
//         if (!containsKey(k)) {
//             return null;
//         }
//         V old = this.value;
//         clear();
//         return old;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m.isEmpty()) {
//             return;
//         }
//         Entry<? extends K, ? extends V> last = null;
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             last = e;
//         }
//         if (last != null) {
//             put(last.getKey(), last.getValue());
//         }
//     }

    /**
     * Clears the map, making it empty.
     */
    @Override
    public void clear() {
        this.key = UNINITIALIZED;
        this.value = null;
    }

//     @SuppressWarnings("unchecked")
//     @Override
//     public Set<K> keySet() {
//         return size() == 0 ? Collections.emptySet() : Collections.singleton((K) key);
//     }

//     @Override
//     public Collection<V> values() {
//         return size() == 0 ? Collections.emptySet() : Collections.singleton(value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return size() == 0 ? Collections.emptySet() : Collections.singleton(new AbstractMap.SimpleEntry<>((K) key, value));
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public String toString() {
        return size() == 0 ? "{}" : "{" + key + "=" + value + '}';
    }
}