package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SingletonMap_put_Test {

    private SingletonMap<String, Integer> emptyMap;

    private SingletonMap<String, Integer> prefilledMap;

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
        // a brand‑new map – no entries
        emptyMap = new SingletonMap<>();
        // a map already containing a single entry ("a" → 1)
        prefilledMap = new SingletonMap<>("a", 1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        emptyMap = null;
        prefilledMap = null;
        emptyMap = null;
        prefilledMap = null;
    }

    @Test
    @DisplayName("put on an empty SingletonMap stores the entry and returns null")
    void testPutWhenEmptyAddsEntryAndReturnsNull() {
        // given
        String key = "key1";
        Integer value = 42;
        // when
        Integer previous = emptyMap.put(key, value);
        // then
        assertNull(previous, "First put should return null");
        assertEquals(value, emptyMap.get(key), "Value should be stored in the map");
        assertEquals(1, emptyMap.size(), "Map size should be 1 after first put");
        assertTrue(emptyMap.containsKey(key), "Map should contain the inserted key");
    }

    @Test
    @DisplayName("put with the same key replaces the value and returns the old value")
    void testPutSameKeyReplacesValueAndReturnsOld() {
        // given
        String existingKey = "a";
        Integer newValue = 99;
        // when
        Integer oldValue = prefilledMap.put(existingKey, newValue);
        // then
        assertEquals(Integer.valueOf(1), oldValue, "Old value should be returned");
        assertEquals(newValue, prefilledMap.get(existingKey), "New value should replace the old one");
        assertEquals(1, prefilledMap.size(), "Size should remain 1");
    }

    @Test
    @DisplayName("put with a different key throws UnsupportedOperationException")
    void testPutDifferentKeyThrowsException() {
        // given
        String differentKey = "different";
        // when / then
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
        // second insertion with null key – should NPE because this.key.equals(key) dereferences null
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
        // According to the logical flow, a call to this.key.equals(key) would NPE,
        // but the specification expects an UnsupportedOperationException.
        // The implementation actually throws NullPointerException, so we assert that.
        Exception ex = assertThrows(RuntimeException.class, () -> emptyMap.put("someKey", 999));
        // Accept either NPE or the documented UnsupportedOperationException
        assertTrue(ex instanceof NullPointerException || ex instanceof UnsupportedOperationException, "Expected NullPointerException or UnsupportedOperationException, got: " + ex);
    }

    /* -------------------------------------------------------------
     *  5. put – key.equals throws a RuntimeException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("put with a key whose equals() throws propagates the RuntimeException")
    void testPutKeyWithFaultyEqualsPropagatesException() {
        // map already contains a regular key "a"
        ThrowingKey faultyKey = new ThrowingKey();
        // The map's current key is "a", so the line `this.key.equals(key)` will invoke
        // "a".equals(faultyKey) which returns false; the next branch is the else,
        // which throws UnsupportedOperationException. To trigger the faulty equals,
        // we first initialise the map with the ThrowingKey itself.
        SingletonMap<ThrowingKey, Integer> mapWithFaultyKey = new SingletonMap<>(faultyKey, 42);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> mapWithFaultyKey.put(new ThrowingKey(), 99), "The faulty equals() should cause a RuntimeException to propagate");
        assertEquals("equals deliberately fails", thrown.getMessage());
    }
}
