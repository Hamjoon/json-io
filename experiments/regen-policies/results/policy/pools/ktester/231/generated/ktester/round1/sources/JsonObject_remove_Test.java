package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class JsonObject_remove_Test {

    private JsonObject jsonObject;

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
        // No per‑test cleanup needed.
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

    @Test
    void removeExistingKey_returnsValueAndUpdatesMap() {
        // Arrange
        String key = "hero";
        String value = "Batman";
        jsonObject.put(key, value);
        // forces cache population
        int hashBefore = jsonObject.hashCode();
        // Act
        Object removed = jsonObject.remove(key);
        // Assert
        assertEquals(value, removed, "remove should return the associated value");
        assertFalse(jsonObject.containsKey(key), "key should no longer be present");
        assertEquals(0, jsonObject.size(), "map should be empty after removal");
        // hashCode must be recomputed because the internal cache was cleared
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode should change after the map content changes");
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesMapIntact() {
        // Arrange
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        // cache populated
        int hashBefore = jsonObject.hashCode();
        // Act
        Object removed = jsonObject.remove("nonexistent");
        // Assert
        assertNull(removed, "remove should return null for a missing key");
        assertEquals(2, jsonObject.size(), "size should remain unchanged");
        assertTrue(jsonObject.containsKey("a"));
        assertTrue(jsonObject.containsKey("b"));
        // hash cache cleared and recomputed; value stays the same because content unchanged
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged when map content does not change");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeNullKey_behavesLikeStandardMap() {
        // Arrange
        jsonObject.put(null, "nullValue");
        jsonObject.put("x", 42);
        assertTrue(jsonObject.containsKey(null), "null key should be present before removal");
        int hashBefore = jsonObject.hashCode();
        // Act
        Object removed = jsonObject.remove(null);
        // Assert
        assertEquals("nullValue", removed, "remove should return the value associated with null key");
        assertFalse(jsonObject.containsKey(null), "null key should be absent after removal");
        assertTrue(jsonObject.containsKey("x"), "other entries must remain untouched");
        assertEquals(1, jsonObject.size(), "size should reflect the remaining entry");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode should change after mutation");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeMultipleTimes_idempotentBehaviour() {
        // Arrange
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        // First removal
        Object first = jsonObject.remove("k1");
        assertEquals("v1", first);
        assertFalse(jsonObject.containsKey("k1"));
        // Second removal of the same key (now absent)
        Object second = jsonObject.remove("k1");
        assertNull(second, "subsequent remove on absent key should return null");
        assertEquals(1, jsonObject.size(), "size should reflect only the remaining entry");
    }

    @Test
    void removeAfterPutAll_preservesCorrectState() {
        // Arrange
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        jsonObject.putAll(source);
        int hashBefore = jsonObject.hashCode();
        // Act
        Object removed = jsonObject.remove("two");
        // Assert
        assertEquals(2, removed);
        assertFalse(jsonObject.containsKey("two"));
        assertEquals(2, jsonObject.size());
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode should be recomputed after mutation");
    }

    @Test
    void removeFromEmptyObject_returnsNullAndKeepsEmpty() {
        // Arrange
        // should be 0 and cache set
        int hashBefore = jsonObject.hashCode();
        // Act
        Object removed = jsonObject.remove("any");
        // Assert
        assertNull(removed, "remove on empty object should return null");
        assertEquals(0, jsonObject.size(), "size must stay zero");
        // hash cache cleared, recomputed hash should still be zero
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should remain zero after no‑op removal");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeKeyWithNullValue_returnsNullAndRemovesEntry() {
        // Arrange
        jsonObject.put("nullVal", null);
        jsonObject.put("other", "value");
        int hashBefore = jsonObject.hashCode();
        // Act
        Object removed = jsonObject.remove("nullVal");
        // Assert
        assertNull(removed, "remove should return null when the stored value is null");
        assertFalse(jsonObject.containsKey("nullVal"));
        assertTrue(jsonObject.containsKey("other"));
        assertEquals(1, jsonObject.size(), "size should be decremented");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode should change after entry removal");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void hashCacheInvalidatedAfterRemoval_verifiedByReflection() {
        // Arrange
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        // populate cache
        jsonObject.hashCode();
        assertNotNull(getHashCache(jsonObject), "hash cache should be populated before removal");
        // Act
        jsonObject.remove("a");
        // Assert
        assertNull(getHashCache(jsonObject), "hash cache must be cleared after removal");
    }

    @Test
    void removeMultipleKeysSequentially_updatesStateAndCacheEachTime() {
        // Arrange
        jsonObject.put("first", "1st");
        jsonObject.put("second", "2nd");
        jsonObject.put("third", "3rd");
        int hashBeforeFirst = jsonObject.hashCode();
        // Act & Assert first removal
        Object firstRemoved = jsonObject.remove("first");
        assertEquals("1st", firstRemoved);
        assertFalse(jsonObject.containsKey("first"));
        assertEquals(2, jsonObject.size());
        assertNotEquals(hashBeforeFirst, jsonObject.hashCode(), "hashCode should change after first removal");
        assertNull(getHashCache(jsonObject), "hash cache cleared after first removal");
        // Capture hash after first removal for second comparison
        int hashAfterFirst = jsonObject.hashCode();
        // Act & Assert second removal
        Object secondRemoved = jsonObject.remove("second");
        assertEquals("2nd", secondRemoved);
        assertFalse(jsonObject.containsKey("second"));
        assertEquals(1, jsonObject.size());
        assertNotEquals(hashAfterFirst, jsonObject.hashCode(), "hashCode should change after second removal");
        assertNull(getHashCache(jsonObject), "hash cache cleared after second removal");
    }

    @Test
    void removeKeyEqualsThrowsRuntimeException_propagatesExceptionAndLeavesStateUnchanged() {
        // Arrange
        jsonObject.put("normalKey", "value");
        int sizeBefore = jsonObject.size();
        int hashBefore = jsonObject.hashCode();
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> jsonObject.remove(new EqualsThrowingObject()), "equals exception should propagate");
        assertEquals("equals exception", ex.getMessage());
        // Verify state unchanged
        assertEquals(sizeBefore, jsonObject.size(), "size must remain unchanged after exception");
        assertTrue(jsonObject.containsKey("normalKey"));
        // hash cache cleared then recomputed; should equal previous hash because content unchanged
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged after exception");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeKeyHashCodeThrowsRuntimeException_propagatesExceptionAndLeavesStateUnchanged() {
        // Arrange
        jsonObject.put("k", "v");
        int sizeBefore = jsonObject.size();
        int hashBefore = jsonObject.hashCode();
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> jsonObject.remove(new HashCodeThrowingObject()), "hashCode exception should propagate");
        assertEquals("hashCode exception", ex.getMessage());
        // Verify state unchanged
        assertEquals(sizeBefore, jsonObject.size(), "size must remain unchanged after exception");
        assertTrue(jsonObject.containsKey("k"));
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged after exception");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeKeyEqualsThrowsNullPointerException_propagatesExceptionAndLeavesStateUnchanged() {
        // Arrange
        jsonObject.put("normal", "val");
        int sizeBefore = jsonObject.size();
        int hashBefore = jsonObject.hashCode();
        // Act & Assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> jsonObject.remove(new EqualsNullPointerObject()), "NullPointerException from equals should propagate");
        // Verify state unchanged
        assertEquals(sizeBefore, jsonObject.size(), "size must remain unchanged after NPE");
        assertTrue(jsonObject.containsKey("normal"));
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged after NPE");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }

    @Test
    void removeKeyHashCodeThrowsClassCastException_propagatesExceptionAndLeavesStateUnchanged() {
        // Arrange
        jsonObject.put("dummy", "d");
        int sizeBefore = jsonObject.size();
        int hashBefore = jsonObject.hashCode();
        // Act & Assert
        ClassCastException cce = assertThrows(ClassCastException.class, () -> jsonObject.remove(new HashCodeClassCastObject()), "ClassCastException from hashCode should propagate");
        // Verify state unchanged
        assertEquals(sizeBefore, jsonObject.size(), "size must remain unchanged after ClassCastException");
        assertTrue(jsonObject.containsKey("dummy"));
        assertEquals(hashBefore, jsonObject.hashCode(), "hashCode should be unchanged after ClassCastException");
        assertNull(getHashCache(jsonObject), "hash cache must be cleared (null)");
    }
}
