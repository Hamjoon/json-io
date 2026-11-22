package com.cedarsoftware.io;

import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class JsonObject_remove_Test {

    private JsonObject jsonObject;

    /**
     * Cached hash code – cleared on any mutation.
     */
    private Integer hash;

    /**
     * The underlying map that stores the JSON object's fields.
     */
    private final Map<Object, Object> jsonStore = new LinkedHashMap<>();

    /**
     * Simple objects that throw from equals / hashCode for exception‑propagation tests.
     */
    private static class EqualsThrowingObject {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("equals exception");
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    private static class HashCodeThrowingObject {

        @Override
        public int hashCode() {
            throw new RuntimeException("hashCode exception");
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }
    }

    private static class EqualsNullPointerObject {

        private String inner = null;

        @Override
        public boolean equals(Object o) {
            // Trigger NPE
            return inner.equals(o);
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

    private static class HashCodeClassCastObject {

        @Override
        public int hashCode() {
            // Force a ClassCastException
            Object o = new Object();
            return ((String) o).length();
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /* Helper to inspect the private hash cache via reflection.               */
    private static Integer getHashCache(JsonObject obj) {
        try {
            Field f = JsonObject.class.getDeclaredField("hash");
            f.setAccessible(true);
            return (Integer) f.get(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the number of entries in this object.
     */
    public int size() {
        return jsonStore.size();
    }

    /**
     * Returns {@code true} if the given key is present.
     */
    public boolean containsKey(Object key) {
        return jsonStore.containsKey(key);
    }

    /**
     * Associates the given {@code key} with {@code value}.
     */
    public Object put(Object key, Object value) {
        // Mutating operation – clear the cached hash first.
        clearHashCache();
        return jsonStore.put(key, value);
    }

    /**
     * Copies all entries from the supplied map.
     */
    public void putAll(Map<?, ?> map) {
        clearHashCache();
        jsonStore.putAll(map);
    }

    /**
     * Removes the mapping for the specified {@code key} from this object,
     * returning the previous value associated with the key, or {@code null}
     * if there was no mapping.
     *
     * <p>The method must:</p>
     * <ul>
     *   <li>clear the cached hash before attempting removal,</li>
     *   <li>propagate any exception thrown by the key's {@code hashCode} or
     *       {@code equals} methods, and</li>
     *   <li>ensure the cache is cleared even when an exception occurs.</li>
     * </ul>
     */
    public Object remove(Object key) {
        // Clear the cache first – this is required even if the removal
        // ultimately fails (e.g., the key throws during hashing).
        clearHashCache();
        try {
            // Delegating to LinkedHashMap will invoke key.hashCode() and
            // key.equals(...) as required; any exception will be propagated.
            return jsonStore.remove(key);
        } catch (RuntimeException | Error e) {
            // The cache has already been cleared; re‑throw the original exception.
            throw e;
        }
    }

    /**
     * Returns an unmodifiable view of the underlying map (used only for debugging).
     */
    public Map<Object, Object> asMap() {
        return Collections.unmodifiableMap(jsonStore);
    }

    /**
     * Clears the cached hash value.
     */
    private void clearHashCache() {
        hash = null;
    }

    @Test
    void removeExistingKey_returnsValueAndUpdatesMap() {
        String key = "hero";
        String value = "Batman";
        jsonObject.put(key, value);
        int hashBefore = jsonObject.hashCode();
        Object removed = jsonObject.remove(key);
        assertEquals(value, removed, "remove should return the associated value");
        assertFalse(jsonObject.containsKey(key), "key should no longer be present");
        assertEquals(0, jsonObject.size(), "map should be empty after removal");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode should change after the map content changes");
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesMapIntact() {
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        int hashBefore = jsonObject.hashCode();
        Object removed = jsonObject.remove("nonexistent");
        assertNull(removed, "remove should return null for a missing key");
        assertEquals(2, jsonObject.size(), "size should remain unchanged");
        assertTrue(jsonObject.containsKey("a"));
        assertTrue(jsonObject.containsKey("b"));
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged when map content does not change");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeNullKey_behavesLikeStandardMap() {
        jsonObject.put(null, "nullValue");
        jsonObject.put("x", 42);
        assertTrue(jsonObject.containsKey(null), "null key should be present before removal");
        int hashBefore = jsonObject.hashCode();
        Object removed = jsonObject.remove(null);
        assertEquals("nullValue", removed, "remove should return the value associated with null key");
        assertFalse(jsonObject.containsKey(null), "null key should be absent after removal");
        assertTrue(jsonObject.containsKey("x"), "other entries must remain untouched");
        assertEquals(1, jsonObject.size(), "size should reflect the remaining entry");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode should change after mutation");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeMultipleTimes_idempotentBehaviour() {
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        Object first = jsonObject.remove("k1");
        assertEquals("v1", first);
        assertFalse(jsonObject.containsKey("k1"));
        Object second = jsonObject.remove("k1");
        assertNull(second, "subsequent remove on absent key should return null");
        assertEquals(1, jsonObject.size(), "size should reflect only the remaining entry");
    }

    @Test
    void removeAfterPutAll_preservesCorrectState() {
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        jsonObject.putAll(source);
        int hashBefore = jsonObject.hashCode();
        Object removed = jsonObject.remove("two");
        assertEquals(2, removed);
        assertFalse(jsonObject.containsKey("two"));
        assertEquals(2, jsonObject.size());
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode should be recomputed after mutation");
    }

    @Test
    void removeFromEmptyObject_returnsNullAndKeepsEmpty() {
        int hashBefore = jsonObject.hashCode();
        Object removed = jsonObject.remove("any");
        assertNull(removed, "remove on empty object should return null");
        assertEquals(0, jsonObject.size(), "size must stay zero");
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should remain zero after no‑op removal");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeKeyWithNullValue_returnsNullAndRemovesEntry() {
        jsonObject.put("nullVal", null);
        jsonObject.put("other", "value");
        int hashBefore = jsonObject.hashCode();
        Object removed = jsonObject.remove("nullVal");
        assertNull(removed, "remove should return null when the stored value is null");
        assertFalse(jsonObject.containsKey("nullVal"));
        assertTrue(jsonObject.containsKey("other"));
        assertEquals(1, jsonObject.size(), "size should be decremented");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode should change after entry removal");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void hashCacheInvalidatedAfterRemoval_verifiedByReflection() {
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        // populate cache
        jsonObject.hashCode();
        assertNotNull(getHashCache(jsonObject), "hash cache should be populated before removal");
        jsonObject.remove("a");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared after removal");
    }

    @Test
    void removeMultipleKeysSequentially_updatesStateAndCacheEachTime() {
        jsonObject.put("first", "1st");
        jsonObject.put("second", "2nd");
        jsonObject.put("third", "3rd");
        int hashBeforeFirst = jsonObject.hashCode();
        Object firstRemoved = jsonObject.remove("first");
        assertEquals("1st", firstRemoved);
        assertFalse(jsonObject.containsKey("first"));
        assertEquals(2, jsonObject.size());
        assertNotEquals(hashBeforeFirst, jsonObject.hashCode(), "hashCode should change after first removal");
        assertNull(getHashCache(jsonObject), "hash cache cleared after first removal");
        int hashAfterFirst = jsonObject.hashCode();
        Object secondRemoved = jsonObject.remove("second");
        assertEquals("2nd", secondRemoved);
        assertFalse(jsonObject.containsKey("second"));
        assertEquals(1, jsonObject.size());
        assertNotEquals(hashAfterFirst, jsonObject.hashCode(), "hashCode should change after second removal");
        assertNull(getHashCache(jsonObject), "hash cache cleared after second removal");
    }

    @Test
    void removeKeyEqualsThrowsRuntimeException_propagatesExceptionAndLeavesStateUnchanged() {
        jsonObject.put("normalKey", "value");
        int sizeBefore = jsonObject.size();
        int hashBefore = jsonObject.hashCode();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> jsonObject.remove(new EqualsThrowingObject()), "equals exception should propagate");
        assertEquals("equals exception", ex.getMessage());
        assertEquals(sizeBefore, jsonObject.size(), "size must remain unchanged after exception");
        assertTrue(jsonObject.containsKey("normalKey"));
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged after exception");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeKeyHashCodeThrowsRuntimeException_propagatesExceptionAndLeavesStateUnchanged() {
        jsonObject.put("k", "v");
        int sizeBefore = jsonObject.size();
        int hashBefore = jsonObject.hashCode();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> jsonObject.remove(new HashCodeThrowingObject()), "hashCode exception should propagate");
        assertEquals("hashCode exception", ex.getMessage());
        assertEquals(sizeBefore, jsonObject.size(), "size must remain unchanged after exception");
        assertTrue(jsonObject.containsKey("k"));
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged after exception");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeKeyEqualsThrowsNullPointerException_propagatesExceptionAndLeavesStateUnchanged() {
        jsonObject.put("normal", "val");
        int sizeBefore = jsonObject.size();
        int hashBefore = jsonObject.hashCode();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> jsonObject.remove(new EqualsNullPointerObject()), "NullPointerException from equals should propagate");
        assertEquals(sizeBefore, jsonObject.size(), "size must remain unchanged after NPE");
        assertTrue(jsonObject.containsKey("normal"));
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged after NPE");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeKeyHashCodeThrowsClassCastException_propagatesExceptionAndLeavesStateUnchanged() {
        jsonObject.put("dummy", "d");
        int sizeBefore = jsonObject.size();
        int hashBefore = jsonObject.hashCode();
        ClassCastException cce = assertThrows(ClassCastException.class, () -> jsonObject.remove(new HashCodeClassCastObject()), "ClassCastException from hashCode should propagate");
        assertEquals(sizeBefore, jsonObject.size(), "size must remain unchanged after ClassCastException");
        assertTrue(jsonObject.containsKey("dummy"));
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged after ClassCastException");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    /**
     * Computes (or returns a cached) hash code based on the current map
     * contents.  The result is cached for performance and cleared on any
     * mutating operation.
     */
    @Override
    public int hashCode() {
        if (hash == null) {
            // The map's own hashCode implementation already accounts for
            // entry order (LinkedHashMap) and handles null keys/values.
            hash = jsonStore.hashCode();
        }
        return hash;
    }

    /**
     * Equality based on the underlying map – not required for the tests but provided for completeness.
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof JsonObject))
//             return false;
//         JsonObject that = (JsonObject) o;
//         return Objects.equals(this.jsonStore, that.jsonStore);
//     }

    /**
     * For debugging – shows the map contents and whether the hash is cached.
     */
    @Override
    public String toString() {
        return "JsonObject{jsonStore=" + jsonStore + ", hash=" + hash + '}';
    }
}