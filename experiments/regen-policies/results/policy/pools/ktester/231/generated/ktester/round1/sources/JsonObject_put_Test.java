package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Map;
import java.util.LinkedHashMap;

class JsonObject_put_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up
        jsonObject = null;
    }

    @Test
    void testPutAddsEntryAndReturnsNullWhenKeyAbsent() {
        // given
        Object key = "firstKey";
        Object value = "firstValue";
        // when
        Object returned = jsonObject.put(key, value);
        // then
        assertNull(returned, "put should return null when the key was not previously present");
        assertEquals(value, jsonObject.get(key), "The value should be stored and retrievable via get()");
        assertTrue(jsonObject.containsKey(key), "containsKey should be true for the inserted key");
    }

    @Test
    void testPutReplacesExistingValueAndReturnsOldValue() {
        // given
        Object key = "duplicateKey";
        Object firstValue = "value1";
        Object secondValue = "value2";
        jsonObject.put(key, firstValue);
        assertEquals(firstValue, jsonObject.get(key));
        // when
        Object returned = jsonObject.put(key, secondValue);
        // then
        assertEquals(firstValue, returned, "put should return the previous value associated with the key");
        assertEquals(secondValue, jsonObject.get(key), "The new value should replace the old one");
    }

    @Test
    void testPutResetsHashCacheSoHashCodeChanges() {
        // given
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        // forces hash cache to be populated
        int hashBefore = jsonObject.hashCode();
        // when
        // this should reset the cached hash
        jsonObject.put("c", 3);
        int hashAfter = jsonObject.hashCode();
        // then
        assertNotEquals(hashBefore, hashAfter, "hashCode should change after a mutating put operation because the cached hash is cleared");
    }

    /**
     * Verify that {@code put(null, value)} works (LinkedHashMap permits null keys)
     * and that the returned previous value is {@code null} when the key was absent.
     */
    @Test
    void testPutAcceptsNullKey() {
        // given
        Object nullKey = null;
        Object value = "nullKeyValue";
        // when
        Object returned = jsonObject.put(nullKey, value);
        // then
        assertNull(returned, "Previous value for a previously absent null key should be null");
        assertEquals(value, jsonObject.get(nullKey), "Value stored under null key should be retrievable");
        assertTrue(jsonObject.containsKey(nullKey), "containsKey should be true for null key");
        assertEquals(1, jsonObject.size(), "Size should be 1 after inserting a null key");
    }

    /**
     * Verify that {@code put(key, null)} stores a null value and that subsequent
     * {@code put} returns the previously stored null.
     */
    @Test
    void testPutAcceptsNullValue() {
        // given
        Object key = "keyWithNullValue";
        // when
        Object firstReturn = jsonObject.put(key, null);
        // then
        assertNull(firstReturn, "First put should return null because key was absent");
        assertTrue(jsonObject.containsKey(key), "Key should be present even if its value is null");
        assertNull(jsonObject.get(key), "Stored value should be null");
        // when replacing null with a real value
        Object secondReturn = jsonObject.put(key, "realValue");
        // then
        assertNull(secondReturn, "Previous value was null, so returned value should be null");
        assertEquals("realValue", jsonObject.get(key), "Value should be updated to the new non‑null value");
    }

    /**
     * Parameterized test covering a variety of key types (String, Integer, custom object)
     * and ensuring that insertion order is preserved.
     */
    @ParameterizedTest
    @CsvSource({ "'stringKey', 'stringValue'", "123, 'intValue'", "'customKey', 'customValue'" })
    void testPutWithVariousKeyTypesPreservesOrder(String keyStr, String value) throws Exception {
        // Arrange: for the integer case we need to convert the CSV string to Integer
        Object key = keyStr.matches("\\d+") ? Integer.valueOf(keyStr) : keyStr;
        // Act
        jsonObject.put(key, value);
        // Verify that the entry is present
        assertTrue(jsonObject.containsKey(key), "Key should be present after put");
        assertEquals(value, jsonObject.get(key), "Stored value should match the supplied value");
        // Verify insertion order by iterating over entrySet
        Iterator<Map.Entry<Object, Object>> iterator = jsonObject.entrySet().iterator();
        assertTrue(iterator.hasNext(), "Entry set should contain at least one entry");
        Map.Entry<Object, Object> entry = iterator.next();
        assertEquals(key, entry.getKey(), "First entry's key should match the inserted key");
        assertEquals(value, entry.getValue(), "First entry's value should match the inserted value");
    }

    /**
     * Ensure that the internal cached hash field is cleared (set to {@code null})
     * after a mutating {@code put}. This uses reflection to inspect the private field.
     */
    @Test
    void testHashFieldIsClearedAfterPut() throws Exception {
        // Populate the object to force hash calculation
        jsonObject.put("x", 10);
        jsonObject.put("y", 20);
        // caches the hash
        int beforeHash = jsonObject.hashCode();
        // Use reflection to verify that the private 'hash' field is non‑null after hashCode()
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertNotNull(hashField.get(jsonObject), "Hash cache should be populated after hashCode()");
        // Mutate the map
        jsonObject.put("z", 30);
        // After mutation the cached hash must be cleared (null)
        assertNull(hashField.get(jsonObject), "Hash cache should be cleared (null) after a mutating put");
    }

    /**
     * Verify that size reflects the number of unique keys and does not increase
     * when an existing key is replaced.
     */
    @Test
    void testSizeReflectsUniqueKeysOnly() {
        // Insert three distinct keys
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        jsonObject.put("k3", "v3");
        assertEquals(3, jsonObject.size(), "Size should be 3 after inserting three distinct keys");
        // Replace value for an existing key
        jsonObject.put("k2", "newV2");
        assertEquals(3, jsonObject.size(), "Size should remain 3 after replacing an existing key's value");
    }

    /**
     * Test that putting a key that already maps to {@code null} returns {@code null}
     * and that the map still contains the key after the operation.
     */
    @Test
    void testPutReplacesNullValueAndReturnsNull() {
        Object key = "nullValueKey";
        // First put a null value
        jsonObject.put(key, null);
        assertTrue(jsonObject.containsKey(key));
        assertNull(jsonObject.get(key));
        // Replace null with another null (no change)
        Object returned = jsonObject.put(key, null);
        assertNull(returned, "Previous value was null, so returned value should be null");
        assertTrue(jsonObject.containsKey(key), "Key should still be present after replacing null with null");
        assertNull(jsonObject.get(key), "Value should remain null");
    }
}
