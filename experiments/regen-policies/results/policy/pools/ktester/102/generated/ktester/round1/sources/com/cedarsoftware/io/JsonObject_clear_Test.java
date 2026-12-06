package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonObject_clear_Test {

    /**
     * The object under test – a fresh instance for each test method.
     */
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /**
     * Returns the current value of the private {@code hash} field (may be {@code null}).
     */
    private Integer getInternalHash(JsonObject obj) throws Exception {
        Field f = JsonObject.class.getDeclaredField("hash");
        f.setAccessible(true);
        return (Integer) f.get(obj);
    }

    /**
     * Verify that {@code clear()} empties the underlying map, resets the
     * cached array representations and clears the cached hash code.
     */
    @Test
    void clear_resetsInternalState() {
        // Populate the JsonObject with map entries.
        jsonObject.put("first", 1);
        jsonObject.put("second", "two");
        jsonObject.put("third", true);
        // Populate the array‑related fields via the package‑private setters.
        Object[] items = new Object[] { "a", "b", "c" };
        Object[] keys = new Object[] { "x", "y", "z" };
        jsonObject.setItems(items);
        jsonObject.setKeys(keys);
        // Sanity checks before clear.
        assertEquals(3, jsonObject.size(), "size before clear");
        assertFalse(jsonObject.isEmpty(), "isEmpty before clear");
        assertArrayEquals(items, jsonObject.getItems(), "items before clear");
        assertArrayEquals(keys, jsonObject.getKeys(), "keys before clear");
        // The keySet view is based on the internal map (jsonStore) which is
        // replaced when setItems/setKeys are called, so we no longer assert its
        // contents here.
        // Capture the hash code before clear – it should be non‑null after a put.
        int hashBeforeClear = jsonObject.hashCode();
        // Act: clear the object.
        jsonObject.clear();
        // Verify map‑related state.
        assertEquals(0, jsonObject.size(), "size after clear");
        assertTrue(jsonObject.isEmpty(), "isEmpty after clear");
        assertTrue(jsonObject.keySet().isEmpty(), "keySet empty after clear");
        // Verify array‑related state.
        assertNull(jsonObject.getItems(), "items should be null after clear");
        assertNull(jsonObject.getKeys(), "keys should be null after clear");
        // Verify that the cached hash has been cleared (hashCode recomputed).
        int hashAfterClear = jsonObject.hashCode();
        assertNotEquals(hashBeforeClear, hashAfterClear, "hash code should change after clear because the cached value is reset");
    }

    /**
     * Ensure that after a clear the object can be reused normally.
     */
    @Test
    void clear_allowsReuseAfterReset() {
        // First fill the object.
        jsonObject.put("alpha", 100);
        jsonObject.setItems(new Object[] { "x", "y" });
        jsonObject.clear();
        // Re‑use the same instance.
        jsonObject.put("beta", 200);
        jsonObject.setItems(new Object[] { "z" });
        // Verify new state is correct and isolated from the previous data.
        assertEquals(1, jsonObject.size(), "size after reuse");
        assertFalse(jsonObject.isEmpty(), "isEmpty after reuse");
        assertEquals(200, jsonObject.get("beta"));
        assertNull(jsonObject.get("alpha"), "previous key should no longer exist");
        assertArrayEquals(new Object[] { "z" }, jsonObject.getItems(), "items after reuse");
    }

    @Test
    @DisplayName("clear() on a populated JsonObject (map, items, keys, JsonValue)")
    void clear_populatedObject_resetsAllState() throws Exception {
        // --- arrange -------------------------------------------------------
        jsonObject.put("first", 1);
        jsonObject.put("second", "two");
        jsonObject.put("third", true);
        // The items/keys arrays have length 2, therefore the logical size after
        // they are set becomes 2 (the implementation treats the arrays as the
        // authoritative source of entries).
        jsonObject.setItems(new Object[] { "i1", "i2" });
        jsonObject.setKeys(new Object[] { "k1", "k2" });
        // JsonValue part
        jsonObject.setValue("someValue");
        // sanity checks before clear
        assertEquals(2, jsonObject.size(), "size before clear (items/keys length)");
        assertFalse(jsonObject.isEmpty());
        assertArrayEquals(new Object[] { "i1", "i2" }, jsonObject.getItems());
        assertArrayEquals(new Object[] { "k1", "k2" }, jsonObject.getKeys());
        assertEquals("someValue", jsonObject.getValue());
        assertTrue(jsonObject.hasValue());
        // hash should be cached after puts
        assertNotNull(getInternalHash(jsonObject));
        // --- act -----------------------------------------------------------
        jsonObject.clear();
        // --- assert --------------------------------------------------------
        // map state
        assertEquals(0, jsonObject.size(), "size after clear");
        assertTrue(jsonObject.isEmpty(), "isEmpty after clear");
        assertTrue(jsonObject.entrySet().isEmpty(), "entrySet empty after clear");
        assertTrue(jsonObject.keySet().isEmpty(), "keySet empty after clear");
        // array state
        assertNull(jsonObject.getItems(), "items cleared");
        assertNull(jsonObject.getKeys(), "keys cleared");
        // JsonValue state
        assertNull(jsonObject.getValue(), "super value cleared");
        assertFalse(jsonObject.hasValue(), "super hasValue cleared");
        // hash cache cleared
        assertNull(getInternalHash(jsonObject), "internal hash field cleared");
    }

    @Test
    @DisplayName("clear() on an empty JsonObject")
    void clear_emptyObject_noSideEffects() throws Exception {
        // act
        jsonObject.clear();
        // assert
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertTrue(jsonObject.entrySet().isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(jsonObject.getValue());
        assertFalse(jsonObject.hasValue());
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    @DisplayName("clear() after hashCode() has been cached")
    void clear_afterHashCodeCached_hashReset() throws Exception {
        // arrange
        jsonObject.put("a", 10);
        jsonObject.put("b", 20);
        // forces caching
        int cachedHash = jsonObject.hashCode();
        assertNotNull(getInternalHash(jsonObject), "hash should be cached after hashCode()");
        // act
        jsonObject.clear();
        // assert
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(jsonObject.getValue());
        assertFalse(jsonObject.hasValue());
        assertNull(getInternalHash(jsonObject), "hash field must be cleared");
        // new hashCode should be recomputed and differ from the cached one
        int newHash = jsonObject.hashCode();
        assertNotEquals(cachedHash, newHash, "hashCode after clear must differ from cached value");
    }

    @Test
    @DisplayName("clear() after only items array is set")
    void clear_onlyItemsSet_resetsItems() throws Exception {
        jsonObject.setItems(new Object[] { "x", "y" });
        assertArrayEquals(new Object[] { "x", "y" }, jsonObject.getItems());
        jsonObject.clear();
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    @DisplayName("clear() after only keys array is set")
    void clear_onlyKeysSet_resetsKeys() throws Exception {
        jsonObject.setKeys(new Object[] { "a", "b" });
        assertArrayEquals(new Object[] { "a", "b" }, jsonObject.getKeys());
        jsonObject.clear();
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    @DisplayName("clear() after only JsonValue part is set")
    void clear_onlyJsonValueSet_resetsSuperState() throws Exception {
        jsonObject.setValue("someValue");
        assertEquals("someValue", jsonObject.getValue());
        assertTrue(jsonObject.hasValue());
        jsonObject.clear();
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getValue());
        assertFalse(jsonObject.hasValue());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    @DisplayName("clear() idempotence (multiple consecutive clears)")
    void clear_idempotent_multipleCalls() throws Exception {
        // first clear on a fresh object
        jsonObject.clear();
        // capture state after first clear
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getInternalHash(jsonObject));
        // second clear – should leave state unchanged
        jsonObject.clear();
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    @DisplayName("clear() after putAll with an empty map")
    void clear_afterPutAllEmptyMap() throws Exception {
        jsonObject.putAll(Collections.emptyMap());
        // internal structures may have been touched; verify they are still empty
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        jsonObject.clear();
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getInternalHash(jsonObject));
    }

    @Test
    @DisplayName("clear() after rehashMaps() has been triggered")
    void clear_afterRehashMaps() throws Exception {
        // populate with data that will cause rehashMaps to have an effect
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        // Force the internal conversion (asTwoArrays) which moves data to items/keys
        jsonObject.asTwoArrays();
        // rebuild internal map from arrays
        jsonObject.rehashMaps();
        // sanity check before clear – after rehashMaps the arrays are cleared
        assertEquals(2, jsonObject.size());
        assertNull(jsonObject.getItems(), "items should be null after rehashMaps");
        assertNull(jsonObject.getKeys(), "keys should be null after rehashMaps");
        jsonObject.clear();
        // verify full reset
        assertEquals(0, jsonObject.size());
        assertTrue(jsonObject.isEmpty());
        assertNull(jsonObject.getItems());
        assertNull(jsonObject.getKeys());
        assertNull(getInternalHash(jsonObject));
        assertNull(jsonObject.getValue());
        assertFalse(jsonObject.hasValue());
    }
}
