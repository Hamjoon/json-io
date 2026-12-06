package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.Collections;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonMap_keySet_Test {

    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> singletonMap;

    @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
        // Constructor with initial key/value is available in the production code.
        singletonMap = new SingletonMap<>("k", "v");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        emptyMap = null;
        singletonMap = null;
    }

    /**
     * Provides the list of mutating operations to be tested for immutability.
     */
    private static Stream<String> mutatingOperations() {
        return Stream.of("add", "remove", "clear", "iteratorRemove");
    }

    @Test
    void keySetReturnsEmptySetWhenMapIsEmpty() {
        Set<String> ks = emptyMap.keySet();
        assertNotNull(ks, "keySet should never be null");
        assertTrue(ks.isEmpty(), "keySet of an empty SingletonMap must be empty");
        // The implementation returns the shared immutable empty set.
        assertSame(Collections.emptySet(), ks, "Empty keySet should be the shared immutable empty set");
    }

    @Test
    void keySetReturnsSingletonWhenMapHasKey() {
        Set<String> ks = singletonMap.keySet();
        assertNotNull(ks, "keySet should never be null");
        assertEquals(1, ks.size(), "keySet of a populated SingletonMap must contain exactly one element");
        assertEquals(Collections.singleton("k"), ks, "keySet should contain the map's key");
    }

//     @Test
//     void keySetIsImmutable() {
//         Set<String> ks = singletonMap.keySet();
//         switch(operation) {
//             case "add" ->
//                 assertThrows(UnsupportedOperationException.class, () -> ks.add("x"), "add() must throw UnsupportedOperationException");
//             case "remove" ->
//                 assertThrows(UnsupportedOperationException.class, () -> ks.remove("k"), "remove() must throw UnsupportedOperationException");
//             case "clear" ->
//                 assertThrows(UnsupportedOperationException.class, () -> ks.clear(), "clear() must throw UnsupportedOperationException");
//             case "iteratorRemove" ->
//                 assertThrows(UnsupportedOperationException.class, () -> ks.iterator().remove(), "Iterator.remove() must throw UnsupportedOperationException");
//             default ->
//                 fail("Unexpected operation: " + operation);
//         }
//     }

    @Test
    void keySetReflectsKeyAfterPutOnPreviouslyEmptyMap() {
        // Pre‑condition: empty map has an empty keySet.
        assertTrue(emptyMap.keySet().isEmpty(), "Pre‑condition: empty map should have empty keySet");
        // Perform the mutation.
        emptyMap.put("newKey", "newVal");
        // Verify the new key appears.
        Set<String> ks = emptyMap.keySet();
        assertEquals(1, ks.size(), "After put, keySet should contain one element");
        assertTrue(ks.contains("newKey"), "keySet should contain the key that was put");
    }

    /* -------------------------------------------------------------
     *  4. After put() with a null key – null is a legal key.
     * ------------------------------------------------------------- */
    @Test
    void keySetAfterPutWithNullKey() {
        emptyMap.put(null, "nullValue");
        Set<String> ks = emptyMap.keySet();
        assertEquals(1, ks.size(), "keySet should contain exactly one element after putting null key");
        assertTrue(ks.contains(null), "keySet must contain the null key");
        // Verify immutability (same as other immutability test, but exercised here as well).
        assertThrows(UnsupportedOperationException.class, () -> ks.add("anything"), "Returned keySet must be unmodifiable");
    }

    /* -------------------------------------------------------------
     *  6. After clear() – map returns to the empty state.
     * ------------------------------------------------------------- */
    @Test
    void keySetAfterClearReturnsEmptySet() {
        // Populate the map first.
        emptyMap.put("tempKey", "tempVal");
        assertFalse(emptyMap.keySet().isEmpty(), "Pre‑condition: map should have a key after put");
        // Clear the map.
        emptyMap.clear();
        // Verify that keySet behaves like a freshly created map.
        Set<String> ks = emptyMap.keySet();
        assertTrue(ks.isEmpty(), "After clear, keySet must be empty");
        assertSame(Collections.emptySet(), ks, "After clear, keySet should be the shared immutable empty set");
    }

    /* -------------------------------------------------------------
     *  7. Re‑putting a different key – the latest key wins.
     * ------------------------------------------------------------- */
    @Test
    void keySetAfterReputtingDifferentKeyReflectsLatestKey() {
        // First insertion.
        emptyMap.put("firstKey", "firstVal");
        assertEquals(Collections.singleton("firstKey"), emptyMap.keySet(), "After first put, keySet should contain the first key");
        // Second insertion with a new key.
        emptyMap.put("newKey", "newVal");
        // The map should now expose only the new key.
        Set<String> ks = emptyMap.keySet();
        assertEquals(1, ks.size(), "After re‑putting, keySet must still contain exactly one element");
        assertTrue(ks.contains("newKey"), "keySet must reflect the most recent key");
        assertFalse(ks.contains("firstKey"), "Old key must no longer be present in keySet");
    }
}