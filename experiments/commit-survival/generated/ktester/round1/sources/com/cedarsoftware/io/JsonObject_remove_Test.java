package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Stream;

class JsonObject_remove_Test {

    private JsonObject jsonObject;

    /**
     * Simple user‑defined key with proper equals / hashCode.
     */
    static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof CustomKey && Objects.equals(id, ((CustomKey) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

    /**
     * Key whose {@code hashCode()} throws an exception.
     */
    static final class BadHashKey {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Bad hash");
        }

        @Override
        public boolean equals(Object obj) {
            return false;
        }
    }

    /**
     * Key whose {@code equals()} throws an exception.
     */
    static final class BadEqualsKey {

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object obj) {
            throw new IllegalArgumentException("Bad equals");
        }
    }

    /**
     * Simple pair holder used by {@link #mapOf(Object...)}.
     */
    private static class Pair {

        final Object key;

        final Object value;

        Pair(Object k, Object v) {
            this.key = k;
            this.value = v;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        jsonObject = null;
    }

    private static Stream<Arguments> provideBehaviorCases() {
        return Stream.of(// existing key
        Arguments.of(mapOf(entry("existingKey", 1)), "existingKey", 1, // expect hashCode to change
        true, "Removes an existing key"), // missing key
        Arguments.of(mapOf(entry("alpha", "A"), entry("beta", "B")), "missingKey", null, // map unchanged → hash unchanged
        false, "Attempts to remove a non‑existent key"), // null key with stored value
        Arguments.of(mapOf(entry(null, "nullValue")), null, "nullValue", true, "Removes a null key that was previously stored"), // removal from empty object
        Arguments.of(Collections.emptyMap(), "anyKey", null, false, "Removes a key from an empty JsonObject"));
    }

    private static Stream<Arguments> provideAdditionalCases() {
        return Stream.of(// Integer key
        Arguments.of(mapOf(entry(42, "intValue")), 42, "intValue", true, "Removes an Integer key"), // Key with null mapped value
        Arguments.of(mapOf(entry("nullValKey", null)), "nullValKey", null, true, "Removes a key whose mapped value is null"), // Different String instance but equal
        Arguments.of(mapOf(entry("existingKey", 1)), new String("existingKey"), 1, true, "Removes a key using a different String instance that is equal"), // Three‑entry map, remove "b"
        Arguments.of(mapOf(entry("a", "valueA"), entry("b", "valueB"), entry("c", "valueC")), "b", "valueB", true, "Removes key \"b\" from a three‑entry JsonObject"), // Hash cache clear verification
        Arguments.of(mapOf(entry("hashKey", "hashValue")), "hashKey", "hashValue", true, "Computes hashCode before removal, then removes key \"hashKey\""), // Custom user‑defined key
        Arguments.of(mapOf(entry(new CustomKey("custom"), "customValue")), new CustomKey("custom"), "customValue", true, "Removes a key that is an instance of a user‑defined class"));
    }

    /**
     * Helper to create a {@code Map<Object,Object>} from var‑args of {@link Pair}.
     */
    private static Map<Object, Object> mapOf(Pair... entries) {
        Map<Object, Object> map = new LinkedHashMap<>();
        for (Pair p : entries) {
            map.put(p.key, p.value);
        }
        return map;
    }

    /**
     * Shortcut to create a {@link Pair}.
     */
    private static Pair entry(Object key, Object value) {
        return new Pair(key, value);
    }

    @Test
    void removeExistingKey_returnsValueAndUpdatesMap() {
        // Arrange
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);
        int hashBefore = jsonObject.hashCode();
        // Act
        Object removed = jsonObject.remove("first");
        // Assert
        assertEquals(1, removed, "remove should return the value associated with the key");
        assertNull(jsonObject.get("first"), "key should no longer be present after removal");
        assertEquals(1, jsonObject.size(), "size should be decremented");
        // The hash cache is cleared on removal, so a subsequent hashCode call must recompute.
        // The recomputed hash is expected to differ because the underlying map changed.
        int hashAfter = jsonObject.hashCode();
        assertNotEquals(hashBefore, hashAfter, "hashCode should change after removal because the cache is cleared");
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesMapUnchanged() {
        // Arrange
        jsonObject.put("alpha", "A");
        jsonObject.put("beta", "B");
        int hashBefore = jsonObject.hashCode();
        int sizeBefore = jsonObject.size();
        // Act
        // key does not exist
        Object removed = jsonObject.remove("gamma");
        // Assert
        assertNull(removed, "remove should return null when the key is absent");
        assertEquals(sizeBefore, jsonObject.size(), "size must remain unchanged");
        assertEquals("A", jsonObject.get("alpha"));
        assertEquals("B", jsonObject.get("beta"));
        // hash cache is cleared, but the recomputed hash should be equal because the map content is identical.
        int hashAfter = jsonObject.hashCode();
        assertEquals(hashBefore, hashAfter, "hashCode should be equal because the map content did not change");
    }

    @Test
    void removeFromEmptyObject_returnsNull() {
        // Arrange
        assertTrue(jsonObject.isEmpty(), "JsonObject should start empty");
        int hashBefore = jsonObject.hashCode();
        // Act
        Object removed = jsonObject.remove("anyKey");
        // Assert
        assertNull(removed, "remove on an empty JsonObject must return null");
        assertTrue(jsonObject.isEmpty(), "JsonObject must remain empty after removal attempt");
        // hash cache cleared, but hash of an empty map stays the same.
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode of an empty JsonObject should stay constant");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideBehaviorCases")
    void removeBehaviorTests(Map<Object, Object> initial, Object keyToRemove, Object expectedReturned, boolean expectHashChange, String description) {
        // Populate the JsonObject with the supplied initial entries.
        initial.forEach(jsonObject::put);
        int hashBefore = jsonObject.hashCode();
        int sizeBefore = jsonObject.size();
        // Act
        Object removed = jsonObject.remove(keyToRemove);
        // Assert returned value
        assertEquals(expectedReturned, removed, "Returned value must match expectation");
        // Assert map state
        if (expectedReturned != null || initial.containsKey(keyToRemove)) {
            // key should be gone
            assertNull(jsonObject.get(keyToRemove), "Key must be absent after removal");
            assertEquals(sizeBefore - 1, jsonObject.size(), "Size must be decremented when an entry is removed");
        } else {
            // map unchanged
            assertEquals(sizeBefore, jsonObject.size(), "Size must stay unchanged when no entry is removed");
            // also verify all original entries are still present
            initial.forEach((k, v) -> assertEquals(v, jsonObject.get(k), "Existing entry should remain unchanged"));
        }
        // Assert hash cache behaviour
        int hashAfter = jsonObject.hashCode();
        if (expectHashChange) {
            assertNotEquals(hashBefore, hashAfter, "hashCode should change because the underlying map changed");
        } else {
            assertEquals(hashBefore, hashAfter, "hashCode should stay the same because the map content did not change");
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideAdditionalCases")
    void removeAdditionalScenarios(Map<Object, Object> initial, Object keyToRemove, Object expectedReturned, boolean expectHashChange, String description) {
        // Populate JsonObject
        initial.forEach(jsonObject::put);
        int hashBefore = jsonObject.hashCode();
        int sizeBefore = jsonObject.size();
        // Act
        Object removed = jsonObject.remove(keyToRemove);
        // Assertions
        assertEquals(expectedReturned, removed, "Returned value must match the expected one");
        // key must be absent after removal
        assertNull(jsonObject.get(keyToRemove), "Key must no longer be present after removal");
        // size must be decremented by one
        assertEquals(sizeBefore - 1, jsonObject.size(), "Size should decrease by one after successful removal");
        // hash cache behaviour
        int hashAfter = jsonObject.hashCode();
        if (expectHashChange) {
            assertNotEquals(hashBefore, hashAfter, "hashCode should change because the map content changed");
        } else {
            assertEquals(hashBefore, hashAfter, "hashCode should stay the same when map content does not change");
        }
    }

    @Test
    void removeKeyWithBadHash_throwsIllegalStateException() {
        // Arrange: put a dummy entry so the map is non‑empty (not strictly required)
        jsonObject.put("dummy", "value");
        BadHashKey badKey = new BadHashKey();
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> jsonObject.remove(badKey), "remove() should propagate IllegalStateException from key.hashCode()");
        assertEquals("Bad hash", ex.getMessage());
    }

    @Test
    void removeKeyWithBadEquals_throwsIllegalArgumentException() {
        // Arrange
        jsonObject.put("dummy", "value");
        BadEqualsKey badKey = new BadEqualsKey();
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> jsonObject.remove(badKey), "remove() should propagate IllegalArgumentException from key.equals()");
        assertEquals("Bad equals", ex.getMessage());
    }
}
