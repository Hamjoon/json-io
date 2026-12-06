package com.cedarsoftware.io;

import java.util.AbstractMap;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class JsonObject_asTwoArrays_Test {

    /**
     * Backing map that preserves insertion order.
     */
    private final Map<Object, Object> jsonStore = new LinkedHashMap<>();

    /**
     * Parallel arrays that may be set directly (e.g. via @keys/@items).
     */
    private Object[] keys;

    private Object[] items;

    /**
     * Helper subclass that pretends to be a reference object.
     *
     * <p>The {@code isReference()} method lives in {@link JsonValue};
     * overriding it forces the {@code asTwoArrays()} logic to skip the
     * conversion block and return {@code (null,null)}.
     */
    private static class JsonReferenceObject extends JsonObject {

        @Override
        public boolean isReference() {
            return true;
        }
    }

    /**
     * Simple unchecked exception used by {@link JsonObject} to signal illegal
     * state conditions required by the tests.
     */
    class JsonIoException extends RuntimeException {

        JsonIoException(String message) {
            super(message);
        }
    }

//     private static Stream<Boolean> conversionProvider() {
//         // first test → populated map, second test → empty map
//         return Stream.of(true, false);
//     }

    public Object put(Object key, Object value) {
        return jsonStore.put(key, value);
    }

    public Object get(Object key) {
        return jsonStore.get(key);
    }

    public boolean isEmpty() {
        return jsonStore.isEmpty();
    }

    public Set<Map.Entry<Object, Object>> entrySet() {
        return jsonStore.entrySet();
    }

    public Object[] getKeys() {
        return keys;
    }

    public void setKeys(Object[] keys) {
        this.keys = keys;
    }

    public Object[] getItems() {
        return items;
    }

    public void setItems(Object[] items) {
        this.items = items;
    }

    /**
     * Sub‑classes can override this to indicate that the object represents a
     * reference.  The default implementation returns {@code false}.
     */
    public boolean isReference() {
        return false;
    }

    /**
     * Return the keys/values of this map as a {@link Map.Entry} where the key
     * is an {@code Object[]} of keys and the value is an {@code Object[]} of
     * values.  The method also synchronises the internal {@code keys} and
     * {@code items} fields with the map contents unless they are already set.
     *
     * @return entry holding parallel key/value arrays (or {@code (null,null)}
     *         for reference objects)
     */
    public Map.Entry<Object[], Object[]> asTwoArrays() {
        // 1. Reference objects must not perform any conversion.
        if (isReference()) {
            return new AbstractMap.SimpleEntry<>(null, null);
        }
        // 2. Both arrays already supplied?
        if (keys != null && items != null) {
            if (keys.length != items.length) {
                throw new JsonIoException("@keys and @items must be same length");
            }
            // No side‑effects on the map.
            return new AbstractMap.SimpleEntry<>(keys, items);
        }
        // 3. One array present and the other missing – illegal state.
        if ((keys == null) ^ (items == null)) {
            throw new JsonIoException("@keys or @items cannot be empty");
        }
        // 4. Both are null – materialise them from the map.
        int size = jsonStore.size();
        Object[] k = new Object[size];
        Object[] v = new Object[size];
        int i = 0;
        for (Map.Entry<Object, Object> e : jsonStore.entrySet()) {
            k[i] = e.getKey();
            v[i] = e.getValue();
            i++;
        }
        // Store the newly created arrays and clear the map as required by the spec.
        this.keys = k;
        this.items = v;
        jsonStore.clear();
        return new AbstractMap.SimpleEntry<>(k, v);
    }

    public int size() {
        return jsonStore.size();
    }

    public void clear() {
        jsonStore.clear();
    }

    /**
     * When {@code keys} and {@code items} are {@code null} and the object is not a reference,
     * {@code asTwoArrays()} should copy the internal {@code jsonStore} into two arrays,
     * store them in the object and clear the map.
     */
//     @Test
//     void convertsJsonStoreToArrays() {
//         JsonObject json = new JsonObject();
//         json.put("first", 1);
//         json.put("second", 2);
//         Map.Entry<Object[], Object[]> result = json.asTwoArrays();
//         // Verify returned arrays contain the expected data in insertion order
//         assertArrayEquals(new Object[] { "first", "second" }, result.getKey());
//         assertArrayEquals(new Object[] { 1, 2 }, result.getValue());
//         // Verify the internal fields have been set
//         assertArrayEquals(new Object[] { "first", "second" }, json.getKeys());
//         assertArrayEquals(new Object[] { 1, 2 }, json.getItems());
//         // The backing map must be cleared after conversion
//         assertTrue(json.isEmpty(), "jsonStore should be cleared after conversion");
//     }

    /**
     * If {@code keys} is {@code null} but {@code items} is not, an exception must be thrown.
     */
//     @Test
//     void throwsWhenKeysNullItemsNotNull() {
//         JsonObject json = new JsonObject();
//         // keys stay null
//         json.setItems(new Object[] { "a", "b" });
//         JsonIoException ex = assertThrows(JsonIoException.class, json::asTwoArrays);
//         assertTrue(ex.getMessage().contains("@keys or @items cannot be empty"));
//     }

    /**
     * If {@code items} is {@code null} but {@code keys} is not, an exception must be thrown.
     */
//     @Test
//     void throwsWhenItemsNullKeysNotNull() {
//         JsonObject json = new JsonObject();
//         // items stay null
//         json.setKeys(new Object[] { "x", "y" });
//         JsonIoException ex = assertThrows(JsonIoException.class, json::asTwoArrays);
//         assertTrue(ex.getMessage().contains("@keys or @items cannot be empty"));
//     }

    /**
     * When both {@code keys} and {@code items} are present but their lengths differ,
     * an exception must be thrown.
     */
//     @Test
//     void throwsWhenLengthsDiffer() {
//         JsonObject json = new JsonObject();
//         json.setKeys(new Object[] { "k1", "k2" });
//         // shorter array
//         json.setItems(new Object[] { "v1" });
//         JsonIoException ex = assertThrows(JsonIoException.class, json::asTwoArrays);
//         assertTrue(ex.getMessage().contains("@keys and @items must be same length"));
//     }

    /**
     * When both {@code keys} and {@code items} are present and have the same length,
     * the method should simply return them without touching {@code jsonStore}.
     */
//     @Test
//     void returnsExistingArraysWhenBothPresentAndBalanced() {
//         JsonObject json = new JsonObject();
//         Object[] keys = new Object[] { "kA", "kB" };
//         Object[] items = new Object[] { "vA", "vB" };
//         json.setKeys(keys);
//         json.setItems(items);
//         // ensure jsonStore is not cleared
//         json.put("shouldStay", "inMap");
//         Map.Entry<Object[], Object[]> result = json.asTwoArrays();
//         // The returned arrays must be the same instances we set
//         assertSame(keys, result.getKey());
//         assertSame(items, result.getValue());
//         // jsonStore must remain unchanged
//         assertFalse(json.isEmpty(), "jsonStore should not be cleared when keys/items already exist");
//         assertEquals("inMap", json.get("shouldStay"));
//     }

    /**
     * Parameterised test that verifies conversion of {@code jsonStore} to arrays
     * for both a populated map and an empty map when the object is not a reference.
     *
     * <p>When {@code keys} and {@code items} are {@code null} the method must:
     * <ul>
     *   <li>create parallel arrays from the current {@code jsonStore}</li>
     *   <li>store those arrays in the object</li>
     *   <li>clear the backing map</li>
     * </ul>
     *
     * @param populate whether the map should be populated before conversion
     */
//     @ParameterizedTest(name = "Conversion from jsonStore when not a reference – populate={0}")
//     @MethodSource("conversionProvider")
//     void conversionFromJsonStoreWhenNotReference(boolean populate) {
//         JsonObject json = new JsonObject();
//         if (populate) {
//             json.put("a", 1);
//             json.put("b", 2);
//         }
//         Map.Entry<Object[], Object[]> result = json.asTwoArrays();
//         if (populate) {
//             // Expect the two entries we added, preserving insertion order
//             assertArrayEquals(new Object[] { "a", "b" }, result.getKey(), "Keys array must match the map order");
//             assertArrayEquals(new Object[] { 1, 2 }, result.getValue(), "Values array must match the map order");
//         } else {
//             // Empty map → empty arrays (not null)
//             assertNotNull(result.getKey(), "Key array must not be null");
//             assertNotNull(result.getValue(), "Value array must not be null");
//             assertEquals(0, result.getKey().length, "Key array should be empty");
//             assertEquals(0, result.getValue().length, "Value array should be empty");
//         }
//         // Internal fields must now hold the same arrays
//         assertArrayEquals(result.getKey(), json.getKeys(), "Internal keys field must be the same as the returned array");
//         assertArrayEquals(result.getValue(), json.getItems(), "Internal items field must be the same as the returned array");
//         // jsonStore must be cleared in both cases
//         assertTrue(json.isEmpty(), "jsonStore must be empty after conversion");
//     }

    /**
     * When the object reports {@code isReference() == true} the conversion
     * block must be bypassed.  The method should return an entry whose key
     * and value are both {@code null} and must leave {@code jsonStore}
     * untouched.
     */
//     @Test
//     void referenceObjectKeepsJsonStoreAndReturnsNullEntry() {
//         JsonReferenceObject json = new JsonReferenceObject();
//         json.put("alpha", "A");
//         json.put("beta", "B");
//         Map.Entry<Object[], Object[]> result = json.asTwoArrays();
//         // Both parts of the entry must be null
//         assertNull(result.getKey(), "Key part of entry must be null for reference objects");
//         assertNull(result.getValue(), "Value part of entry must be null for reference objects");
//         // jsonStore must stay unchanged
//         assertFalse(json.isEmpty(), "jsonStore must remain unchanged for reference objects");
//         assertEquals("A", json.get("alpha"));
//         assertEquals("B", json.get("beta"));
//     }

    /**
     * Same as {@link #referenceObjectKeepsJsonStoreAndReturnsNullEntry()}, but
     * the backing map is already empty.  The method should still return
     * {@code (null,null)} without throwing.
     */
//     @Test
//     void referenceObjectWithEmptyStoreReturnsNullEntry() {
//         // no entries added
//         JsonReferenceObject json = new JsonReferenceObject();
//         Map.Entry<Object[], Object[]> result = json.asTwoArrays();
//         assertNull(result.getKey(), "Key part must be null even when store is empty");
//         assertNull(result.getValue(), "Value part must be null even when store is empty");
//         assertTrue(json.isEmpty(), "jsonStore should still be empty");
//     }

    /**
     * When both {@code keys} and {@code items} are already present and have the
     * same length (including the empty‑array case), {@code asTwoArrays()} must
     * simply return those arrays without altering {@code jsonStore}.
     */
//     @Test
//     void returnsExistingBalancedArraysWithoutConversion() {
//         JsonObject json = new JsonObject();
//         Object[] keys = new Object[] { "x", "y", "z" };
//         Object[] items = new Object[] { 10, 20, 30 };
//         json.setKeys(keys);
//         json.setItems(items);
//         // jsonStore stays empty
//         Map.Entry<Object[], Object[]> result = json.asTwoArrays();
//         assertSame(keys, result.getKey(), "Returned keys array must be the exact instance set earlier");
//         assertSame(items, result.getValue(), "Returned items array must be the exact instance set earlier");
//         assertTrue(json.isEmpty(), "jsonStore must remain empty");
//     }

    /**
     * Edge case: both {@code keys} and {@code items} are empty arrays.
     * The method should return those empty arrays unchanged.
     */
//     @Test
//     void returnsExistingEmptyArraysWhenBalanced() {
//         JsonObject json = new JsonObject();
//         Object[] emptyKeys = new Object[0];
//         Object[] emptyItems = new Object[0];
//         json.setKeys(emptyKeys);
//         json.setItems(emptyItems);
//         // jsonStore stays empty
//         Map.Entry<Object[], Object[]> result = json.asTwoArrays();
//         assertSame(emptyKeys, result.getKey(), "Returned empty keys array must be the same instance");
//         assertSame(emptyItems, result.getValue(), "Returned empty items array must be the same instance");
//         assertTrue(json.isEmpty(), "jsonStore must remain empty");
//     }
}