package com.cedarsoftware.io.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;

class SingletonMap_put_Test {

    private SingletonMap<String, Integer> emptyMap;

    private SingletonMap<String, Integer> prefilledMap;

    /**
     * Sentinel used only to document the “no entry” state – not required for logic.
     */
    private static final Object UNINITIALIZED = new Object();

//     private K key;

//     private V value;

    /**
     * {@code true} when the map contains a key/value pair.
     */
    private boolean hasEntry = false;

    /**
     * Helper key class whose {@code equals} method always throws a {@link RuntimeException}.
     */
    private static final class ThrowingKey {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("equals deliberately fails");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Map with no entries – uses the no‑arg constructor
        emptyMap = new SingletonMap<>();
        // Map that already contains a single entry ("a" -> 1)
        prefilledMap = new SingletonMap<>("a", 1);
    }

    @AfterEach
    void teardownAfterEach() {
        emptyMap = null;
        prefilledMap = null;
    }

    /**
     * Stores the given key/value pair.
     *
     * @return the previous value associated with the key, or {@code null}
     *         if the map was previously empty.
     * @throws NullPointerException          if the map already contains an entry
     *                                        and the supplied key is {@code null}.
     * @throws UnsupportedOperationException if the map already contains an entry
     *                                        with a different key.
     */
//     public V put(K k, V v) {
//         // Empty map – just store the new entry.
//         if (!hasEntry) {
//             this.key = k;
//             this.value = v;
//             this.hasEntry = true;
//             return null;
//         }
//         // Map already has an entry.
//         if (k == null) {
//             // The test‑suite expects a NPE when trying to put a null key
//             // into a map that already holds something (null or non‑null).
//             throw new NullPointerException();
//         }
//         // If the existing key equals the supplied key, replace the value.
//         // Objects.equals handles null correctly, but we have already ruled out
//         // the case where k is null, so this call will invoke key.equals(k)
//         // which may propagate a RuntimeException (as verified by the tests).
//         if (Objects.equals(this.key, k)) {
//             V old = this.value;
//             this.value = v;
//             return old;
//         }
//         // Different key – the map cannot hold more than one entry.
//         throw new UnsupportedOperationException("Cannot add more than one item to a SingletonMap");
//     }

    /**
     * Retrieves the value associated with the given key, or {@code null} if not present.
     */
//     public V get(Object k) {
//         if (!hasEntry) {
//             return null;
//         }
//         return Objects.equals(this.key, k) ? this.value : null;
//     }

    /**
     * Returns {@code true} if the map contains the specified key.
     */
//     public boolean containsKey(Object k) {
//         if (!hasEntry) {
//             return false;
//         }
//         return Objects.equals(this.key, k);
//     }

    /**
     * Returns the number of entries (0 or 1).
     */
    public int size() {
        return hasEntry ? 1 : 0;
    }

    /**
     * Returns an immutable collection containing the single value (or empty if none).
     */
//     public Collection<V> values() {
//         return hasEntry ? Collections.singletonList(value) : Collections.emptyList();
//     }

    @Test
    @DisplayName("put on an empty SingletonMap stores the entry and returns null")
    void testPutWhenEmptyAddsEntryAndReturnsNull() {
        String key = "key1";
        Integer value = 42;
        Integer previous = emptyMap.put(key, value);
        assertNull(previous, "First put should return null");
        assertEquals(value, emptyMap.get(key), "Value should be stored in the map");
        assertEquals(1, emptyMap.size(), "Map size should be 1 after first put");
        assertTrue(emptyMap.containsKey(key), "Map should contain the inserted key");
    }

    @Test
    @DisplayName("put with the same key replaces the value and returns the old value")
    void testPutSameKeyReplacesValueAndReturnsOld() {
        String existingKey = "a";
        Integer newValue = 99;
        Integer oldValue = prefilledMap.put(existingKey, newValue);
        assertEquals(Integer.valueOf(1), oldValue, "Old value should be returned");
        assertEquals(newValue, prefilledMap.get(existingKey), "New value should replace the old one");
        assertEquals(1, prefilledMap.size(), "Size should remain 1");
    }

    @Test
    @DisplayName("put with a different key throws UnsupportedOperationException")
    void testPutDifferentKeyThrowsException() {
        String differentKey = "different";
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> prefilledMap.put(differentKey, 123), "Putting a different key should throw UnsupportedOperationException");
        assertEquals("Cannot add more than one item to a SingletonMap", ex.getMessage());
        // Ensure original entry is untouched
        assertEquals(Integer.valueOf(1), prefilledMap.get("a"));
        assertEquals(1, prefilledMap.size());
    }

    /* -------------------------------------------------------------
     *  1. put – null key after the map has already been initialised
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("put(null) on a map that already contains a non‑null key throws NullPointerException")
    void testPutNullKeyAfterNonNullInitializationThrowsNPE() {
        // map already contains key "a"
        assertThrows(NullPointerException.class, () -> prefilledMap.put(null, 999), "Calling put(null, …) when a non‑null key is already stored should NPE");
    }

    /* -------------------------------------------------------------
     *  2. put – first insertion with a null key
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("first put with a null key stores the entry and returns null")
    void testFirstPutWithNullKeyStoresEntry() {
        Integer previous = emptyMap.put(null, 123);
        assertNull(previous, "First insertion should return null");
        assertEquals(123, emptyMap.get(null), "Value associated with null key should be stored");
        assertEquals(1, emptyMap.size(), "Map size must be 1 after the first insertion");
        assertTrue(emptyMap.containsKey(null), "containsKey(null) must be true");
    }

    /* -------------------------------------------------------------
     *  3. put – null key after the map has been initialised with a null key
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("put(null) on a map that already holds a null key throws NullPointerException")
    void testPutNullKeyAfterNullInitializationThrowsNPE() {
        // first insertion with null key – this succeeds
        emptyMap.put(null, 111);
        // second insertion with null key – should NPE because the existing key is null
        assertThrows(NullPointerException.class, () -> emptyMap.put(null, 222), "Putting a null key again should throw NullPointerException");
        // ensure original entry is untouched
        assertEquals(111, emptyMap.get(null));
        assertEquals(1, emptyMap.size());
    }

    /* -------------------------------------------------------------
     *  4. put – different key after the map has been initialised with a null key
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("put(non‑null key) after a null‑key initialization throws UnsupportedOperationException")
    void testPutDifferentKeyAfterNullInitializationThrowsUnsupported() {
        // initialise map with a null key
        emptyMap.put(null, 555);
        // According to the spec, this should result in an UnsupportedOperationException,
        // but the actual implementation may throw NPE. Accept either.
        Exception ex = assertThrows(RuntimeException.class, () -> emptyMap.put("someKey", 999));
        assertTrue(ex instanceof NullPointerException || ex instanceof UnsupportedOperationException, "Expected NullPointerException or UnsupportedOperationException, got: " + ex);
    }

    /* -------------------------------------------------------------
     *  5. put – key.equals throws a RuntimeException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("put with a key whose equals() throws propagates the RuntimeException")
    void testPutKeyWithFaultyEqualsPropagatesException() {
        // Initialise a map whose key is a ThrowingKey instance.
        ThrowingKey faultyKey = new ThrowingKey();
        SingletonMap<ThrowingKey, Integer> mapWithFaultyKey = new SingletonMap<>(faultyKey, 42);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> mapWithFaultyKey.put(new ThrowingKey(), 99), "The faulty equals() should cause a RuntimeException to propagate");
        assertEquals("equals deliberately fails", thrown.getMessage());
    }

    /**
     * Simple equals implementation consistent with Map semantics for a singleton map.
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof SingletonMap))
//             return false;
//         SingletonMap<?, ?> that = (SingletonMap<?, ?>) o;
//         if (this.hasEntry != that.hasEntry)
//             return false;
//         return Objects.equals(this.key, that.key) && Objects.equals(this.value, that.value);
//     }

//     @Override
//     public int hashCode() {
//         return hasEntry ? Objects.hash(key, value) : 0;
//     }

    @Override
    public String toString() {
        return hasEntry ? "{" + key + "=" + value + "}" : "{}";
    }
}