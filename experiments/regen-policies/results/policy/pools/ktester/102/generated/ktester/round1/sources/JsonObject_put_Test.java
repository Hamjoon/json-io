package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonObject_put_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    private static Stream<Arguments> nonStringKeyProvider() {
        return Stream.of(// Integer key
        Arguments.of(123, "intKey"), // Generic Object key
        Arguments.of(new Object(), "objectKey"), // List key
        Arguments.of(Arrays.asList(1, 2, 3), "listKey"));
    }

    @Test
    void putAddsEntryAndReturnsNullWhenKeyAbsent() {
        // GIVEN
        Object key = "firstKey";
        Object value = "firstValue";
        // WHEN
        Object returned = jsonObject.put(key, value);
        // THEN
        assertNull(returned, "put should return null when the key is new");
        assertEquals(value, jsonObject.get(key), "Stored value should be retrievable via get()");
        assertTrue(jsonObject.containsKey(key), "containsKey should be true for the inserted key");
        assertEquals(1, jsonObject.size(), "Size should be 1 after a single insertion");
    }

    @Test
    void putReplacesExistingValueAndReturnsOldValue() {
        // GIVEN
        String key = "sharedKey";
        String first = "first";
        String second = "second";
        // initial insertion
        jsonObject.put(key, first);
        // WHEN
        Object returned = jsonObject.put(key, second);
        // THEN
        assertEquals(first, returned, "put should return the previous value associated with the key");
        assertEquals(second, jsonObject.get(key), "The new value should replace the old one");
        assertEquals(1, jsonObject.size(), "Size should remain unchanged when replacing a value");
    }

    @Test
    void putClearsCachedHashCodeSoHashCodeChanges() {
        // GIVEN
        // hash is computed on empty map
        int hashBefore = jsonObject.hashCode();
        // WHEN
        jsonObject.put("a", 1);
        // THEN
        int hashAfter = jsonObject.hashCode();
        assertNotEquals(hashBefore, hashAfter, "hashCode should change after a modification because the cached hash is cleared");
    }

    @Test
    void putAllowsNullKeyAndNullValue() {
        // GIVEN
        Object nullKey = null;
        Object nullValue = null;
        // WHEN
        Object returned = jsonObject.put(nullKey, nullValue);
        // THEN
        assertNull(returned, "Returning null is expected when the map had no previous mapping for null key");
        assertTrue(jsonObject.containsKey(nullKey), "Map should contain the null key after insertion");
        assertNull(jsonObject.get(nullKey), "Value associated with null key should be null");
        assertEquals(1, jsonObject.size(), "Size should be 1 after inserting a null key/value pair");
    }

    @Test
    void putMultipleEntriesMaintainsInsertionOrder() {
        // GIVEN
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);
        jsonObject.put("third", 3);
        // WHEN
        // getKeys returns keys in insertion order
        Object[] keys = jsonObject.getKeys();
        // THEN
        assertArrayEquals(new Object[] { "first", "second", "third" }, keys, "Insertion order must be preserved in the underlying LinkedHashMap");
    }

    @Test
    void putWithNullKeyAndNonNullValue() {
        // GIVEN
        Object nullKey = null;
        String value = "nullKeyValue";
        // WHEN
        Object returned = jsonObject.put(nullKey, value);
        // THEN
        assertNull(returned, "Expected null because the null key was not previously present");
        assertTrue(jsonObject.containsKey(nullKey), "Map should contain the null key");
        assertEquals(value, jsonObject.get(nullKey), "Value for null key should be stored correctly");
    }

    @Test
    void putWithNonNullKeyAndNullValue() {
        // GIVEN
        String key = "nullValueKey";
        Object nullValue = null;
        // WHEN
        Object returned = jsonObject.put(key, nullValue);
        // THEN
        assertNull(returned, "Expected null because the key was not previously present");
        assertTrue(jsonObject.containsKey(key), "Key should be present after insertion");
        assertNull(jsonObject.get(key), "Stored value should be null");
    }

    @Test
    void putWithBothNullKeyAndNullValue() {
        // GIVEN
        Object nullKey = null;
        Object nullValue = null;
        // WHEN
        Object returned = jsonObject.put(nullKey, nullValue);
        // THEN
        assertNull(returned, "Expected null for first insertion of null key");
        assertTrue(jsonObject.containsKey(nullKey), "Map should contain the null key");
        assertNull(jsonObject.get(nullKey), "Value for null key should be null");
        assertEquals(1, jsonObject.size(), "Size should be 1 after inserting null key/value");
    }

    @ParameterizedTest(name = "put with key type {0}")
    @MethodSource("nonStringKeyProvider")
    void putWithVariousNonStringKeys(Object key, String expectedValue) {
        // WHEN
        Object returned = jsonObject.put(key, expectedValue);
        // THEN
        assertNull(returned, "First insertion should return null");
        assertTrue(jsonObject.containsKey(key), "Map should contain the provided key");
        assertEquals(expectedValue, jsonObject.get(key), "Stored value should match the expected value");
    }

    @Test
    void putWithArrayKey() {
        // GIVEN
        int[] arrayKey = new int[] { 1, 2, 3 };
        String value = "arrayKey";
        // WHEN
        Object returned = jsonObject.put(arrayKey, value);
        // THEN
        assertNull(returned, "First insertion of array key should return null");
        assertTrue(jsonObject.containsKey(arrayKey), "Map should contain the exact array instance as key");
        assertEquals(value, jsonObject.get(arrayKey), "Value should be retrievable with the same array instance");
    }

    @Test
    void replaceExistingKeyReturningPreviousNonNullValue() {
        // GIVEN
        String key = "replaceKey";
        String oldValue = "oldValue";
        // first insertion
        assertNull(jsonObject.put(key, oldValue), "Initial put should return null");
        // WHEN: replace with null value
        Object returned = jsonObject.put(key, null);
        // THEN
        assertEquals(oldValue, returned, "put should return the previous non‑null value");
        assertNull(jsonObject.get(key), "New value should be null after replacement");
    }

    @Test
    void duplicateKeyWithSameValueReturnsPreviousValue() {
        // GIVEN
        String key = "dupKey";
        String value = "sameValue";
        // first insertion
        assertNull(jsonObject.put(key, value), "First insertion returns null");
        // WHEN: insert same key/value again
        Object returned = jsonObject.put(key, value);
        // THEN
        assertEquals(value, returned, "put should return the previous value even if it is identical");
        assertEquals(1, jsonObject.size(), "Size should remain 1 after duplicate insertion");
    }

    @Test
    void hashCacheInvalidationVerification() {
        // GIVEN: empty JsonObject
        int hashBefore = jsonObject.hashCode();
        // WHEN: modify the map
        jsonObject.put("a", "b");
        // THEN: hash must have changed
        int hashAfter = jsonObject.hashCode();
        assertNotEquals(hashBefore, hashAfter, "hashCode should be recomputed after a put operation, confirming cache invalidation");
    }
}
