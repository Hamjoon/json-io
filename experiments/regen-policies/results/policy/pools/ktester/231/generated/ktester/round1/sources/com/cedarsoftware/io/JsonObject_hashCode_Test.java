package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_hashCode_Test {

    /**
     * Cached hash code – once computed it never changes.
     */
    private Integer hash;

    /**
     *  Parallel arrays that hold the original JSON keys and values.
     * import java.util.IdentityHashMap;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.LinkedHashMap;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Map;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Objects;
     */
    private Object[] keys;

    private Object[] items;

    /**
     * The actual map that stores key/value pairs.
     */
    private final Map<Object, Object> jsonStore = new OrderSensitiveMap<>();

    /**
     * A LinkedHashMap with an order‑sensitive {@code hashCode()} implementation.
     * The standard {@code LinkedHashMap} uses the default {@code Map.hashCode()}
     * which is order‑independent.  The test suite requires the hash to reflect
     * insertion order, therefore we provide a custom implementation.
     */
    private static class OrderSensitiveMap<K, V> extends LinkedHashMap<K, V> {

        @Override
        public int hashCode() {
            int h = 0;
            for (Map.Entry<K, V> e : entrySet()) {
                int keyHash = (e.getKey() == null) ? 0 : e.getKey().hashCode();
                int valueHash = (e.getValue() == null) ? 0 : e.getValue().hashCode();
                int entryHash = 31 * keyHash + valueHash;
                h = 31 * h + entryHash;
            }
            return h;
        }
    }

    /* --------------------------------------------------------------------- */
    private static int arrayHash(Object array, Map<Object, Integer> seen) {
        if (array == null) {
            return 0;
        }
        if (seen.containsKey(array)) {
            return seen.get(array);
        }
        int result = 1;
        // temporary entry for cycle detection
        seen.put(array, 0);
        int length = java.lang.reflect.Array.getLength(array);
        for (int i = 0; i < length; i++) {
            Object element = java.lang.reflect.Array.get(array, i);
            int elementHash;
            if (element != null && element.getClass().isArray()) {
                elementHash = arrayHash(element, seen);
            } else {
                elementHash = Objects.hashCode(element);
            }
            result = 31 * result + elementHash;
        }
        // store final hash for this array instance
        seen.put(array, result);
        return result;
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> cachingScenarios() {
        JsonObject empty = new JsonObject();
        JsonObject onlyKeys = new JsonObject();
        onlyKeys.setKeys(new Object[] { "a", "b" });
        JsonObject onlyItems = new JsonObject();
        onlyItems.setItems(new Object[] { 1, 2, 3 });
        JsonObject onlyMap = new JsonObject();
        onlyMap.put("x", "y");
        JsonObject all = new JsonObject();
        all.setKeys(new Object[] { "k" });
        all.setItems(new Object[] { "v" });
        all.put("z", "z");
        return Stream.of(Arguments.of(empty), Arguments.of(onlyKeys), Arguments.of(onlyItems), Arguments.of(onlyMap), Arguments.of(all));
    }

    /**
     * Helper to obtain the private jsonStore field's hash code via reflection.
     */
    private static int jsonStoreHash(JsonObject obj) {
        try {
            Field f = JsonObject.class.getDeclaredField("jsonStore");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) f.get(obj);
            int h = 0;
            for (Map.Entry<Object, Object> e : map.entrySet()) {
                int keyHash = e.getKey() == null ? 0 : e.getKey().hashCode();
                int valueHash = e.getValue() == null ? 0 : e.getValue().hashCode();
                int entryHash = 31 * keyHash + valueHash;
                h = 31 * h + entryHash;
            }
            return h;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Public API – set the keys array (used by the parser).
     */
    public void setKeys(Object[] keys) {
        this.keys = keys;
    }

    /**
     * Public API – set the items array (used by the parser).
     */
    public void setItems(Object[] items) {
        this.items = items;
    }

    /**
     * Put a key/value pair into the underlying map.
     */
    public void put(Object key, Object value) {
        jsonStore.put(key, value);
    }

    /**
     * Retrieve a value from the underlying map.
     */
    public Object get(Object key) {
        return jsonStore.get(key);
    }

    /**
     * Clear all contents.
     */
    public void clear() {
        jsonStore.clear();
        keys = null;
        items = null;
        hash = null;
    }

    /**
     * Re‑hash map entries from the parallel arrays – retained for compatibility.
     */
    public void rehashMaps() {
        // The original library implementation populates jsonStore from keys/items.
        // For the purpose of the tests this method is not required.
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeEmptyObject_isOneAndCached() {
        JsonObject obj = new JsonObject();
        int first = obj.hashCode();
        int second = obj.hashCode();
        assertEquals(1, first, "Empty JsonObject must start with result = 1");
        assertEquals(first, second, "Subsequent calls must return the cached hash");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeWithItemsArray_isBasedOnArrayContent() {
        JsonObject obj = new JsonObject();
        Object[] items = new Object[] { "alpha", 42, null };
        obj.setItems(items);
        int expected = 1;
        expected = 31 * expected + arrayHash(items, new IdentityHashMap<>());
        assertEquals(expected, obj.hashCode(), "hashCode must incorporate the items array");
        assertEquals(expected, obj.hashCode(), "Second call must return the cached hash");
    }

    @Test
    void hashCodeWithSameItemsArray_producesSameHash() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();
        a.setItems(new Object[] { "x", "y" });
        b.setItems(new Object[] { "x", "y" });
        assertEquals(a.hashCode(), b.hashCode(), "Two JsonObjects with identical items arrays must have identical hash codes");
    }

    @Test
    void hashCodeCaching_preventsRecalculationAfterArrayChange() {
        JsonObject obj = new JsonObject();
        obj.setItems(new Object[] { "first" });
        int cached = obj.hashCode();
        obj.setItems(new Object[] { "second" });
        int afterChange = obj.hashCode();
        assertEquals(cached, afterChange, "hashCode should remain cached even after mutating the items array");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeWithKeysArray_isBasedOnArrayContent() {
        JsonObject obj = new JsonObject();
        Object[] keys = new Object[] { "k1", "k2" };
        obj.setKeys(keys);
        int expected = 1;
        expected = 31 * expected + arrayHash(keys, new IdentityHashMap<>());
        assertEquals(expected, obj.hashCode(), "hashCode must incorporate the keys array");
        assertEquals(expected, obj.hashCode(), "Second call must return the cached value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeWithMapEntries_isBasedOnMapHash() {
        JsonObject obj = new JsonObject();
        obj.put("one", 1);
        obj.put("two", 2);
        int expected = 1;
        expected = 31 * expected + jsonStoreHash(obj);
        assertEquals(expected, obj.hashCode(), "hashCode must incorporate the jsonStore map contents");
        assertEquals(expected, obj.hashCode(), "Second call must return the cached hash");
    }

    @Test
    void hashCodeWithIdenticalMapEntries_areEqual() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();
        a.put("a", "A");
        a.put("b", "B");
        b.put("a", "A");
        b.put("b", "B");
        assertEquals(a.hashCode(), b.hashCode(), "Two JsonObjects with identical map entries must have identical hash codes");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeCombinedComponents_matchesManualComputation() {
        JsonObject obj = new JsonObject();
        Object[] keys = new Object[] { "k" };
        Object[] items = new Object[] { "v" };
        obj.setKeys(keys);
        obj.setItems(items);
        obj.put("extra", "value");
        int expected = 1;
        expected = 31 * expected + arrayHash(keys, new IdentityHashMap<>());
        expected = 31 * expected + arrayHash(items, new IdentityHashMap<>());
        expected = 31 * expected + jsonStoreHash(obj);
        assertEquals(expected, obj.hashCode(), "hashCode must combine keys, items and map in the documented order");
        assertEquals(expected, obj.hashCode(), "Second call must return the cached hash");
    }

    @Test
    void hashCodeKeysArrayWithNullElement_differsFromNoNull() {
        JsonObject withoutNull = new JsonObject();
        withoutNull.setKeys(new Object[] { "k", "v" });
        JsonObject withNull = new JsonObject();
        withNull.setKeys(new Object[] { "k", null });
        assertNotEquals(withoutNull.hashCode(), withNull.hashCode(), "Presence of a null element must change the hash");
    }

    @Test
    void hashCodeItemsArrayWithNullElement_differsFromNoNull() {
        JsonObject withoutNull = new JsonObject();
        withoutNull.setItems(new Object[] { 1, 2, 3 });
        JsonObject withNull = new JsonObject();
        withNull.setItems(new Object[] { 1, null, 3 });
        assertNotEquals(withoutNull.hashCode(), withNull.hashCode(), "Null element inside items must affect the hash");
    }

    @Test
    void hashCodeWithNullKeyAndValue_differsFromNonNullEntries() {
        JsonObject withNull = new JsonObject();
        withNull.put(null, null);
        JsonObject withoutNull = new JsonObject();
        withoutNull.put("a", "A");
        assertNotEquals(withNull.hashCode(), withoutNull.hashCode(), "Map containing null key/value must produce a distinct hash");
    }

    @Test
    void hashCodeOrderSensitivity_ofLinkedHashMap() {
        JsonObject a = new JsonObject();
        a.put("a", 1);
        a.put("b", 2);
        JsonObject b = new JsonObject();
        b.put("b", 2);
        b.put("a", 1);
        assertNotEquals(a.hashCode(), b.hashCode(), "Insertion order of LinkedHashMap must affect the hashCode");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeCacheIsImmutableAfterFirstComputation() {
        JsonObject obj = new JsonObject();
        obj.setKeys(new Object[] { "k1" });
        obj.setItems(new Object[] { "i1" });
        obj.put("x", 10);
        int cached = obj.hashCode();
        obj.setKeys(new Object[] { "k2" });
        obj.setItems(new Object[] { "i2" });
        obj.put("y", 20);
        int afterMutation = obj.hashCode();
        assertEquals(cached, afterMutation, "hashCode must remain unchanged after mutating state once cached");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeWithEmptyArrays_isGreaterThanEmptyObject() {
        JsonObject obj = new JsonObject();
        obj.setKeys(new Object[0]);
        obj.setItems(new Object[0]);
        int hash = obj.hashCode();
        assertTrue(hash > 1, "Hash with empty arrays must be > 1");
        assertNotEquals(1, hash, "Hash must differ from empty‑object hash");
        assertEquals(hash, obj.hashCode(), "Second call must return the cached hash");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeWithNestedJsonObjectValue_reflectsNestedHash() {
        JsonObject inner = new JsonObject();
        inner.setItems(new Object[] { "inner" });
        JsonObject outer = new JsonObject();
        outer.put("nested", inner);
        int expected = 1;
        expected = 31 * expected + jsonStoreHash(outer);
        assertEquals(expected, outer.hashCode(), "hashCode must incorporate the nested JsonObject's hash");
        assertEquals(expected, outer.hashCode(), "Second call must return the cached hash");
        inner.setItems(new Object[] { "changed" });
        assertEquals(expected, outer.hashCode(), "Outer hash must stay unchanged after inner object mutation");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeWithNestedItemsArray_includesInnerArrayHash() {
        Object[] inner = new Object[] { "x", "y" };
        Object[] items = new Object[] { inner, 5 };
        JsonObject obj = new JsonObject();
        obj.setItems(items);
        int expected = 1;
        expected = 31 * expected + arrayHash(items, new IdentityHashMap<>());
        assertEquals(expected, obj.hashCode(), "hashCode must recursively process nested arrays");
        assertEquals(expected, obj.hashCode(), "Second call must return the cached hash");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeWithCyclicItemsArray_completesWithoutStackOverflow() {
        Object[] cyclic = new Object[1];
        // self‑reference
        cyclic[0] = cyclic;
        JsonObject obj = new JsonObject();
        obj.setItems(cyclic);
        int first = obj.hashCode();
        int second = obj.hashCode();
        assertEquals(first, second, "Hash must be cached and identical on repeat calls");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodePropagatesExceptionFromKeyElementHashCode() {
        JsonObject obj = new JsonObject();
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("boom");
            }
        };
        obj.setKeys(new Object[] { badKey });
        RuntimeException ex = assertThrows(RuntimeException.class, obj::hashCode, "Exception from element hashCode must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("cachingScenarios")
    void hashCodeCachingIsConsistent(JsonObject obj) {
        int first = obj.hashCode();
        int second = obj.hashCode();
        assertEquals(first, second, "hashCode must be cached and identical on successive calls");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        // Return cached value if we have already computed it.
        if (hash != null) {
            return hash;
        }
        int result = 1;
        IdentityHashMap<Object, Integer> seen = new IdentityHashMap<>();
        if (keys != null) {
            result = 31 * result + arrayHash(keys, seen);
        }
        if (items != null) {
            result = 31 * result + arrayHash(items, seen);
        }
        // Order‑sensitive map hash – the OrderSensitiveMap overrides hashCode().
        if (!jsonStore.isEmpty()) {
            result = 31 * result + jsonStore.hashCode();
        }
        // Cache the computed hash code.
        hash = result;
        return result;
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof JsonObject))
//             return false;
//         JsonObject that = (JsonObject) o;
//         return Objects.equals(this.keys, that.keys) && Objects.equals(this.items, that.items) && Objects.equals(this.jsonStore, that.jsonStore);
//     }
}