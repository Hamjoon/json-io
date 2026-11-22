package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonObject_isEmpty_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        // start with a clean JsonObject
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC, not strictly required
        jsonObject = null;
    }

    @Test
    void isEmpty_returnsTrue_forNewInstance() {
        // A newly constructed JsonObject has no entries.
        assertTrue(jsonObject.isEmpty(), "A freshly created JsonObject should be reported as empty");
    }

    @Test
    void isEmpty_returnsFalse_whenItemsArrayIsSet() {
        // Populate the JsonObject via the public setItems(...) API.
        jsonObject.setItems(new Object[] { "first", "second" });
        assertFalse(jsonObject.isEmpty(), "JsonObject with a non‑empty items array should not be empty");
    }

    @Test
    void isEmpty_returnsFalse_whenMapEntryIsAdded() {
        // Use the Map interface (JsonObject implements Map) to add an entry.
        jsonObject.put("key", "value");
        assertFalse(jsonObject.isEmpty(), "JsonObject with at least one map entry should not be empty");
    }

    @Test
    void isEmpty_returnsTrue_afterClear() {
        jsonObject.put("k", "v");
        assertFalse(jsonObject.isEmpty(), "Pre‑condition: should be non‑empty after put");
        jsonObject.clear();
        assertTrue(jsonObject.isEmpty(), "JsonObject should be empty after clear()");
    }

    @Test
    void isEmpty_considersSizeMethodImplementation() {
        // Directly verify that isEmpty() delegates to size().
        assertEquals(0, jsonObject.size(), "Size of a brand‑new JsonObject must be 0");
        assertTrue(jsonObject.isEmpty(), "isEmpty() should be true when size() == 0");
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        assertEquals(2, jsonObject.size(), "Size should reflect the number of entries added");
        assertFalse(jsonObject.isEmpty(), "isEmpty() should be false when size() > 0");
    }

    @Test
    void isEmpty_returnsFalse_whenNullKeyInserted() {
        // Inserting a null key with a non‑null value still counts as an entry.
        jsonObject.put(null, "value");
        assertEquals(1, jsonObject.size(), "Size should be 1 after putting null key");
        assertFalse(jsonObject.isEmpty(), "JsonObject with a null key should not be reported as empty");
    }

    @Test
    void isEmpty_returnsFalse_whenNullValueInserted() {
        // Inserting a non‑null key with a null value also creates an entry.
        jsonObject.put("key", null);
        assertEquals(1, jsonObject.size(), "Size should be 1 after putting null value");
        assertFalse(jsonObject.isEmpty(), "JsonObject with a null value should not be reported as empty");
    }

    @Test
    void isEmpty_returnsFalse_whenTwoDistinctEntriesAdded() {
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        assertEquals(2, jsonObject.size(), "Size should be 2 after two distinct puts");
        assertFalse(jsonObject.isEmpty(), "JsonObject with two entries must not be empty");
    }

    @Test
    void isEmpty_stillFalse_whenSameKeyInsertedTwice() {
        jsonObject.put("k", "v1");
        // should replace the previous value, size stays 1
        jsonObject.put("k", "v2");
        assertEquals(1, jsonObject.size(), "Size must remain 1 when the same key is inserted twice");
        assertFalse(jsonObject.isEmpty(), "JsonObject with a single key (even after replacement) must not be empty");
    }

    @Test
    void isEmpty_returnsTrue_afterPutAndRemove() {
        jsonObject.put("k", "v");
        assertFalse(jsonObject.isEmpty(), "Pre‑condition: should be non‑empty after put");
        jsonObject.remove("k");
        assertTrue(jsonObject.isEmpty(), "JsonObject should be empty after removing the only entry");
    }

    @Test
    void isEmpty_staysFalse_whenRemovingNonExistentKey() {
        jsonObject.put("k", "v");
        assertEquals(1, jsonObject.size());
        // no change
        jsonObject.remove("missing");
        assertEquals(1, jsonObject.size(), "Size must stay 1 when trying to remove a key that does not exist");
        assertFalse(jsonObject.isEmpty(), "JsonObject should still be non‑empty after a failed removal");
    }

    @Test
    void isEmpty_true_whenPutAllWithEmptyMap() {
        Map<String, Integer> empty = Collections.emptyMap();
        jsonObject.putAll(empty);
        assertEquals(0, jsonObject.size(), "Putting an empty map must not add any entries");
        assertTrue(jsonObject.isEmpty(), "JsonObject should remain empty after putAll(empty)");
    }

    @Test
    void isEmpty_false_whenPutAllWithMultipleEntries() {
        Map<String, Integer> src = new HashMap<>();
        src.put("x", 1);
        src.put("y", 2);
        jsonObject.putAll(src);
        assertEquals(2, jsonObject.size(), "putAll should add all entries from the source map");
        assertFalse(jsonObject.isEmpty(), "JsonObject with entries added via putAll must not be empty");
    }

    @Test
    void isEmpty_false_whenPutAllWithNullKeyAndValue() {
        Map<Object, Object> map = new HashMap<>();
        map.put(null, null);
        jsonObject.putAll(map);
        assertEquals(1, jsonObject.size(), "Map containing a single null‑key/null‑value entry should increase size to 1");
        assertFalse(jsonObject.isEmpty(), "JsonObject with a null‑key/null‑value entry must not be empty");
    }

    @Test
    void isEmpty_throws_NullPointerException_whenInternalMapIsNull() throws Exception {
        // Locate the first field that is assignable from java.util.Map (the internal storage)
        Field mapField = null;
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull(mapField, "Unable to locate internal Map field – test cannot be performed");
        // Make it accessible and set it to null to simulate corruption
        mapField.setAccessible(true);
        mapField.set(jsonObject, null);
        // Now invoking isEmpty() should propagate a NullPointerException
        assertThrows(NullPointerException.class, () -> jsonObject.isEmpty(), "When the internal map is null, isEmpty() should throw NPE");
    }
}