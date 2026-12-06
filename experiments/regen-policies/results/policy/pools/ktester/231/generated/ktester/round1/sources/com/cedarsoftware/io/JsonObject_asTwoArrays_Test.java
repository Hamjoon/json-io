package com.cedarsoftware.io;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_asTwoArrays_Test {

    /**
     * Parallel arrays used when the JSON representation contains @keys / @items.
     */
    private Object[] keys;

    private Object[] items;

    /**
     * The actual map that stores the JSON fields.
     */
    private final LinkedHashMap<Object, Object> jsonStore = new LinkedHashMap<>();

    /**
     * Creates a {@link JsonObject} that pretends to be a reference object.
     */
    private JsonObject createReferenceObject() {
        return new JsonObject() {

            @Override
            public boolean isReference() {
                return true;
            }
        };
    }

    /**
     * Returns a shallow copy of an array for readability in assertions.
     */
    private static Object[] copy(Object[] src) {
        return src == null ? null : Arrays.copyOf(src, src.length);
    }

    private static Stream<Arguments> conversionMatrixProvider() {
        // description, jsonStore entries, expected keys, expected items
        return Stream.of(Arguments.of("single null key", Map.of((Object) null, "value"), new Object[] { null }, new Object[] { "value" }), Arguments.of("single null value", Map.of("key", null), new Object[] { "key" }, new Object[] { null }), Arguments.of("multiple mixed entries", Map.of("name", "John", "age", 30), new Object[] { "name", "age" }, new Object[] { "John", 30 }));
    }

    /**
     * Override in subclasses that represent reference objects.
     */
    public boolean isReference() {
        return false;
    }

    public Object[] getKeys() {
        return keys;
    }

    public Object[] getItems() {
        return items;
    }

    public void setKeys(Object[] keys) {
        this.keys = keys;
    }

    public void setItems(Object[] items) {
        this.items = items;
    }

    /**
     * Returns the keys/values of this map as a {@link Map.Entry} where the
     * key is an {@code Object[]} of keys and the value is an {@code Object[]}
     * of values.
     *
     * <p>The method also moves the data from the internal {@code jsonStore}
     * into the {@code keys} and {@code items} fields (if they are not already
     * set) and clears the {@code jsonStore}.  For reference objects
     * ( {@link #isReference()} returns {@code true} ) the conversion from
     * {@code jsonStore} never happens – the method only validates the
     * existing arrays.
     *
     * @throws JsonIoException if only one of the parallel arrays is set
     *                         or if their lengths differ.
     */
//     public Map.Entry<Object[], Object[]> asTwoArrays() {
//         // Reference objects have special handling – they never convert jsonStore.
//         if (isReference()) {
//             if (keys == null && items == null) {
//                 return new AbstractMap.SimpleImmutableEntry<>(null, null);
//             }
//             // fall through to normal validation for the non‑null case
//         }
//         // If either array is already present we must validate them.
//         if (keys != null || items != null) {
//             if (keys == null || items == null) {
//                 throw new JsonIoException("@keys or @items cannot be empty");
//             }
//             if (keys.length != items.length) {
//                 throw new JsonIoException("@keys and @items must be same length");
//             }
//             // Both arrays are present and valid – return them unchanged.
//             return new AbstractMap.SimpleImmutableEntry<>(keys, items);
//         }
//         // Both arrays are null – convert the jsonStore contents.
//         int sz = jsonStore.size();
//         Object[] kArr = new Object[sz];
//         Object[] vArr = new Object[sz];
//         int i = 0;
//         for (Entry<Object, Object> e : jsonStore.entrySet()) {
//             kArr[i] = e.getKey();
//             vArr[i] = e.getValue();
//             i++;
//         }
//         // Store the newly created arrays and clear the map.
//         this.keys = kArr;
//         this.items = vArr;
//         jsonStore.clear();
//         return new AbstractMap.SimpleImmutableEntry<>(kArr, vArr);
//     }

//     @Override
//     public int size() {
//         return jsonStore.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return jsonStore.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return jsonStore.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return jsonStore.containsValue(value);
//     }

//     @Override
//     public Object get(Object key) {
//         return jsonStore.get(key);
//     }

//     @Override
//     public Object put(Object key, Object value) {
//         return jsonStore.put(key, value);
//     }

//     @Override
//     public Object remove(Object key) {
//         return jsonStore.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends Object, ? extends Object> m) {
//         jsonStore.putAll(m);
//     }

//     @Override
//     public void clear() {
//         jsonStore.clear();
//     }

//     @Override
//     public Set<Entry<Object, Object>> entrySet() {
//         return jsonStore.entrySet();
//     }

//     @Override
//     public java.util.Collection<Object> values() {
//         return jsonStore.values();
//     }

//     @Override
//     public java.util.Set<Object> keySet() {
//         return jsonStore.keySet();
//     }

//     @Test
//     void asTwoArrays_convertsJsonStoreToArrays_whenKeysAndItemsNull() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("first", 1);
//         jsonObject.put("second", "two");
//         jsonObject.put("third", true);
//         assertNull(jsonObject.getKeys(), "keys should be null before conversion");
//         assertNull(jsonObject.getItems(), "items should be null before conversion");
//         assertEquals(3, jsonObject.size(), "jsonStore should contain three entries");
//         Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();
//         Object[] expectedKeys = new Object[] { "first", "second", "third" };
//         Object[] expectedValues = new Object[] { 1, "two", true };
//         assertArrayEquals(expectedKeys, result.getKey(), "Returned keys array is incorrect");
//         assertArrayEquals(expectedValues, result.getValue(), "Returned values array is incorrect");
//         assertArrayEquals(expectedKeys, jsonObject.getKeys(), "Internal keys array not set correctly");
//         assertArrayEquals(expectedValues, jsonObject.getItems(), "Internal items array not set correctly");
//         assertEquals(0, jsonObject.size(), "jsonStore should be cleared after conversion");
//     }

//     @Test
//     void asTwoArrays_throwsWhenOnlyItemsSet() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.setItems(new Object[] { "onlyItem" });
//         JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::asTwoArrays);
//         assertTrue(ex.getMessage().contains("@keys or @items cannot be empty"));
//     }

//     @Test
//     void asTwoArrays_throwsWhenOnlyKeysSet() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.setKeys(new Object[] { "onlyKey" });
//         JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::asTwoArrays);
//         assertTrue(ex.getMessage().contains("@keys or @items cannot be empty"));
//     }

//     @Test
//     void asTwoArrays_throwsWhenLengthsDiffer() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.setKeys(new Object[] { "k1", "k2" });
//         jsonObject.setItems(new Object[] { "v1", "v2", "v3" });
//         JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::asTwoArrays);
//         assertTrue(ex.getMessage().contains("@keys and @items must be same length"));
//     }

//     @Test
//     void asTwoArrays_returnsExistingArraysWhenBothPresentAndEqualLength() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] keys = new Object[] { "a", "b" };
//         Object[] items = new Object[] { 10, 20 };
//         jsonObject.setKeys(keys);
//         jsonObject.setItems(items);
//         Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();
//         assertSame(keys, result.getKey());
//         assertSame(items, result.getValue());
//     }

//     @Test
//     void asTwoArrays_convertsEmptyJsonStoreToEmptyArrays() {
//         JsonObject jsonObject = new JsonObject();
//         assertEquals(0, jsonObject.size());
//         assertNull(jsonObject.getKeys());
//         assertNull(jsonObject.getItems());
//         Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();
//         assertArrayEquals(new Object[0], result.getKey());
//         assertArrayEquals(new Object[0], result.getValue());
//         assertArrayEquals(new Object[0], jsonObject.getKeys());
//         assertArrayEquals(new Object[0], jsonObject.getItems());
//         assertEquals(0, jsonObject.size());
//     }

//     @Test
//     void asTwoArrays_handlesNullKeyInJsonStore() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put(null, "value");
//         Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();
//         Object[] expectedKeys = new Object[] { null };
//         Object[] expectedValues = new Object[] { "value" };
//         assertArrayEquals(expectedKeys, result.getKey());
//         assertArrayEquals(expectedValues, result.getValue());
//         assertArrayEquals(expectedKeys, jsonObject.getKeys());
//         assertArrayEquals(expectedValues, jsonObject.getItems());
//         assertEquals(0, jsonObject.size());
//     }

//     @Test
//     void asTwoArrays_handlesNullValueInJsonStore() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("key", null);
//         Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();
//         Object[] expectedKeys = new Object[] { "key" };
//         Object[] expectedValues = new Object[] { null };
//         assertArrayEquals(expectedKeys, result.getKey());
//         assertArrayEquals(expectedValues, result.getValue());
//         assertArrayEquals(expectedKeys, jsonObject.getKeys());
//         assertArrayEquals(expectedValues, jsonObject.getItems());
//         assertEquals(0, jsonObject.size());
//     }

//     @Test
//     void asTwoArrays_referenceObject_returnsExistingArrays_whenBothPresent() {
//         JsonObject jsonObject = createReferenceObject();
//         Object[] keys = new Object[] { "a", "b" };
//         Object[] items = new Object[] { 1, 2 };
//         jsonObject.setKeys(keys);
//         jsonObject.setItems(items);
//         Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();
//         assertSame(keys, result.getKey());
//         assertSame(items, result.getValue());
//     }

//     @Test
//     void asTwoArrays_referenceObject_throwsWhenOnlyItemsSet() {
//         JsonObject jsonObject = createReferenceObject();
//         jsonObject.setItems(new Object[] { "onlyItem" });
//         JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::asTwoArrays);
//         assertTrue(ex.getMessage().contains("@keys or @items cannot be empty"));
//     }

//     @Test
//     void asTwoArrays_referenceObject_throwsWhenLengthsDiffer() {
//         JsonObject jsonObject = createReferenceObject();
//         jsonObject.setKeys(new Object[] { "k1" });
//         jsonObject.setItems(new Object[] { "v1", "v2" });
//         JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::asTwoArrays);
//         assertTrue(ex.getMessage().contains("@keys and @items must be same length"));
//     }

//     @Test
//     void asTwoArrays_referenceObject_returnsNullEntry_whenBothArraysNull() {
//         JsonObject jsonObject = createReferenceObject();
//         Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();
//         assertNull(result.getKey());
//         assertNull(result.getValue());
//     }

//     @Test
//     void asTwoArrays_returnsExistingArraysAndLeavesJsonStoreIntact() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("x", true);
//         jsonObject.put("y", false);
//         int originalSize = jsonObject.size();
//         Object[] keys = new Object[] { "x", "y" };
//         Object[] items = new Object[] { true, false };
//         jsonObject.setKeys(keys);
//         jsonObject.setItems(items);
//         Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();
//         assertSame(keys, result.getKey());
//         assertSame(items, result.getValue());
//         assertEquals(originalSize, jsonObject.size());
//     }

//     @Test
//     void asTwoArrays_throwsWhenPreSetArraysDifferLengthEvenIfJsonStoreHasEntries() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("alpha", 1);
//         jsonObject.put("beta", 2);
//         int originalSize = jsonObject.size();
//         jsonObject.setKeys(new Object[] { "k1", "k2" });
//         jsonObject.setItems(new Object[] { "v1" });
//         JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::asTwoArrays);
//         assertTrue(ex.getMessage().contains("@keys and @items must be same length"));
//         assertEquals(originalSize, jsonObject.size());
//     }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("conversionMatrixProvider")
    void asTwoArrays_parameterisedConversion(String description, Map<Object, Object> entries, Object[] expectedKeys, Object[] expectedItems) {
        JsonObject jsonObject = new JsonObject();
        entries.forEach(jsonObject::put);
        Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();
        assertArrayEquals(expectedKeys, result.getKey(), "Keys mismatch for: " + description);
        assertArrayEquals(expectedItems, result.getValue(), "Items mismatch for: " + description);
        assertArrayEquals(expectedKeys, jsonObject.getKeys(), "Internal keys mismatch for: " + description);
        assertArrayEquals(expectedItems, jsonObject.getItems(), "Internal items mismatch for: " + description);
        assertEquals(0, jsonObject.size(), "jsonStore should be cleared for: " + description);
    }
}