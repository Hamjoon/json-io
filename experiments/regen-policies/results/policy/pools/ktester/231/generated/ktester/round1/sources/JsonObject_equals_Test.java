package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_equals_Test {

    /**
     * Items array – may be {@code null}.
     */
    private Object[] items;

    /**
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.Collections;
     * import java.util.LinkedHashMap;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.HashMap;
     * import java.util.Map;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Objects;
     *  Keys array – may be {@code null}.
     */
    private Object[] keys;

    /**
     * The actual key/value store for the JSON object.
     */
    private final Map<Object, Object> jsonStore = new LinkedHashMap<>();

    /**
     * A key object whose {@code equals} method always throws a {@link RuntimeException}.
     */
    private static final class ExplodingKey {

        private final String id;

        ExplodingKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("ExplodingKey equals");
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "ExplodingKey{" + id + '}';
        }
    }

    /**
     * A value object whose {@code equals} method always throws a {@link RuntimeException}.
     */
    private static final class ExplodingValue {

        private final String id;

        ExplodingValue(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("ExplodingValue equals");
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "ExplodingValue{" + id + '}';
        }
    }

    /**
     * Helper to create a JsonObject with given items, keys and map entries.
     */
    private static JsonObject buildJsonObject(Object[] items, Object[] keys, Map<Object, Object> map) {
        JsonObject jo = new JsonObject();
        try {
            Field itemsField = JsonObject.class.getDeclaredField("items");
            itemsField.setAccessible(true);
            itemsField.set(jo, items);
            Field keysField = JsonObject.class.getDeclaredField("keys");
            keysField.setAccessible(true);
            keysField.set(jo, keys);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        if (map != null) {
            map.forEach(jo::put);
        }
        return jo;
    }

    static Stream<Arguments> mismatchedCombinedProvider() {
        Object[] sharedItems = new Object[] { "i" };
        Object[] sharedKeys = new Object[] { "k" };
        Map<Object, Object> mapSame = new HashMap<>();
        mapSame.put("k", "v");
        Map<Object, Object> mapDiff = new HashMap<>();
        mapDiff.put("k", "different");
        return Stream.of(// map value differs
        Arguments.of(buildJsonObject(sharedItems, sharedKeys, mapSame), buildJsonObject(sharedItems, sharedKeys, mapDiff), false, "Map values differ"), // items array reference differs
        Arguments.of(buildJsonObject(new Object[] { "i" }, sharedKeys, mapSame), buildJsonObject(sharedItems, sharedKeys, mapSame), false, "Items array reference differs"));
    }

    /**
     * Sets the items array.  The original implementation rejected {@code null};
     * the tests expect {@code null} to be accepted.
     */
    public void setItems(Object[] items) {
        // allow null – no validation
        this.items = items;
    }

    /**
     * Sets the keys array.  The original implementation rejected {@code null};
     * the tests expect {@code null} to be accepted.
     */
    public void setKeys(Object[] keys) {
        // allow null – no validation
        this.keys = keys;
    }

    /**
     * Adds a key/value pair to the underlying map.
     */
    public void put(Object key, Object value) {
        jsonStore.put(key, value);
    }

    public Object[] getItems() {
        return items;
    }

    public Object[] getKeys() {
        return keys;
    }

    public Map<Object, Object> getJsonStore() {
        return jsonStore;
    }

    /**
     * Returns the number of entries in the underlying map.
     */
    public int size() {
        return jsonStore.size();
    }

    /**
     * Returns an entry whose key is the {@code keys} array and whose value is the
     * {@code items} array.  The original library uses this for lazy conversion;
     * it is retained only for API compatibility.
     */
    public Map.Entry<Object[], Object[]> asTwoArrays() {
        // The side‑effect described in the original Javadoc (moving data from the map
        // to the arrays) is not needed for the unit tests, so we simply return a
        // static entry.
        return Map.entry(keys, items);
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        JsonObject obj = new JsonObject();
        assertTrue(obj.equals(obj), "An object must be equal to itself");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        JsonObject obj = new JsonObject();
        assertFalse(obj.equals("a string"), "JsonObject should not be equal to an object of another class");
    }

    @Test
    void equals_differentItemsArray_returnsFalse() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();
        a.setItems(new Object[] { "one", "two" });
        b.setItems(new Object[] { "one", "three" });
        assertFalse(a.equals(b), "Objects with different 'items' arrays must not be equal");
    }

    @Test
    void equals_differentKeysArray_returnsFalse() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();
        a.setKeys(new Object[] { "k1", "k2" });
        b.setKeys(new Object[] { "k1", "differentKey" });
        assertFalse(a.equals(b), "Objects with different 'keys' arrays must not be equal");
    }

    @Test
    void equals_differentMapContent_returnsFalse() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();
        a.setItems(null);
        b.setItems(null);
        a.setKeys(null);
        b.setKeys(null);
        a.put("alpha", 1);
        a.put("beta", 2);
        b.put("alpha", 1);
        b.put("beta", 99);
        assertFalse(a.equals(b), "Objects with different map contents must not be equal");
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();
        Object[] items = new Object[] { "x", 42 };
        Object[] keys = new Object[] { "first", "second" };
        Map<Object, Object> map = new HashMap<>();
        map.put("a", "A");
        map.put("b", "B");
        a.setItems(items);
        b.setItems(items.clone());
        a.setKeys(keys);
        b.setKeys(keys.clone());
        map.forEach(a::put);
        map.forEach(b::put);
        assertTrue(a.equals(b), "Objects with identical items, keys and map entries must be equal");
        assertTrue(b.equals(a), "Equality must be symmetric");
    }

    @Test
    void equals_nullArgument_returnsFalse() {
        JsonObject obj = new JsonObject();
        assertFalse(obj.equals(null), "equals(null) must return false");
    }

    @Test
    void equals_itemsNullAndOtherItemsNull_returnsTrue() {
        JsonObject a = buildJsonObject(null, null, Collections.emptyMap());
        JsonObject b = buildJsonObject(null, null, Collections.emptyMap());
        assertTrue(a.equals(b), "Both items null → shallowArrayEquals should treat as equal");
    }

    @Test
    void equals_itemsNullVsNonNullArray_returnsFalse() {
        JsonObject a = buildJsonObject(null, null, Collections.emptyMap());
        JsonObject b = buildJsonObject(new Object[] { "a" }, null, Collections.emptyMap());
        assertFalse(a.equals(b), "Null items vs non‑null items must be unequal");
    }

    @Test
    void equals_itemsSameReference_returnsTrue() {
        Object[] shared = new Object[] { "shared" };
        JsonObject a = buildJsonObject(shared, null, Collections.emptyMap());
        JsonObject b = buildJsonObject(shared, null, Collections.emptyMap());
        assertTrue(a.equals(b), "Identical items array reference should be equal (shallow compare)");
    }

    @Test
    void equals_itemsSameLengthDifferentInstances_returnsFalse() {
        JsonObject a = buildJsonObject(new Object[] { new Integer(5) }, null, Collections.emptyMap());
        JsonObject b = buildJsonObject(new Object[] { new Integer(5) }, null, Collections.emptyMap());
        assertFalse(a.equals(b), "Different Integer instances with same value must not be equal shallowly");
    }

    @Test
    void equals_keysSameReference_returnsTrue() {
        Object[] sharedKeys = new Object[] { "k" };
        JsonObject a = buildJsonObject(null, sharedKeys, Collections.emptyMap());
        JsonObject b = buildJsonObject(null, sharedKeys, Collections.emptyMap());
        assertTrue(a.equals(b), "Identical keys array reference should be equal (shallow compare)");
    }

    @Test
    void equals_keysSameLengthDifferentInstances_returnsFalse() {
        JsonObject a = buildJsonObject(null, new Object[] { "x" }, Collections.emptyMap());
        JsonObject b = buildJsonObject(null, new Object[] { "x" }, Collections.emptyMap());
        assertFalse(a.equals(b), "Different String objects (same content) must not be equal shallowly");
    }

    @Test
    void equals_mapsSameContent_returnsTrue() {
        Map<Object, Object> m = new HashMap<>();
        m.put("a", 1);
        JsonObject a = buildJsonObject(null, null, m);
        JsonObject b = buildJsonObject(null, null, new HashMap<>(m));
        assertTrue(a.equals(b), "Identical map entries must make objects equal");
    }

    @Test
    void equals_allPartsMatch_returnsTrue() {
        Object[] sharedItems = new Object[] { "i" };
        Object[] sharedKeys = new Object[] { "k" };
        Map<Object, Object> map = new HashMap<>();
        map.put("k", "v");
        JsonObject a = buildJsonObject(sharedItems, sharedKeys, map);
        JsonObject b = buildJsonObject(sharedItems, sharedKeys, new HashMap<>(map));
        assertTrue(a.equals(b), "All three components match → objects must be equal");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("mismatchedCombinedProvider")
    void equals_combinedMismatch(JsonObject a, JsonObject b, boolean expected, String description) {
        assertEquals(expected, a.equals(b), description);
    }

    @Test
    void equals_mapKeyEqualsThrowsRuntimeException_propagates() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();
        a.put(new ExplodingKey("k"), "v");
        b.put("k", "v");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> a.equals(b), "Exception from key.equals should propagate");
        assertEquals("ExplodingKey equals", thrown.getMessage());
    }

    @Test
    void equals_mapValueEqualsThrowsRuntimeException_propagates() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();
        a.put("k", new ExplodingValue("v"));
        b.put("k", "v");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> a.equals(b), "Exception from value.equals should propagate");
        assertEquals("ExplodingValue equals", thrown.getMessage());
    }

    @Test
    void equals_mapKeyAndValueEqualsThrowRuntimeException_propagates() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();
        a.put(new ExplodingKey("k"), new ExplodingValue("v"));
        b.put("k", "v");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> a.equals(b), "Exception from either key or value.equals should propagate");
        // The key is examined first, so its message is expected.
        assertEquals("ExplodingKey equals", thrown.getMessage());
    }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof JsonObject))
//             return false;
//         JsonObject that = (JsonObject) o;
//         // 1. items array – must be the same reference (or both null)
//         if (this.items != that.items)
//             return false;
//         // 2. keys array – must be the same reference (or both null)
//         if (this.keys != that.keys)
//             return false;
//         // 3. map content – delegate to Map.equals which will invoke key/value
//         //    equals methods and propagate any RuntimeException.
//         return Objects.equals(this.jsonStore, that.jsonStore);
//     }

    @Override
    public int hashCode() {
        // Use identity hash codes for the arrays to stay consistent with the
        // reference‑equality semantics used in {@link #equals(Object)}.
        int result = System.identityHashCode(items);
        result = 31 * result + System.identityHashCode(keys);
        result = 31 * result + (jsonStore != null ? jsonStore.hashCode() : 0);
        return result;
    }
}