package com.cedarsoftware.io.util;

import java.util.Collections;
import java.util.Set;
import java.util.Iterator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;

class SingletonMap_keySet_Test {

    private SingletonMap<String, Integer> map;

    /**
     * Marker object used to indicate that the map has never been initialised.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds the key when the map is initialised; may be {@code null}.
     */
//     private K key = null;

    /**
     * Holds the value when the map is initialised.
     */
//     private V value = null;

    /**
     * Flag indicating whether the map currently contains an entry.
     */
    private boolean initialized = false;

    @BeforeEach
    void setupBeforeEach() {
        // Each test will create its own map instance, so we initialise the field to null.
        map = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC – not strictly required.
        map = null;
    }

    @Test
    @DisplayName("keySet() returns empty set when map is created with default constructor")
    void keySetReturnsEmptyWhenUninitialized() {
        // given
        map = new SingletonMap<>();
        // when
        Set<String> keys = map.keySet();
        // then
        assertEquals(Collections.emptySet(), keys, "keySet() should return an empty, immutable set when the map has no key");
        assertTrue(keys.isEmpty(), "Returned set must be empty");
        assertThrows(UnsupportedOperationException.class, () -> keys.add("any"), "Empty set must be immutable – add() should throw");
        assertThrows(UnsupportedOperationException.class, keys::clear, "Empty set must be immutable – clear() should throw");
    }

    @Test
    @DisplayName("keySet() returns empty set when map is constructed with a null key")
    void keySetReturnsEmptyWhenKeyIsNull() {
        // given
        map = new SingletonMap<>(null, 42);
        // when
        Set<String> keys = map.keySet();
        // then
        assertEquals(Collections.emptySet(), keys, "A null key is treated as UNINITIALIZED, so keySet() must be empty");
        assertTrue(keys.isEmpty(), "Returned set must be empty");
    }

    @Test
    @DisplayName("keySet() returns a singleton set containing the key when map has a non‑null key")
    void keySetReturnsSingletonWhenKeyPresent() {
        // given
        map = new SingletonMap<>();
        String expectedKey = "myKey";
        map.put(expectedKey, 99);
        // when
        Set<String> keys = map.keySet();
        // then
        assertEquals(Collections.singleton(expectedKey), keys, "keySet() should return a singleton set containing the stored key");
        assertEquals(1, keys.size(), "Returned set must contain exactly one element");
        assertTrue(keys.contains(expectedKey), "Returned set must contain the expected key");
        // immutability checks
        assertThrows(UnsupportedOperationException.class, () -> keys.add("other"));
        assertThrows(UnsupportedOperationException.class, () -> keys.remove(expectedKey));
    }

    @Test
    @DisplayName("keySet() returns empty set after clear()")
    void keySetReturnsEmptyAfterClear() {
        // given
        map = new SingletonMap<>();
        map.put("x", 1);
        assertFalse(map.keySet().isEmpty(), "Pre‑condition: map should contain a key");
        map.clear();
        // when
        Set<String> keys = map.keySet();
        // then
        assertEquals(Collections.emptySet(), keys, "After clear() the map must behave as uninitialised");
        assertTrue(keys.isEmpty(), "Returned set must be empty");
        assertThrows(UnsupportedOperationException.class, () -> keys.add("y"));
    }

    @Test
    @DisplayName("keySet() returns a singleton set containing null after put(null, value)")
    void keySetReturnsSingletonWhenNullKey() {
        // given
        map = new SingletonMap<>();
        map.put(null, 42);
        // when
        Set<String> keys = map.keySet();
        // then
        assertEquals(1, keys.size(), "Set should contain exactly one element (null)");
        assertTrue(keys.contains(null), "Set must contain the null key");
        assertThrows(UnsupportedOperationException.class, () -> keys.add("something"));
    }

    @Test
    @DisplayName("keySet() reflects the most recent key after successive puts")
    void keySetReflectsNewKeyAfterReplace() {
        // given
        map = new SingletonMap<>();
        map.put("first", 10);
        assertTrue(map.keySet().contains("first"));
        // replace the key/value
        map.put("second", 20);
        // when
        Set<String> keys = map.keySet();
        // then
        assertEquals(1, keys.size(), "SingletonMap holds only one key");
        assertTrue(keys.contains("second"), "The set must contain the new key");
        assertFalse(keys.contains("first"), "The old key must have been removed");
    }

    @Test
    @DisplayName("Iterator.remove() throws UnsupportedOperationException for empty set")
    void iteratorRemoveOnEmptySet() {
        // given
        map = new SingletonMap<>();
        Set<String> keys = map.keySet();
        Iterator<String> it = keys.iterator();
        // when / then
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() on the empty set must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Iterator.remove() throws UnsupportedOperationException for singleton set")
    void iteratorRemoveOnSingletonSet() {
        // given
        map = new SingletonMap<>();
        map.put("alpha", 1);
        Set<String> keys = map.keySet();
        Iterator<String> it = keys.iterator();
        assertTrue(it.hasNext(), "Singleton set iterator should have a next element");
        // advance to the element
        it.next();
        // when / then
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() on the singleton set must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Empty set returned by keySet() is immutable (clear throws)")
    void emptySetImmutability() {
        // given
        map = new SingletonMap<>();
        Set<String> keys = map.keySet();
        // when / then
        assertThrows(UnsupportedOperationException.class, keys::clear, "Calling clear() on the empty set must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Singleton set returned by keySet() is immutable (add/remove throw)")
    void singletonSetImmutability() {
        // given
        map = new SingletonMap<>();
        map.put("k", 100);
        Set<String> keys = map.keySet();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> keys.add("x"));
        assertThrows(UnsupportedOperationException.class, () -> keys.remove("k"));
    }

//     @Override
//     public int size() {
//         return initialized ? 1 : 0;
//     }

//     @Override
//     public boolean isEmpty() {
//         return !initialized;
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return initialized && (key == null ? k == null : key.equals(k));
//     }

//     @Override
//     public boolean containsValue(Object v) {
//         return initialized && (value == null ? v == null : value.equals(v));
//     }

//     @Override
//     public V get(Object k) {
//         return containsKey(k) ? value : null;
//     }

    /**
     * Stores a single entry. If the map already contains an entry it is replaced,
     * regardless of whether the new key is the same as the old one.
     */
//     @Override
//     public V put(K k, V v) {
//         V old = initialized ? value : null;
//         this.key = k;
//         this.value = v;
//         this.initialized = true;
//         return old;
//     }

    /**
     * Removal is not supported – the map can only be cleared via {@link #clear()}.
     */
//     @Override
//     public V remove(Object k) {
//         throw new UnsupportedOperationException("Removal of a single key is not supported; use clear()");
//     }

//     @Override
//     public void clear() {
//         // Reset to the uninitialised state – this is a legitimate operation.
//         this.key = null;
//         this.value = null;
//         this.initialized = false;
//     }

    /**
     * Returns an immutable set view of the keys. When the map is uninitialised the
     * returned set is empty; otherwise it contains exactly one element (which may be {@code null}).
     */
//     @Override
//     public Set<K> keySet() {
//         if (!initialized) {
//             // Unmodifiable empty set – iterator.remove() throws UnsupportedOperationException.
//             return Collections.unmodifiableSet(Collections.emptySet());
//         } else {
//             // Unmodifiable singleton set – iterator.remove() throws UnsupportedOperationException.
//             return Collections.unmodifiableSet(Collections.singleton(key));
//         }
//     }

//     @Override
//     public Collection<V> values() {
//         if (!initialized) {
//             return Collections.unmodifiableCollection(Collections.emptyList());
//         } else {
//             return Collections.unmodifiableCollection(Collections.singleton(value));
//         }
//     }

    /**
     * Returns an immutable {@link Set} of {@link Map.Entry}. When the map is uninitialised the set is empty.
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (!initialized) {
//             return Collections.unmodifiableSet(Collections.emptySet());
//         } else {
//             Entry<K, V> entry = new AbstractMap.SimpleImmutableEntry<>(key, value);
//             return Collections.unmodifiableSet(Collections.singleton(entry));
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m == null)
//             throw new NullPointerException("The supplied map is null");
//         if (m.isEmpty())
//             return;
//         // Only the first entry is kept – subsequent entries replace the previous one.
//         Iterator<? extends Entry<? extends K, ? extends V>> it = m.entrySet().iterator();
//         while (it.hasNext()) {
//             Entry<? extends K, ? extends V> e = it.next();
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Map))
//             return false;
//         return entrySet().equals(((Map<?, ?>) o).entrySet());
//     }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public String toString() {
        return entrySet().toString();
    }
}