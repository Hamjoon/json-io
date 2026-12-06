package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;

class JsonObject_size_Test {

    /**
     * When {@code items} is {@code null}, {@code size()} should return the size of the internal map.
     */
    @Test
    void sizeUsesJsonStoreWhenItemsIsNull() {
        JsonObject jsonObject = new JsonObject();
        // Initially empty
        assertEquals(0, jsonObject.size(), "Empty JsonObject should have size 0");
        // Populate the map via the public {@code put} method
        jsonObject.put("key1", "value1");
        jsonObject.put("key2", 42);
        jsonObject.put("key3", true);
        assertEquals(3, jsonObject.size(), "Size should reflect number of entries in jsonStore");
    }

    /**
     * When {@code items} is not {@code null}, {@code size()} must return the length of the array,
     * ignoring any entries that may also exist in the map.
     */
    @Test
    void sizeUsesArrayLengthWhenItemsIsSet() {
        JsonObject jsonObject = new JsonObject();
        // Set an array of length 2
        Object[] array = new Object[] { "hello", "world" };
        jsonObject.setItems(array);
        // Verify size reflects the array length
        assertEquals(2, jsonObject.size(), "Size should equal the length of the items array");
        // Add entries to the map – they must not affect the reported size
        jsonObject.put("extraKey", "extraValue");
        jsonObject.put("anotherKey", 123);
        assertEquals(2, jsonObject.size(), "Size should still equal the array length even after adding map entries");
    }

    /**
     * An empty array should result in a size of {@code 0}.
     */
    @Test
    void sizeReturnsZeroForEmptyArray() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[0]);
        assertEquals(0, jsonObject.size(), "Empty items array should yield size 0");
    }

    /**
     * A freshly constructed {@code JsonObject} with no items and no map entries should report size 0.
     */
    @Test
    void sizeIsZeroForNewObject() {
        JsonObject jsonObject = new JsonObject();
        assertEquals(0, jsonObject.size(), "New JsonObject should have size 0");
    }

    @Test
    @DisplayName("size() → 0 when items is null and jsonStore is empty")
    void size_itemsNull_storeEmpty() {
        JsonObject jsonObject = new JsonObject();
        assertEquals(0, jsonObject.size(), "When both items and jsonStore are empty the size must be 0");
    }

    @Test
    @DisplayName("size() → map size when items is null and jsonStore has 3 entries")
    void size_itemsNull_storeThreeEntries() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", 2);
        jsonObject.put("k3", true);
        assertEquals(3, jsonObject.size(), "With items == null, size() must reflect jsonStore size (3)");
    }

    @Test
    @DisplayName("size() → 0 for an empty items array, even if jsonStore has entries")
    void size_itemsEmptyArrayIgnoresMap() {
        JsonObject jsonObject = new JsonObject();
        // items = []
        jsonObject.setItems(new Object[0]);
        // map entry should be ignored
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        assertEquals(0, jsonObject.size(), "When items is a non‑null empty array, size() must be 0 regardless of map content");
    }

    @Test
    @DisplayName("size() → array length (5) when items is a 5‑element array")
    void size_itemsArrayLengthFive() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[] { 1, "two", 3.0, null, true });
        // add map entries – they must not affect size()
        jsonObject.put("extra", "value");
        assertEquals(5, jsonObject.size(), "When items is non‑null, size() must return its length (5) irrespective of map entries");
    }

    @Test
    @DisplayName("size() → array length (2) when items non‑null and map also has entries")
    void size_itemsArrayLengthTwoPrecedenceOverMap() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[] { "x", "y" });
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        assertEquals(2, jsonObject.size(), "Items array takes precedence over jsonStore – size must be 2");
    }

    @Test
    @DisplayName("size() counts a single entry with a null key")
    void size_nullKeyEntry() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put(null, "value");
        assertEquals(1, jsonObject.size(), "A map entry with a null key must be counted");
    }

    @Test
    @DisplayName("size() counts a single entry with a null value")
    void size_nullValueEntry() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key", null);
        assertEquals(1, jsonObject.size(), "A map entry with a null value must be counted");
    }

    @Test
    @DisplayName("size() counts two entries: null→null and \"k\"→null")
    void size_twoMixedNullEntries() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put(null, null);
        jsonObject.put("k", null);
        assertEquals(2, jsonObject.size(), "Both entries (null key/value and normal key with null value) must be counted");
    }

    @Test
    @DisplayName("size() returns array length (2) for an array of two nulls")
    void size_arrayOfTwoNulls() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[] { null, null });
        // map entries should be ignored
        jsonObject.put("ignored", "value");
        assertEquals(2, jsonObject.size(), "Array length must be reported even when all elements are null");
    }

    @Test
    @DisplayName("size() returns array length (3) for mixed‑type array")
    void size_arrayMixedTypes() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[] { 1, "two", null });
        assertEquals(3, jsonObject.size(), "Array length must be reported regardless of element types");
    }

    @Test
    @DisplayName("size() → 0 after clear() when map had entries")
    void size_afterClearMapOnly() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        // should empty map and any items
        jsonObject.clear();
        assertEquals(0, jsonObject.size(), "clear() must reset size to 0 when only map entries existed");
    }

    @Test
    @DisplayName("size() → 0 after clear() when items array was non‑empty")
    void size_afterClearWithArray() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[] { "x", "y" });
        // should discard the array
        jsonObject.clear();
        assertEquals(0, jsonObject.size(), "clear() must discard the items array and report size 0");
    }

    @Test
    @DisplayName("size() reflects putAll() map of four entries when items is null")
    void size_afterPutAllFourEntries() {
        JsonObject jsonObject = new JsonObject();
        Map<Object, Object> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        source.put("d", 4);
        jsonObject.putAll(source);
        assertEquals(4, jsonObject.size(), "After putAll() with four entries, size() must be 4");
    }

    @Test
    @DisplayName("size() decreases after remove() when three entries existed")
    void size_afterRemoveOneOfThree() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        jsonObject.put("k3", "v3");
        jsonObject.remove("k2");
        assertEquals(2, jsonObject.size(), "Removing a key must reduce the reported size");
    }

    @Test
    @DisplayName("size() falls back to map size after items set to null")
    void size_itemsResetToNullFallsBackToMap() {
        JsonObject jsonObject = new JsonObject();
        // 5‑element array first
        jsonObject.setItems(new Object[] { 1, 2, 3, 4, 5 });
        // populate map with three entries
        jsonObject.put("a", "A");
        jsonObject.put("b", "B");
        jsonObject.put("c", "C");
        // now discard the array
        jsonObject.setItems(null);
        assertEquals(3, jsonObject.size(), "When items is reset to null, size() must reflect the current map size (3)");
    }
}
