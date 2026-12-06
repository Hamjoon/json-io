package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonWriter_ensureJsonPrimitiveKeys_Test {

    @Test
    void ensureJsonPrimitiveKeys_AllStringKeys_ReturnsTrue() {
        // GIVEN
        Map<Object, Object> map = new HashMap<>();
        map.put("first", 1);
        map.put("second", "value");
        map.put("third", new Object());
        // WHEN
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        // THEN
        assertTrue(result, "Method should return true when all keys are strings");
    }

    @Test
    void ensureJsonPrimitiveKeys_NonStringKey_ReturnsFalse() {
        // GIVEN
        Map<Object, Object> map = new HashMap<>();
        map.put("validKey", 1);
        // Integer key – not a String
        map.put(42, "invalidKey");
        // WHEN
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        // THEN
        assertFalse(result, "Method should return false when any key is not a String");
    }

    @Test
    void ensureJsonPrimitiveKeys_EmptyMap_ReturnsTrue() {
        // GIVEN
        Map<Object, Object> emptyMap = new HashMap<>();
        // WHEN
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(emptyMap);
        // THEN
        assertTrue(result, "Method should return true for an empty map");
    }

    @Test
    void ensureJsonPrimitiveKeys_NullMap_ThrowsNullPointerException() {
        // GIVEN
        Map<Object, Object> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> JsonWriter.ensureJsonPrimitiveKeys(nullMap), "Passing null should result in NullPointerException");
    }

    /**
     * Test group: testEnsureJsonPrimitiveKeys_AllStringKeys
     * <p>All keys are strings – the method must return {@code true}.</p>
     */
    @Test
    void testEnsureJsonPrimitiveKeys_AllStringKeys() {
        // GIVEN: a map whose keys are all String instances
        Map<Object, Object> map = new HashMap<>();
        map.put("first", 1);
        map.put("second", "value");
        map.put("third", new Object());
        // WHEN
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        // THEN
        assertTrue(result, "Method should return true when all keys are strings");
    }

    /**
     * Test group: testEnsureJsonPrimitiveKeys_NonStringKey
     * <p>At least one key is not a String (Integer in this case) – the method must return {@code false}.</p>
     */
    @Test
    void testEnsureJsonPrimitiveKeys_NonStringKey() {
        // GIVEN: a map containing a non‑String key
        Map<Object, Object> map = new HashMap<>();
        map.put("validKey", 1);
        // Integer key – not a String
        map.put(42, "invalidKey");
        // WHEN
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        // THEN
        assertFalse(result, "Method should return false when any key is not a String");
    }

    /**
     * Test group: testEnsureJsonPrimitiveKeys_NullKey
     * <p>A map containing a {@code null} key – {@code instanceof String} evaluates to {@code false},
     * so the method must return {@code false}.</p>
     */
    @Test
    void testEnsureJsonPrimitiveKeys_NullKey() {
        // GIVEN: a map with a null key and a normal String key
        Map<Object, Object> map = new HashMap<>();
        // null key
        map.put(null, "valueForNullKey");
        // value can be null – it does not affect the check
        map.put("normalKey", null);
        // WHEN
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        // THEN
        assertFalse(result, "Method should return false when a null key is present");
    }

    /**
     * Test group: testEnsureJsonPrimitiveKeys_EmptyMap
     * <p>An empty map has no non‑String keys, therefore the method must return {@code true}.</p>
     */
    @Test
    void testEnsureJsonPrimitiveKeys_EmptyMap() {
        // GIVEN
        Map<Object, Object> emptyMap = new HashMap<>();
        // WHEN
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(emptyMap);
        // THEN
        assertTrue(result, "Method should return true for an empty map");
    }

    /**
     * Test group: testEnsureJsonPrimitiveKeys_NullMap_Exception
     * <p>Passing {@code null} as the map argument is not supported and should throw a
     * {@link NullPointerException}.</p>
     */
    @Test
    void testEnsureJsonPrimitiveKeys_NullMap_Exception() {
        // GIVEN
        Map<Object, Object> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> JsonWriter.ensureJsonPrimitiveKeys(nullMap), "Passing null should result in NullPointerException");
    }
}
