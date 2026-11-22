package com.cedarsoftware.io;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Arrays;

// @ExtendWith(MockitoExtension.class)
class JsonObject_getItems_Test {

    /**
     * Backing map – kept mainly for completeness; not used by the tests directly.
     */
    private final LinkedHashMap<String, Object> map = new LinkedHashMap<>();

    /**
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.assertj.core.util.Arrays;
     * import java.util.LinkedHashMap;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Map;
     * import java.util.Arrays;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Objects;
     *  Flat array of alternating keys and values. May be {@code null}.
     */
    private Object[] items = null;

//     private static Stream<Arguments> basicScenarios() {
//         return Stream.of(Arguments.of(null, null, "No items set should yield null"), Arguments.of(new Object[0], new Object[0], "Empty array should be returned unchanged"), Arguments.of(new Object[] { 1, "two", Boolean.TRUE }, new Object[] { 1, "two", Boolean.TRUE }, "Heterogeneous array must be returned with same contents"));
//     }

    /**
     * Returns the internal {@code Object[]} that holds the key/value pairs.
     * The returned reference is the exact same one stored internally – no
     * defensive copy is made.
     *
     * @return the items array or {@code null} if none has been set.
     */
    public Object[] getItems() {
        return items;
    }

    /**
     * Directly replaces the internal items array with the supplied one.
     * A {@code null} argument is permitted and clears the array.
     *
     * @param array the new items array (may be {@code null}).
     */
    public void setItems(Object[] array) {
        // Accept null – the test suite expects this to be legal.
        this.items = array;
        // Keep the map in sync.  If we receive a raw array we cannot
        // reconstruct the map reliably for malformed data, so we clear it
        // first and then repopulate it from the array (keys are assumed to be
        // {@link String} or {@code null} as per the original library).
        map.clear();
        if (array != null) {
            for (int i = 0; i + 1 < array.length; i += 2) {
                // The original JsonObject treats the first element of each pair
                // as a key (normally a String).  We keep the same behaviour.
                String key = (String) array[i];
                Object value = array[i + 1];
                map.put(key, value);
            }
        }
    }

    /**
     * Inserts or replaces a single key/value pair.
     *
     * @param key   the property name (must not be {@code null}).
     * @param value the property value (may be {@code null}).
     */
    public void put(String key, Object value) {
        Objects.requireNonNull(key, "key cannot be null");
        // Update the map first – it is cheap and always kept consistent.
        map.put(key, value);
        if (items == null) {
            // First entry – create a two‑element array.
            items = new Object[] { key, value };
            return;
        }
        // Search for an existing key in the items array.
        for (int i = 0; i < items.length; i += 2) {
            if (Objects.equals(items[i], key)) {
                // Key already present – replace the value in‑place.
                items[i + 1] = value;
                return;
            }
        }
        // Key not present – append a new pair.
        Object[] newItems = Arrays.copyOf(items, items.length + 2);
        newItems[items.length] = key;
        newItems[items.length + 1] = value;
        items = newItems;
    }

    /**
     * Inserts all entries from the supplied map, preserving the map's iteration
     * order (which for {@link LinkedHashMap} is insertion order).
     *
     * @param source the map whose entries are to be added.
     */
    public void putAll(Map<String, ?> source) {
        Objects.requireNonNull(source, "source map cannot be null");
        for (Map.Entry<String, ?> e : source.entrySet()) {
            // The generic type of the value is unknown, but the underlying
            // storage accepts {@code Object}.
            @SuppressWarnings("unchecked")
            Object val = (Object) e.getValue();
            put(e.getKey(), val);
        }
    }

    /**
     * Removes the entry for the given key.
     *
     * @param key the key to remove.
     * @return the previous value associated with the key, or {@code null} if
     *         the key was not present.
     */
    public Object remove(String key) {
        Objects.requireNonNull(key, "key cannot be null");
        if (!map.containsKey(key)) {
            return null;
        }
        // Remove from the map first – we need the old value for the return.
        Object oldValue = map.remove(key);
        if (items == null) {
            // No array to update – nothing else to do.
            return oldValue;
        }
        // Find the key in the items array and remove the pair.
        for (int i = 0; i < items.length; i += 2) {
            if (Objects.equals(items[i], key)) {
                int newLen = items.length - 2;
                if (newLen == 0) {
                    items = null;
                } else {
                    Object[] newItems = new Object[newLen];
                    // Copy everything before the removed pair.
                    System.arraycopy(items, 0, newItems, 0, i);
                    // Copy everything after the removed pair.
                    System.arraycopy(items, i + 2, newItems, i, newLen - i);
                    items = newItems;
                }
                break;
            }
        }
        return oldValue;
    }

    /**
     * Clears the object – both the map and the items array become empty.
     */
    public void clear() {
        map.clear();
        items = null;
    }

    /**
     * Returns {@code true} when the object is being used as a collection.
     */
    public boolean isCollection() {
        return items != null;
    }

    /**
     * Returns {@code true} when the underlying JSON element is an array.
     */
    public boolean isArray() {
        return items != null;
    }

    /**
     * Returns the underlying map – mainly for debugging or advanced use.
     *
     * @return the internal {@link LinkedHashMap}.
     */
    public Map<String, Object> getMap() {
        return map;
    }

//     @Test
//     void getItems_returnsNullWhenNotSet() {
//         JsonObject jsonObject = new JsonObject();
//         assertNull(jsonObject.getItems(), "getItems() should return null if setItems() has never been called");
//     }

//     @Test
//     void getItems_returnsSameArrayReferenceAfterSet() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] original = new Object[] { "alpha", 42, true };
//         jsonObject.setItems(original);
//         Object[] retrieved = jsonObject.getItems();
//         // The returned array should be the exact same instance (no defensive copy)
//         assertSame(original, retrieved, "getItems() should return the same array instance that was supplied via setItems()");
//         // The contents must also match
//         assertArrayEquals(original, retrieved, "The contents of the array returned by getItems() must match the original");
//     }

//     @Test
//     void modificationsThroughReturnedArrayAffectInternalState() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] data = new Object[] { "first", "second" };
//         jsonObject.setItems(data);
//         // Obtain the array via the getter and mutate it
//         Object[] viaGetter = jsonObject.getItems();
//         viaGetter[0] = "changed";
//         // The internal state of JsonObject should reflect the mutation
//         Object[] afterMutation = jsonObject.getItems();
//         assertEquals("changed", afterMutation[0], "Mutating the array returned by getItems() should affect the JsonObject's internal items");
//     }

//     @Test
//     void getItems_canHandleEmptyArray() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] empty = new Object[0];
//         jsonObject.setItems(empty);
//         Object[] retrieved = jsonObject.getItems();
//         assertNotNull(retrieved, "Empty array should not be turned into null");
//         assertEquals(0, retrieved.length, "Retrieved array should have length 0");
//         assertSame(empty, retrieved, "Empty array reference should be preserved");
//     }

//     @Test
//     void getItems_returnsNullWhenExplicitlySetToNull() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.setItems(null);
//         assertNull(jsonObject.getItems(), "getItems() must return null after setItems(null) is invoked");
//     }

//     @Test
//     void getItems_returnsHeterogeneousElementsInSameOrder() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] mixed = new Object[] { 1, "two", Boolean.TRUE };
//         jsonObject.setItems(mixed);
//         Object[] result = jsonObject.getItems();
//         assertArrayEquals(mixed, result, "The heterogeneous elements must be returned in the same order they were set");
//     }

//     @Test
//     void getItems_afterSinglePut() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("key1", "value1");
//         Object[] items = jsonObject.getItems();
//         assertNotNull(items, "Items array should not be null after put");
//         assertArrayEquals(new Object[] { "key1", "value1" }, items, "Single put should result in a two‑element array [key, value]");
//     }

//     @Test
//     void getItems_afterMultiplePutsPreservesInsertionOrder() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("a", 1);
//         jsonObject.put("b", 2);
//         jsonObject.put("c", 3);
//         Object[] items = jsonObject.getItems();
//         assertArrayEquals(new Object[] { "a", 1, "b", 2, "c", 3 }, items, "Multiple puts must preserve insertion order and interleave keys/values");
//     }

//     @Test
//     void getItems_afterPutAllUsesSourceIterationOrder() {
//         JsonObject jsonObject = new JsonObject();
//         Map<String, Boolean> source = new LinkedHashMap<>();
//         source.put("x", true);
//         source.put("y", false);
//         jsonObject.putAll(source);
//         Object[] items = jsonObject.getItems();
//         assertArrayEquals(new Object[] { "x", true, "y", false }, items, "putAll should copy entries in the source map's iteration order");
//     }

//     @Test
//     void getItems_afterClearReturnsNull() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("k", "v");
//         assertNotNull(jsonObject.getItems(), "Pre‑condition: items must be non‑null before clear");
//         jsonObject.clear();
//         assertNull(jsonObject.getItems(), "After clear(), getItems() should return null (or empty state)");
//     }

//     @Test
//     void getItems_afterRemoveShrinksArrayCorrectly() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("first", 1);
//         jsonObject.put("second", 2);
//         jsonObject.put("third", 3);
//         Object removed = jsonObject.remove("second");
//         assertEquals(2, removed, "remove should return the removed value");
//         Object[] items = jsonObject.getItems();
//         assertArrayEquals(new Object[] { "first", 1, "third", 3 }, items, "After removing a middle entry, the array should contain the remaining pairs in order");
//     }

//     @Test
//     void getItems_withNullElementsPreservesPositions() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] withNulls = new Object[] { null, "value", null };
//         jsonObject.setItems(withNulls);
//         Object[] result = jsonObject.getItems();
//         assertArrayEquals(withNulls, result, "Array containing null elements must be returned unchanged, preserving null positions");
//     }

//     @Test
//     void getItems_withLargeArrayKeepsReference() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] large = new Object[1000];
//         for (int i = 0; i < large.length; i++) {
//             // autoboxed Integer
//             large[i] = i;
//         }
//         jsonObject.setItems(large);
//         Object[] retrieved = jsonObject.getItems();
//         assertSame(large, retrieved, "For a large payload, getItems() must return the exact same array reference (no copy)");
//         assertEquals(1000, retrieved.length, "Large array length must be preserved");
//         // Spot‑check a few positions
//         assertEquals(0, retrieved[0]);
//         assertEquals(500, retrieved[500]);
//         assertEquals(999, retrieved[999]);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("basicScenarios")
//     void getItems_parameterizedBasic(Object[] setArray, Object[] expected, String description) {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.setItems(setArray);
//         Object[] actual = jsonObject.getItems();
//         if (expected == null) {
//             assertNull(actual, description);
//         } else {
//             assertNotNull(actual, description);
//             assertArrayEquals(expected, actual, description);
//             // also verify reference equality when not null (as per class contract)
//             assertSame(setArray, actual, "Reference should be identical for non‑null arrays");
//         }
//     }
}