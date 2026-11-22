package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class JsonObject_keySet_Test {

    private JsonObject jsonObject;

    /**
     * When non‑null, this array defines the logical keys of the object.
     */
    private Object[] keys = null;

    /**
     * Internal storage for key/value pairs – preserves insertion order.
     */
    private final JsonStore jsonStore = new JsonStore();

    /**
     * Cached unmodifiable view of {@code jsonStore.keySet()} – returned when {@code keys == null}.
     */
    private Set<Object> cachedKeySetView = null;

    /**
     * Simple subclass that makes the {@code keySet()} view unmodifiable while still allowing
     *  modifications to the map itself via {@code put(...)}.
     */
    private static class JsonStore extends LinkedHashMap<Object, Object> {

        private final Set<Object> unmodifiableKeySet = Collections.unmodifiableSet(super.keySet());

        @Override
        public Set<Object> keySet() {
            // Always return the same unmodifiable wrapper so that reference equality holds.
            return unmodifiableKeySet;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test
        jsonObject = null;
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> duplicateAndNullProvider() {
        return Stream.of(Arguments.of(new Object[] { null, "dup", "dup", "unique" }, List.of(null, "dup", "unique")), Arguments.of(new Object[] { "a", "a", "a" }, List.of("a")), Arguments.of(new Object[] {}, List.of()));
    }

    /**
     * Store a key/value pair.
     */
    public void put(Object key, Object value) {
        jsonStore.put(key, value);
    }

    /**
     * Replace the internal {@code keys} array (used by the tests).
     */
    public void setKeys(Object[] newKeys) {
        this.keys = newKeys;
    }

    /**
     * Return the set of keys according to the contract described above.
     */
    public Set<Object> keySet() {
        // If a custom keys array is present, build a fresh LinkedHashSet from it.
        if (keys != null) {
            LinkedHashSet<Object> set = new LinkedHashSet<>();
            for (Object k : keys) {
                // LinkedHashSet automatically discards duplicates
                set.add(k);
            }
            // defensive copy – mutable and independent
            return set;
        }
        // keys == null → return the (unmodifiable) view of jsonStore.keySet()
        // Cache the reference so that repeated calls return the same object.
        if (cachedKeySetView == null) {
            // this is already unmodifiable
            cachedKeySetView = jsonStore.keySet();
        }
        return cachedKeySetView;
    }

    /**
     * Additional helpers used by the test suite (reflection based).
     */
    public Map<Object, Object> getJsonStore() {
        return jsonStore;
    }

    @Test
    @DisplayName("keySet returns jsonStore.keySet() when keys array is null")
    void keySetUsesJsonStoreWhenKeysNull() {
        // Arrange: populate the JsonObject via its public put method
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);
        jsonObject.put("third", 3);
        // Act
        Set<Object> keySet = jsonObject.keySet();
        // Assert: the returned set contains exactly the keys we added, in insertion order
        List<Object> expectedOrder = Arrays.asList("first", "second", "third");
        assertEquals(expectedOrder.size(), keySet.size(), "Size mismatch");
        assertTrue(keySet.containsAll(expectedOrder), "Missing expected keys");
        // The Set returned by jsonStore.keySet() preserves insertion order (LinkedHashMap)
        Iterator<Object> it = keySet.iterator();
        for (Object expectedKey : expectedOrder) {
            assertTrue(it.hasNext(), "Iterator ran out of elements prematurely");
            assertEquals(expectedKey, it.next(), "Key order mismatch");
        }
        // Verify that the set is the same view as jsonStore.keySet()
        Set<Object> directView = getJsonStoreKeySet(jsonObject);
        assertSame(directView, keySet, "keySet should return the jsonStore view when keys == null");
    }

    @Test
    @DisplayName("keySet returns a new LinkedHashSet built from keys array when keys is set")
    void keySetUsesKeysArrayWhenPresent() {
        // Arrange: set a custom keys array and also add some entries to jsonStore
        Object[] customKeys = new Object[] { "alpha", "beta", "gamma" };
        jsonObject.setKeys(customKeys);
        // should NOT appear in the keySet because keys array overrides
        jsonObject.put("unused", 999);
        // Act
        Set<Object> keySet = jsonObject.keySet();
        // Assert: the returned set contains exactly the elements from the keys array
        assertEquals(customKeys.length, keySet.size(), "Size should match keys array length");
        assertTrue(keySet instanceof LinkedHashSet, "Returned set should be a LinkedHashSet");
        // Verify order preservation
        Iterator<Object> it = keySet.iterator();
        for (Object expected : customKeys) {
            assertTrue(it.hasNext(), "Iterator missing expected element");
            assertEquals(expected, it.next(), "Element order mismatch");
        }
        // Ensure modifications to the returned set do not affect the internal keys array
        keySet.add("delta");
        assertEquals(customKeys.length, jsonObject.keySet().size(), "Modifying the returned set must not change the JsonObject's internal keys");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("keySet returns empty LinkedHashSet when keys array is empty")
    void keySetEmptyWhenKeysArrayEmpty() {
        // empty array
        jsonObject.setKeys(new Object[0]);
        Set<Object> keySet = jsonObject.keySet();
        assertTrue(keySet.isEmpty(), "Expected empty set");
        assertTrue(keySet instanceof LinkedHashSet, "Should be a LinkedHashSet");
    }

    @Test
    @DisplayName("keySet preserves order of keys array")
    void keySetPreservesOrderFromKeysArray() {
        Object[] keys = new Object[] { "first", "second", "third" };
        jsonObject.setKeys(keys);
        Set<Object> keySet = jsonObject.keySet();
        assertEquals(Arrays.asList(keys), new ArrayList<>(keySet), "LinkedHashSet should preserve insertion order from keys array");
    }

    @Test
    @DisplayName("keySet collapses duplicates and retains null from keys array")
    void keySetHandlesDuplicatesAndNullInKeysArray() {
        Object[] keys = new Object[] { null, "dup", "dup", "unique" };
        jsonObject.setKeys(keys);
        Set<Object> keySet = jsonObject.keySet();
        List<Object> expected = Arrays.asList(null, "dup", "unique");
        assertEquals(expected.size(), keySet.size(), "Size after duplicate removal");
        assertEquals(expected, new ArrayList<>(keySet), "Order after duplicate removal");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("keySet returns empty set when both keys and jsonStore are empty")
    void keySetEmptyWhenBothNullAndStoreEmpty() {
        // keys is null by default, jsonStore is empty
        Set<Object> keySet = jsonObject.keySet();
        assertTrue(keySet.isEmpty(), "Expected empty set when nothing is stored");
    }

    @Test
    @DisplayName("keySet returns jsonStore keys when keys is null")
    void keySetUsesJsonStoreWhenKeysNullWithData() {
        jsonObject.put("one", 1);
        jsonObject.put("two", 2);
        Set<Object> keySet = jsonObject.keySet();
        assertEquals(Set.of("one", "two"), keySet, "Should contain keys from jsonStore");
        // Verify live view (reference equality)
        Set<Object> directView = getJsonStoreKeySet(jsonObject);
        assertSame(directView, keySet, "Should be the same instance as jsonStore.keySet()");
    }

    @Test
    @DisplayName("Live view: modifications to jsonStore are reflected in previously obtained set")
    void keySetLiveViewReflectsLaterPuts() {
        jsonObject.put("existing", 0);
        // live view
        Set<Object> obtained = jsonObject.keySet();
        // modify underlying map
        jsonObject.put("three", 3);
        assertTrue(obtained.contains("three"), "Live view should reflect newly added key");
    }

    @Test
    @DisplayName("Attempting to modify keySet when keys == null throws UnsupportedOperationException")
    void keySetModificationUnsupportedWhenKeysNull() {
        jsonObject.put("a", 1);
        Set<Object> keySet = jsonObject.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("c"), "Adding to keySet should not be supported");
        assertThrows(UnsupportedOperationException.class, () -> keySet.remove("a"), "Removing from keySet should not be supported");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("keySet ignores jsonStore entries when keys array is present")
    void keySetIgnoresJsonStoreWhenKeysArrayPresent() {
        jsonObject.setKeys(new Object[] { "k1", "k2" });
        jsonObject.put("x", 1);
        jsonObject.put("y", 2);
        Set<Object> keySet = jsonObject.keySet();
        assertEquals(Set.of("k1", "k2"), keySet, "When keys array is set, jsonStore entries must be ignored");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Modifying set returned when keys == null does not affect JsonObject (unsupported ops)")
    void keySetReturnedSetImmutableWhenKeysNull() {
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        Set<Object> returned = jsonObject.keySet();
        // Attempt modifications (should throw)
        assertAll(() -> assertThrows(UnsupportedOperationException.class, () -> returned.add("c")), () -> assertThrows(UnsupportedOperationException.class, () -> returned.remove("a")));
        // Verify internal state unchanged
        Set<Object> after = jsonObject.keySet();
        assertEquals(Set.of("a", "b"), after, "Internal jsonStore must remain unchanged");
    }

    @Test
    @DisplayName("Modifying set returned when keys != null does not affect internal keys array")
    void keySetReturnedSetDefensiveCopyWhenKeysArray() {
        jsonObject.setKeys(new Object[] { "x", "y" });
        Set<Object> returned = jsonObject.keySet();
        // The returned set is a new LinkedHashSet, so we can modify it freely
        returned.clear();
        returned.add("z");
        // Internal keys array must stay the same
        Set<Object> after = jsonObject.keySet();
        assertEquals(Set.of("x", "y"), after, "Internal keys array must be unchanged after external set mutation");
    }

    @ParameterizedTest(name = "keys={0} => expected={1}")
    @MethodSource("duplicateAndNullProvider")
    @DisplayName("Parameterized duplicate/null handling in keys array")
    void keySetParameterizedDuplicateAndNull(Object[] keysArray, List<Object> expected) {
        jsonObject.setKeys(keysArray);
        Set<Object> result = jsonObject.keySet();
        assertEquals(expected, new ArrayList<>(result), "Resulting set should match expected after duplicate removal");
    }

    /**
     * Helper that uses reflection to obtain the underlying jsonStore.keySet()
     */
    @SuppressWarnings("unchecked")
    private Set<Object> getJsonStoreKeySet(JsonObject obj) {
        try {
            Field f = JsonObject.class.getDeclaredField("jsonStore");
            f.setAccessible(true);
            Map<Object, Object> map = (Map<Object, Object>) f.get(obj);
            return map.keySet();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Equality based on underlying map – not required for the current tests but useful.
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof JsonObject))
//             return false;
//         JsonObject that = (JsonObject) o;
//         return Objects.equals(jsonStore, that.jsonStore);
//     }

    @Override
    public int hashCode() {
        return Objects.hash(jsonStore);
    }
}