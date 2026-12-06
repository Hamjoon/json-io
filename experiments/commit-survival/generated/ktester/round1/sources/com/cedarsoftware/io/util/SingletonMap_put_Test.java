package com.cedarsoftware.io.util;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

// class SingletonMap_put_Test implements Map<K, V> {

    private SingletonMap<String, Integer> map;

    /**
     * Marker object used to indicate that the map is empty.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The stored key – may be {@code null}.
     */
    private Object key = UNINITIALIZED;

    /**
     * The stored value – may be {@code null}.
     */
//     private V value;

    /**
     * A key whose {@code equals} method throws an exception when invoked.
     */
    private static final class ExplodingKey {

        private final String id;

        ExplodingKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            // The first call (during insertion) does not invoke equals on this instance.
            // The second call (during replacement) will invoke equals on the stored instance,
            // which we make explode.
            if (this == o)
                return true;
            if (o instanceof ExplodingKey) {
                // Simulate a failure when equals is called on the stored instance.
                throw new RuntimeException("boom");
            }
            return false;
        }

        @Override
        public int hashCode() {
            return id != null ? id.hashCode() : 0;
        }

        @Override
        public String toString() {
            return "ExplodingKey{" + id + '}';
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh, empty SingletonMap for each test
        map = new SingletonMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        map = null;
    }

//     @Test
//     @DisplayName("put on an empty SingletonMap stores the entry and returns null")
//     void putWhenEmpty_ShouldStoreAndReturnNull() {
//         // given
//         String key = "one";
//         Integer value = 1;
//         // when
//         Integer result = map.put(key, value);
//         // then
//         assertNull(result, "First put should return null");
//         assertEquals(value, map.get(key), "Map should contain the inserted value");
//         assertEquals(1, map.size(), "Map size should be 1 after first insertion");
//     }

//     @Test
//     @DisplayName("put with the same key replaces the value and returns the old value")
//     void putWithSameKey_ShouldReplaceAndReturnOldValue() {
//         // given
//         String key = "duplicate";
//         Integer firstValue = 10;
//         Integer secondValue = 20;
//         // initial entry
//         map.put(key, firstValue);
//         // when
//         Integer oldValue = map.put(key, secondValue);
//         // then
//         assertEquals(firstValue, oldValue, "put should return the previous value");
//         assertEquals(secondValue, map.get(key), "Map should contain the new value");
//         assertEquals(1, map.size(), "Map size must remain 1");
//     }

//     @Test
//     @DisplayName("put with a different key throws UnsupportedOperationException")
//     void putWithDifferentKey_ShouldThrow() {
//         // given
//         // occupy the singleton slot
//         map.put("firstKey", 100);
//         // when / then
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.put("secondKey", 200), "Adding a second distinct key must throw");
//         assertEquals("Cannot add more than one item to a SingletonMap", ex.getMessage());
//     }

//     @Test
//     @DisplayName("put on a map constructed with initial key/value behaves like a pre‑populated map")
//     void putOnPrepopulatedMap_ShouldAllowSameKeyAndRejectDifferentKey() {
//         // given a map already containing a key/value pair via constructor
//         SingletonMap<String, Integer> prePopulated = new SingletonMap<>("initKey", 5);
//         // when putting the same key
//         Integer old = prePopulated.put("initKey", 10);
//         // then
//         assertEquals(5, old, "Old value should be returned");
//         assertEquals(10, prePopulated.get("initKey"), "Value should be updated");
//         assertEquals(1, prePopulated.size(), "Size stays 1");
//         // and when putting a different key it should fail
//         assertThrows(UnsupportedOperationException.class, () -> prePopulated.put("otherKey", 20), "Different key should not be allowed");
//     }

    // ---------- Group: put when map is empty (side‑effect verification) ----------
//     @Test
//     @DisplayName("First put returns null, second get returns stored value")
//     void putEmpty_FirstInsertAndSideEffect() {
//         // first insertion
//         Integer result = map.put("firstKey", 42);
//         assertNull(result, "First put must return null");
//         // side‑effect verification
//         Integer stored = map.get("firstKey");
//         assertEquals(42, stored, "After first put, get(key) must return the stored value");
//     }

    // ---------- Group: put with the same key (replace existing value) ----------
//     @Test
//     @DisplayName("Replace existing value returns old value and updates the map")
//     void putSameKey_ReplaceAndVerify() {
//         // initial
//         map.put("firstKey", 100);
//         Integer old = map.put("firstKey", 200);
//         assertEquals(100, old, "Old value should be returned on replacement");
//         Integer current = map.get("firstKey");
//         assertEquals(200, current, "Map must contain the new value after replacement");
//     }

    // ---------- Group: put with a different key (unsupported operation) ----------
//     @Test
//     @DisplayName("Attempt to insert a different key throws and leaves map unchanged")
//     void putDifferentKey_ThrowsAndUnchanged() {
//         // occupy
//         map.put("firstKey", 123);
//         // attempt second distinct key
//         assertThrows(UnsupportedOperationException.class, () -> map.put("differentKey", 999), "Inserting a second distinct key must throw");
//         // verify original entry still present
//         assertEquals(123, map.get("firstKey"), "Original value must remain after failed put");
//         assertEquals(1, map.size(), "Size must stay 1 after failed insertion");
//     }

    // ---------- Group: put with null key and null value ----------
//     @Test
//     @DisplayName("Insert null key/value pair, then replace null value")
//     void putNullKeyAndValue_Sequence() {
//         // first insertion (null key, null value)
//         Integer r1 = map.put(null, null);
//         assertNull(r1, "First put with null key/value should return null");
//         assertNull(map.get(null), "Map must return null for null key after first insertion");
//         // replace value for same null key
//         Integer r2 = map.put(null, 777);
//         assertNull(r2, "Replacing null value should return previous null");
//         assertEquals(777, map.get(null), "New value must be stored for null key");
//     }

    // ---------- Group: put with null value replacement ----------
//     @Test
//     @DisplayName("Replace non‑null value with null")
//     void putReplaceWithNullValue() {
//         // initial non‑null
//         map.put("someKey", 555);
//         Integer old = map.put("someKey", null);
//         assertEquals(555, old, "Old non‑null value must be returned");
//         assertNull(map.get("someKey"), "Value must become null after replacement");
//     }

    // ---------- Group: put after clear resets singleton state ----------
//     @Test
//     @DisplayName("clear() resets the map, allowing a new distinct key")
//     void putAfterClear_AllowsNewKey() {
//         // first insertion
//         map.put("firstKey", 111);
//         assertEquals(111, map.get("firstKey"));
//         // clear the map
//         map.clear();
//         assertTrue(map.isEmpty(), "Map must be empty after clear");
//         // new insertion with a different key
//         Integer r = map.put("secondKey", 222);
//         assertNull(r, "Put after clear must behave like first insertion");
//         assertEquals(222, map.get("secondKey"));
//         assertEquals(1, map.size());
//     }

    // ---------- Group: put with non-null key after null key stored (NPE) ----------
//     @Test
//     @DisplayName("Attempting to put a non‑null key after a null key causes NPE")
//     void putNonNullAfterNullKey_NullPointerException() {
//         // store null key
//         map.put(null, 123);
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> map.put("someKey", 456), "Calling equals on a null stored key must throw NPE");
//         // message may be null; we only care that NPE is thrown
//         // original entry must stay unchanged
//         assertEquals(123, map.get(null));
//         assertEquals(1, map.size());
//     }

    // ---------- Group: put with null key after null key stored (NPE) ----------
//     @Test
//     @DisplayName("Replacing a null key's value triggers NPE because stored key is null")
//     void putReplaceNullKey_NullPointerException() {
//         // first insertion
//         map.put(null, 111);
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> map.put(null, 222), "equals() on null stored key should throw NPE");
//         // verify map unchanged
//         assertEquals(111, map.get(null));
//         assertEquals(1, map.size());
//     }

    // ---------- Group: put with null key after non‑null key stored (UnsupportedOperationException) ----------
//     @Test
//     @DisplayName("Putting a null key when a non‑null key exists throws UnsupportedOperationException")
//     void putNullKeyWhenNonNullExists_UnsupportedOperation() {
//         // occupy with non‑null key
//         map.put("nonNullKey", 999);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.put(null, 111), "Inserting null key with existing non‑null key must fail");
//         assertEquals("Cannot add more than one item to a SingletonMap", ex.getMessage());
//         // original entry unchanged
//         assertEquals(999, map.get("nonNullKey"));
//         assertEquals(1, map.size());
//     }

//     @Override
//     public V put(K k, V v) {
//         // Empty map – just store the entry.
//         if (key == UNINITIALIZED) {
//             key = k;
//             value = v;
//             return null;
//         }
//         // Same key – replace the value and return the old one.
//         if (Objects.equals(key, k)) {
//             V old = value;
//             value = v;
//             return old;
//         }
//         // Different key – singleton maps cannot hold more than one distinct key.
//         throw new UnsupportedOperationException("Cannot add more than one item to a SingletonMap");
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
    public void clear() {
        // Reset to the empty state.
        key = UNINITIALIZED;
        value = null;
    }

    @Override
    public int size() {
        return (key == UNINITIALIZED) ? 0 : 1;
    }

    @Override
    public boolean isEmpty() {
        return key == UNINITIALIZED;
    }

//     @Override
//     public Set<K> keySet() {
//         if (key == UNINITIALIZED) {
//             return Collections.emptySet();
//         }
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return Collections.singleton(k);
//     }

//     @Override
//     public Collection<V> values() {
//         if (key == UNINITIALIZED) {
//             return Collections.emptyList();
//         }
//         return Collections.singleton(value);
//     }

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

    @Override
    public boolean containsValue(Object v) {
        return (key != UNINITIALIZED) && Objects.equals(value, v);
    }

//     @Override
//     public V remove(Object k) {
//         throw new UnsupportedOperationException("remove() is not supported by SingletonMap");
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         throw new UnsupportedOperationException("putAll() is not supported by SingletonMap");
//     }

//     @Override
//     public boolean equals(Object o) {
//         return Map.super.equals(o);
//     }

//     @Override
//     public int hashCode() {
//         return Map.super.hashCode();
//     }

//     @Override
//     public String toString() {
//         if (key == UNINITIALIZED) {
//             return "{}";
//         }
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return "{" + k + "=" + value + '}';
//     }
}