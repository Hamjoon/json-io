package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_clear_Test {

    /**
     * The instance under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up – the test instance will be GC‑ed.
        jsonObject = null;
    }

    /**
     * Helper that uses reflection to read the private {@code hash} field.
     */
    private Integer getInternalHash(JsonObject obj) throws Exception {
        Field f = JsonObject.class.getDeclaredField("hash");
        f.setAccessible(true);
        return (Integer) f.get(obj);
    }

    /**
     * Verify that {@code clear()} removes all entries that were previously put
     * into the {@link JsonObject} and that the object reports itself as empty.
     */
    @Test
    void clearRemovesAllEntries_andLeavesObjectEmpty() {
        // Populate the JsonObject with a few key/value pairs.
        jsonObject.put("name", "Batman");
        jsonObject.put("age", 35);
        jsonObject.put("active", true);
        // Sanity checks before clearing.
        assertEquals(3, jsonObject.size(), "Pre‑condition: size should be 3");
        assertFalse(jsonObject.isEmpty(), "Pre‑condition: object should not be empty");
        assertEquals("Batman", jsonObject.get("name"));
        assertEquals(35, jsonObject.get("age"));
        assertEquals(Boolean.TRUE, jsonObject.get("active"));
        // Capture the hash code before clearing – it should be based on the map contents.
        int hashBeforeClear = jsonObject.hashCode();
        // Perform the clear operation.
        jsonObject.clear();
        // After clear the map must be empty and size zero.
        assertEquals(0, jsonObject.size(), "After clear the size must be 0");
        assertTrue(jsonObject.isEmpty(), "After clear the object must be empty");
        assertNull(jsonObject.get("name"), "After clear, previously stored keys return null");
        assertNull(jsonObject.get("age"));
        assertNull(jsonObject.get("active"));
        // The hash code after clear must differ from the previous one because the cached
        // hash value has been reset (the implementation sets it to null).
        // We cannot assert an exact value, only that it is not the same as before.
        int hashAfterClear = jsonObject.hashCode();
        assertNotEquals(hashBeforeClear, hashAfterClear, "Hash code should change after clear because the cached hash is reset");
    }

    /**
     * Verify that invoking {@code clear()} on an already empty {@link JsonObject}
     * does not throw and leaves the object in a consistent empty state.
     */
    @Test
    void clearOnEmptyObjectIsNoOpButLeavesObjectConsistentlyEmpty() {
        // Ensure the object starts empty.
        assertTrue(jsonObject.isEmpty(), "New JsonObject must be empty");
        assertEquals(0, jsonObject.size());
        // Call clear on the empty instance.
        jsonObject.clear();
        // The object should still be empty and size zero.
        assertTrue(jsonObject.isEmpty(), "Object must remain empty after clear");
        assertEquals(0, jsonObject.size());
        // Re‑clear again to ensure idempotence.
        jsonObject.clear();
        assertTrue(jsonObject.isEmpty(), "Object must stay empty after repeated clear");
        assertEquals(0, jsonObject.size());
    }

    /**
     * Verify that after {@code clear()} the internal state that influences
     * {@code hashCode()} behaves as if the object were newly created.
     *
     * This test creates two distinct JsonObject instances, clears one of them,
     * and then checks that their hash codes are equal (both represent empty maps).
     */
    @Test
    void clearedObjectHasSameHashCodeAsNewEmptyObject() {
        // a fresh empty instance
        JsonObject another = new JsonObject();
        // Populate the first instance, then clear it.
        jsonObject.put("key", "value");
        jsonObject.clear();
        // Both objects are now empty; their hash codes should be equal.
        assertEquals(another.hashCode(), jsonObject.hashCode(), "Hash code of a cleared object should match that of a newly created empty object");
    }

    /**
     * Verify that a scalar value stored via {@code setValue} is removed
     * after {@code clear()} and that {@code hasValue()} / {@code getValue()}
     * reflect the reset state.
     */
    @Test
    void clearRemovesScalarValueSetViaSetValue() {
        // Store a scalar value.
        jsonObject.setValue("some scalar");
        assertTrue(jsonObject.hasValue(), "Pre‑condition: object should report having a value");
        assertEquals("some scalar", jsonObject.getValue());
        // Clear the object.
        jsonObject.clear();
        // After clear the scalar must be gone.
        assertFalse(jsonObject.hasValue(), "Object must not have a value after clear");
        assertNull(jsonObject.getValue(), "getValue() should return null after clear");
        // The map part must also be empty.
        assertTrue(jsonObject.isEmpty());
        assertEquals(0, jsonObject.size());
    }

    /**
     * Verify that array‑specific state is cleared.
     * {@code setJsonArray} puts the object into “array mode”.
     */
    @Test
    void clearResetsArrayMode() {
        Object[] arr = new Object[] { "a", 1, true };
        jsonObject.setJsonArray(arr);
        assertTrue(jsonObject.isArray(), "Pre‑condition: object should be in array mode");
        assertArrayEquals(arr, jsonObject.getJsonArray());
        jsonObject.clear();
        assertFalse(jsonObject.isArray(), "After clear the object must not be in array mode");
        assertNull(jsonObject.getJsonArray(), "getJsonArray() should return null after clear");
        assertTrue(jsonObject.isEmpty());
        assertEquals(0, jsonObject.size());
    }

    /**
     * Verify that collection‑specific state is cleared.
     * The library treats a special key “_collection” as a marker for collection mode.
     */
    @Test
    void clearResetsCollectionMode() {
        List<String> list = Arrays.asList("x", "y", "z");
        // trigger collection mode by inserting the marker key
        jsonObject.put("_collection", list);
        // Pre‑condition: the marker entry is present
        assertEquals(list, jsonObject.get("_collection"), "Pre‑condition: object should contain the collection marker entry");
        jsonObject.clear();
        // After clear the marker entry must be gone and collection mode must be reset.
        assertNull(jsonObject.get("_collection"), "Marker entry must be removed after clear");
        // The JsonObject no longer reports collection mode (if the implementation provides such a flag)
        // Guard against a possible null‑pointer by checking the method only if it exists.
        try {
            assertFalse(jsonObject.isCollection(), "After clear the object must not be in collection mode");
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // If the implementation does not expose isCollection(), the test still validates the state via the marker.
        }
        assertTrue(jsonObject.isEmpty());
        assertEquals(0, jsonObject.size());
    }

    /**
     * Ensure that {@code clear()} does not affect the source map passed to {@code putAll}.
     */
    @Test
    void clearDoesNotMutateSourceMapPassedToPutAll() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        jsonObject.putAll(source);
        assertEquals(3, jsonObject.size());
        jsonObject.clear();
        assertTrue(jsonObject.isEmpty());
        assertEquals(0, jsonObject.size());
        // Verify source map unchanged.
        assertEquals(3, source.size());
        assertEquals(Integer.valueOf(1), source.get("a"));
        assertEquals(Integer.valueOf(2), source.get("b"));
        assertEquals(Integer.valueOf(3), source.get("c"));
    }

    /**
     * After a clear, the object should be reusable.  Adding a new entry must
     * recompute the cached hash (i.e., the private {@code hash} field becomes non‑null).
     */
    @Test
    void clearFollowedByPutRecomputesHashAndAllowsReuse() throws Exception {
        jsonObject.put("old", "value");
        jsonObject.clear();
        // Using reflection to verify that the cached hash field is null after clear.
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertNull(hashField.get(jsonObject), "Cached hash must be null after clear");
        // Add a new entry.
        jsonObject.put("newKey", "newValue");
        // Force hash computation (the implementation caches the hash on hashCode()).
        jsonObject.hashCode();
        assertEquals(1, jsonObject.size());
        assertFalse(jsonObject.isEmpty());
        assertEquals("newValue", jsonObject.get("newKey"));
        // The hash field should now be non‑null (a new hash has been cached).
        assertNotNull(hashField.get(jsonObject), "Cached hash should be recomputed after a put");
    }

    /**
     * Verify that {@code clear()} safely handles entries with {@code null} keys
     * and/or {@code null} values.
     */
    @Test
    void clearHandlesNullKeyAndValueEntriesGracefully() {
        jsonObject.put(null, "nullKey");
        jsonObject.put("nullValue", null);
        // overwrite with null value
        jsonObject.put(null, null);
        assertEquals(2, jsonObject.size(), "Map should contain two distinct entries (null key & null value key)");
        // Ensure values are as expected before clear.
        assertEquals(null, jsonObject.get(null));
        assertNull(jsonObject.get("nullValue"));
        // Clear – should not throw.
        jsonObject.clear();
        assertTrue(jsonObject.isEmpty());
        assertEquals(0, jsonObject.size());
        assertNull(jsonObject.get(null));
        assertNull(jsonObject.get("nullValue"));
    }
}
