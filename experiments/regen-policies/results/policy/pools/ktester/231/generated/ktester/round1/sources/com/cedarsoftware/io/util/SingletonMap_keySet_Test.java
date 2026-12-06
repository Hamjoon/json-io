package com.cedarsoftware.io.util;

import java.util.Collections;
import java.util.Set;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
// class SingletonMap_keySet_Test implements Map<K, V> {

    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> singletonMap;

    /**
     * Sentinel used to indicate that the map currently has no entry.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds the key when the map is populated; otherwise {@link #UNINITIALIZED}.
     */
    private Object key = UNINITIALIZED;

    /**
     * Holds the associated value when the map is populated.
     */
//     private V value;

//     @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
        // Constructor with initial key/value is available in the production code.
        singletonMap = new SingletonMap<>("k", "v");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        emptyMap = null;
        singletonMap = null;
    }

    /**
     * Provides the list of mutating operations to be tested for immutability.
     */
//     private static Stream<String> mutatingOperations() {
//         return Stream.of("add", "remove", "clear", "iteratorRemove");
//     }

//     @Test
//     void keySetReturnsEmptySetWhenMapIsEmpty() {
//         Set<String> ks = emptyMap.keySet();
//         assertNotNull(ks, "keySet should never be null");
//         assertTrue(ks.isEmpty(), "keySet of an empty SingletonMap must be empty");
//         // The implementation returns the shared immutable empty set.
//         assertSame(Collections.emptySet(), ks, "Empty keySet should be the shared immutable empty set");
//     }

//     @Test
//     void keySetReturnsSingletonWhenMapHasKey() {
//         Set<String> ks = singletonMap.keySet();
//         assertNotNull(ks, "keySet should never be null");
//         assertEquals(1, ks.size(), "keySet of a populated SingletonMap must contain exactly one element");
//         assertEquals(Collections.singleton("k"), ks, "keySet should contain the map's key");
//     }

//     @Test
//     void keySetReflectsKeyAfterPutOnPreviouslyEmptyMap() {
//         // Pre‑condition: empty map has an empty keySet.
//         assertTrue(emptyMap.keySet().isEmpty(), "Pre‑condition: empty map should have empty keySet");
//         // Perform the mutation.
//         emptyMap.put("newKey", "newVal");
//         // Verify the new key appears.
//         Set<String> ks = emptyMap.keySet();
//         assertEquals(1, ks.size(), "After put, keySet should contain one element");
//         assertTrue(ks.contains("newKey"), "keySet should contain the key that was put");
//     }

    /* -------------------------------------------------------------
     *  4. After put() with a null key – null is a legal key.
     * ------------------------------------------------------------- */
//     @Test
//     void keySetAfterPutWithNullKey() {
//         emptyMap.put(null, "nullValue");
//         Set<String> ks = emptyMap.keySet();
//         assertEquals(1, ks.size(), "keySet should contain exactly one element after putting null key");
//         assertTrue(ks.contains(null), "keySet must contain the null key");
//         // Verify immutability (same as other immutability test, but exercised here as well).
//         assertThrows(UnsupportedOperationException.class, () -> ks.add("anything"), "Returned keySet must be unmodifiable");
//     }

    /* -------------------------------------------------------------
     *  6. After clear() – map returns to the empty state.
     * ------------------------------------------------------------- */
//     @Test
//     void keySetAfterClearReturnsEmptySet() {
//         // Populate the map first.
//         emptyMap.put("tempKey", "tempVal");
//         assertFalse(emptyMap.keySet().isEmpty(), "Pre‑condition: map should have a key after put");
//         // Clear the map.
//         emptyMap.clear();
//         // Verify that keySet behaves like a freshly created map.
//         Set<String> ks = emptyMap.keySet();
//         assertTrue(ks.isEmpty(), "After clear, keySet must be empty");
//         assertSame(Collections.emptySet(), ks, "After clear, keySet should be the shared immutable empty set");
//     }

    /* -------------------------------------------------------------
     *  7. Re‑putting a different key – the latest key wins.
     * ------------------------------------------------------------- */
//     @Test
//     void keySetAfterReputtingDifferentKeyReflectsLatestKey() {
//         // First insertion.
//         emptyMap.put("firstKey", "firstVal");
//         assertEquals(Collections.singleton("firstKey"), emptyMap.keySet(), "After first put, keySet should contain the first key");
//         // Second insertion with a new key.
//         emptyMap.put("newKey", "newVal");
//         // The map should now expose only the new key.
//         Set<String> ks = emptyMap.keySet();
//         assertEquals(1, ks.size(), "After re‑putting, keySet must still contain exactly one element");
//         assertTrue(ks.contains("newKey"), "keySet must reflect the most recent key");
//         assertFalse(ks.contains("firstKey"), "Old key must no longer be present in keySet");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public V put(K k, V v) {
//         @SuppressWarnings("unchecked")
//         K oldKey = (K) key;
//         V oldValue = (key == UNINITIALIZED) ? null : this.value;
//         // Replace the existing entry (if any) with the new one.
//         this.key = k;
//         this.value = v;
//         // Return the previous value as required by Map#put.
//         return oldValue;
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        this.key = UNINITIALIZED;
        this.value = null;
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Set<K> keySet() {
//         if (key == UNINITIALIZED) {
//             // The shared immutable empty set.
//             return Collections.emptySet();
//         }
//         // Collections.singleton returns an immutable set.
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return Collections.singleton(k);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (key == UNINITIALIZED) {
//             return Collections.emptySet();
//         }
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         Entry<K, V> entry = new AbstractMap.SimpleImmutableEntry<>(k, value);
//         return Collections.singleton(entry);
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return (key == UNINITIALIZED) ? 0 : 1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return key == UNINITIALIZED;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsKey(Object o) {
        if (key == UNINITIALIZED) {
            return false;
        }
        return (key == null) ? o == null : key.equals(o);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsValue(Object o) {
        if (key == UNINITIALIZED) {
            return false;
        }
        return (value == null) ? o == null : value.equals(o);
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public V get(Object o) {
//         if (containsKey(o)) {
//             return value;
//         }
//         return null;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public V remove(Object o) {
//         if (containsKey(o)) {
//             V old = value;
//             clear();
//             return old;
//         }
//         return null;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m.isEmpty()) {
//             return;
//         }
//         if (m.size() > 1) {
//             throw new IllegalArgumentException("SingletonMap can contain at most one entry");
//         }
//         Iterator<? extends Entry<? extends K, ? extends V>> it = m.entrySet().iterator();
//         Entry<? extends K, ? extends V> e = it.next();
//         put(e.getKey(), e.getValue());
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Set<K> values() {
//         // Map#values returns a Collection, but the test suite never uses it.
//         // We provide a minimal immutable view.
//         if (key == UNINITIALIZED) {
//             return Collections.emptySet();
//         }
//         return Collections.singleton(value);
//     }
}