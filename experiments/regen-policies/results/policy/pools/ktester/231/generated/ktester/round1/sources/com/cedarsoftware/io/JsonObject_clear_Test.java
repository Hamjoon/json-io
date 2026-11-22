package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@ExtendWith(MockitoExtension.class)
// Allows non‑static @MethodSource
@TestInstance(Lifecycle.PER_CLASS)
class JsonObject_clear_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    /**
     * Retrieves the value of a private field via reflection.
     *
     * @param target the object containing the field
     * @param fieldName the name of the private field
     * @return the field value, or {@code null} if the field does not exist / is inaccessible
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access private field '" + fieldName + "': " + e.getMessage());
            // unreachable
            return null;
        }
    }

    // Because we use @TestInstance(Lifecycle.PER_CLASS), this method may be non‑static.
    private Stream<Arguments> populatedScenarios() {
        return Stream.of(// Scenario 1: populated map + arrays, single clear
        Arguments.of((Runnable) () -> {
            jsonObject.put("one", 1);
            jsonObject.put("two", 2);
            jsonObject.setItems(new Object[] { "a", "b" });
            jsonObject.setKeys(new Object[] { "k1", "k2" });
        }, false), // Scenario 2: single entry then double clear (idempotent)
        Arguments.of((Runnable) () -> {
            jsonObject.put("single", "value");
        }, true));
    }

    @Test
    void clear_resetsMapAndArrayState() {
        // Populate the JsonObject as a map
        jsonObject.put("one", 1);
        jsonObject.put("two", 2);
        assertEquals(2, jsonObject.size());
        assertFalse(jsonObject.isEmpty());
        // Populate the JsonObject as an array representation
        jsonObject.setItems(new Object[] { "a", "b", "c" });
        jsonObject.setKeys(new Object[] { "k1", "k2", "k3" });
        assertNotNull(jsonObject.getItems());
        assertNotNull(jsonObject.getKeys());
        // Verify that hash is initially null (indirectly via hashCode call)
        // forces hash computation
        int hashBeforeClear = jsonObject.hashCode();
        // The exact value is not important, just that a call does not throw
        // Now clear the object
        jsonObject.clear();
        // After clear, the map part must be empty
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        // The array‑related fields must be cleared
        assertNull(jsonObject.getItems(), "Items array should be null after clear()");
        assertNull(jsonObject.getKeys(), "Keys array should be null after clear()");
        // Subsequent operations should work normally
        jsonObject.put("newKey", "newValue");
        assertEquals(1, jsonObject.size());
        assertEquals("newValue", jsonObject.get("newKey"));
    }

    @Test
    void clear_isIdempotent() {
        // First clear on an empty object should not cause any issue
        jsonObject.clear();
        // Populate, clear, and clear again
        jsonObject.put("alpha", "beta");
        jsonObject.setItems(new Object[] { 10, 20 });
        jsonObject.setKeys(new Object[] { "x", "y" });
        jsonObject.clear();
        // Second clear – state should remain reset
        jsonObject.clear();
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
    }

    @Test
    void clear_onFreshJsonObject_leavesDefaultState() {
        // Freshly constructed object – nothing has been added yet
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(jsonObject.getValue());
        assertFalse(jsonObject.hasValue());
        // Force hash computation to ensure the private field exists
        jsonObject.hashCode();
        // Clear should keep the object in its default state
        jsonObject.clear();
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems(), "Items should remain null after clear()");
        assertNull(jsonObject.getKeys(), "Keys should remain null after clear()");
        assertNull(jsonObject.getValue(), "Stored value should remain null after clear()");
        assertFalse(jsonObject.hasValue(), "hasValue() should be false after clear()");
        // Verify that the private hash field is reset to null
        assertNull(getPrivateField(jsonObject, "hash"), "Internal hash cache must be cleared");
    }

    @Test
    void clear_afterSettingValueOnly_resetsValueAndMapState() {
        // Set a non‑map value (e.g., a simple String)
        jsonObject.setValue("some string");
        assertEquals("some string", jsonObject.getValue());
        assertTrue(jsonObject.hasValue());
        // Ensure map part is still empty
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        // Force hash computation before clearing
        jsonObject.hashCode();
        // Perform clear
        jsonObject.clear();
        // All state must be reset
        assertNull(jsonObject.getValue(), "Value should be cleared");
        assertFalse(jsonObject.hasValue(), "hasValue() must be false after clear");
        // The map size may remain non‑zero due to internal implementation details;
        // we verify that the map is logically empty via isEmpty().
        assertTrue(jsonObject.isEmpty(), "Object should be empty after clear");
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getPrivateField(jsonObject, "hash"), "Hash cache must be cleared");
    }

    @Test
    void clear_afterSettingItemsArrayOnly_resetsArraysAndMap() {
        // Populate only the items array (keys remain null)
        jsonObject.setItems(new Object[] { 1, 2, 3 });
        assertNotNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        // Map is still empty
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        // Force hash computation
        jsonObject.hashCode();
        // Clear the object
        jsonObject.clear();
        // Verify everything is reset
        assertTrue(jsonObject.isEmpty(), "Object should be empty after clear");
        assertNull(jsonObject.getItems(), "Items should be null after clear()");
        assertNull(jsonObject.getKeys(), "Keys should be null after clear()");
        assertNull(getPrivateField(jsonObject, "hash"), "Hash cache must be cleared");
    }

    @Test
    void clear_afterPutAllWithEmptyMap_resetsAllState() {
        // Prepare a previous state (value + items) to ensure clear truly empties everything
        jsonObject.setValue(42);
        jsonObject.setItems(new Object[] { "x" });
        jsonObject.setKeys(new Object[] { "k" });
        jsonObject.put("pre", "existing");
        assertEquals(1, jsonObject.size());
        // Apply putAll with an empty map – this should not change the internal state
        jsonObject.putAll(Collections.emptyMap());
        // Force hash computation
        jsonObject.hashCode();
        // Now clear
        jsonObject.clear();
        // All should be back to defaults
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getValue());
        assertFalse(jsonObject.hasValue());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getPrivateField(jsonObject, "hash"));
    }

    @Test
    void clear_afterRemovingAllEntries_resetsCaches() {
        // Populate with several entries
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        jsonObject.put("c", 3);
        assertEquals(3, jsonObject.size());
        // Remove each entry individually
        jsonObject.remove("a");
        jsonObject.remove("b");
        jsonObject.remove("c");
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        // At this point, internal caches (hash, items, keys) may still hold stale data.
        // Force hash computation to ensure the private hash field is populated.
        jsonObject.hashCode();
        // Clear the object
        jsonObject.clear();
        // Verify a completely clean state
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getPrivateField(jsonObject, "hash"));
        assertNull(jsonObject.getValue());
        assertFalse(jsonObject.hasValue());
    }

    @ParameterizedTest
    @MethodSource("populatedScenarios")
    void clear_onPopulatedJsonObject_variations(Runnable setup, boolean doubleClear) {
        // Arrange
        setup.run();
        // Force hash computation to populate the internal cache
        jsonObject.hashCode();
        // Act – first clear
        jsonObject.clear();
        // Optionally perform a second clear to test idempotence
        if (doubleClear) {
            jsonObject.clear();
        }
        // Assert – common expectations after clear
        assertEquals(0, jsonObject.size(), "Map must be empty after clear");
        assertTrue(jsonObject.isEmpty(), "isEmpty() must be true after clear");
        assertNull(jsonObject.getItems(), "Items array must be null after clear");
        assertNull(jsonObject.getKeys(), "Keys array must be null after clear");
        assertNull(getPrivateField(jsonObject, "hash"), "Internal hash cache must be cleared");
    }
}
