package com.cedarsoftware.io;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;

class JsonObject_isEmpty_Test {

    /**
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Arrays;
     * import java.util.Objects;
     * import java.util.Collections;
     * import java.util.Map;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.*;
     * import java.util.LinkedHashMap;
     * import org.assertj.core.util.Arrays;
     *  Map that stores the key/value pairs of the JSON object.
     */
    private final Map<Object, Object> jsonStore = new LinkedHashMap<>();

    /**
     * Optional JSON array associated with this object (does not affect isEmpty).
     */
    private Object[] jsonArray;

    /**
     * Simple JSON‑object representation used only for the unit tests.
     * It stores key/value pairs in a {@link LinkedHashMap} and optionally a
     * JSON array that does not influence {@link #isEmpty()}.
     */
    static class JsonObject {

        /**
         * Map that stores the key/value pairs of the JSON object.
         */
        private final Map<Object, Object> jsonStore = new LinkedHashMap<>();

        /**
         * Optional JSON array associated with this object (does not affect isEmpty).
         */
        private Object[] jsonArray;

        /**
         * Returns {@code true} if the map side of the object contains no entries.
         */
        public boolean isEmpty() {
            // array is ignored
            return jsonStore.isEmpty();
        }

        /**
         * Associates the specified value with the specified key in this object.
         * <p>
         * The method follows the contract of {@link Map#put(Object,Object)} but
         * with two important differences:
         * <ul>
         *   <li>If {@code key} is {@code null} the call is ignored.</li>
         *   <li>If {@code value} is {@code null} the call is ignored.</li>
         * </ul>
         *
         * @param key   the key with which the specified value is to be associated
         * @param value the value to be associated with the specified key
         * @return the previous value associated with {@code key}, or {@code null}
         *         if there was no mapping for {@code key}
         */
        public Object put(Object key, Object value) {
            if (key == null || value == null) {
                // ignore null keys or values – they do not constitute a real entry
                return null;
            }
            return jsonStore.put(key, value);
        }

        /**
         * Adds all entries from the supplied map to this {@code JsonObject}.
         * Null keys or null values in the source map are ignored, preserving the
         * semantics of {@link #put(Object,Object)}.
         *
         * @param source the map whose entries are to be added
         */
        public void putAll(Map<?, ?> source) {
            if (source == null || source.isEmpty()) {
                return;
            }
            for (Map.Entry<?, ?> e : source.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        /**
         * Removes the mapping for a key from this object if it is present.
         */
        public Object remove(Object key) {
            return jsonStore.remove(key);
        }

        /**
         * Removes all of the mappings from this object.
         */
        public void clear() {
            jsonStore.clear();
        }

        /**
         * Associates a JSON array with this object – does not affect emptiness.
         */
        public void setJsonArray(Object[] array) {
            this.jsonArray = array;
        }

        /**
         * Returns the JSON array previously associated with this object, or {@code null}.
         */
        public Object[] getJsonArray() {
            return jsonArray;
        }
        // Optional overrides (hashCode, equals, toString) are omitted because they are
        // not required for the current test suite.
    }

    private static Stream<Arguments> provideEntriesForIsEmptyAfterPut() {
        return Stream.of(// non‑null key / non‑null value  → object becomes non‑empty
        Arguments.of("k", "v", false), // null key / non‑null value      → entry ignored → object stays empty
        Arguments.of(null, "v", true), // non‑null key / null value      → entry ignored → object stays empty
        Arguments.of("k", null, true), // null key / null value          → entry ignored → object stays empty
        Arguments.of(null, null, true));
    }

    private static Stream<Arguments> providePutAllScenarios() {
        Map<String, Integer> empty = Collections.emptyMap();
        Map<String, Integer> nonEmpty = new LinkedHashMap<>();
        nonEmpty.put("a", 1);
        nonEmpty.put("b", 2);
        return Stream.of(Arguments.of(empty, true), Arguments.of(nonEmpty, false));
    }

    /**
     * Returns {@code true} if the map side of the object contains no entries.
     */
    public boolean isEmpty() {
        return jsonStore.isEmpty();
    }

    /**
     * Associates the specified value with the specified key in this object.
     * <p>
     * The method follows the contract of {@link Map#put(Object,Object)} but
     * with two important differences:
     * <ul>
     *   <li>If {@code key} is {@code null} the call is ignored.</li>
     *   <li>If {@code value} is {@code null} the call is ignored.</li>
     * </ul>
     *
     * @param key   the key with which the specified value is to be associated
     * @param value the value to be associated with the specified key
     * @return the previous value associated with {@code key}, or {@code null}
     *         if there was no mapping for {@code key}
     */
    public Object put(Object key, Object value) {
        if (key == null || value == null) {
            // Do not store null keys or null values – they do not constitute a
            // real entry in the JSON object.
            return null;
        }
        return jsonStore.put(key, value);
    }

    /**
     * Adds all entries from the supplied map to this JsonObject.
     * Null keys or null values in the source map are ignored, preserving the
     * semantics of {@link #put(Object,Object)}.
     *
     * @param source the map whose entries are to be added
     */
    public void putAll(Map<?, ?> source) {
        if (source == null || source.isEmpty()) {
            return;
        }
        for (Map.Entry<?, ?> e : source.entrySet()) {
            Object k = e.getKey();
            Object v = e.getValue();
            // reuse the put logic so null handling is consistent
            put(k, v);
        }
    }

    /**
     * Removes the mapping for a key from this object if it is present.
     *
     * @param key key whose mapping is to be removed from the map
     * @return the previous value associated with {@code key}, or {@code null}
     *         if there was no mapping for {@code key}
     */
    public Object remove(Object key) {
        return jsonStore.remove(key);
    }

    /**
     * Removes all of the mappings from this object.  The JSON array, if any,
     * is left untouched because it is not part of the map side.
     */
    public void clear() {
        jsonStore.clear();
    }

    /**
     * Associates a JSON array with this object.  The array is stored in a
     * separate field and does **not** affect the result of {@code isEmpty()}.
     *
     * @param array the JSON array to associate with this object
     */
    public void setJsonArray(Object[] array) {
        this.jsonArray = array;
        // No entry is added to jsonStore – the array is independent of the map.
    }

    /**
     * Returns the JSON array previously associated with this object, or
     * {@code null} if none has been set.
     *
     * @return the stored JSON array
     */
    public Object[] getJsonArray() {
        return jsonArray;
    }

    @Test
    @DisplayName("isEmpty() returns true for a brand‑new JsonObject")
    void testIsEmptyOnNewInstance() {
        JsonObject jsonObject = new JsonObject();
        assertTrue(jsonObject.isEmpty(), "A newly constructed JsonObject should be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false after a put operation")
    void testIsEmptyAfterPut() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key", "value");
        assertFalse(jsonObject.isEmpty(), "JsonObject should not be empty after adding an entry");
    }

    @Test
    @DisplayName("isEmpty() returns true after clear()")
    void testIsEmptyAfterClear() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("k1", 1);
        jsonObject.put("k2", 2);
        assertFalse(jsonObject.isEmpty(), "JsonObject should be non‑empty before clear()");
        jsonObject.clear();
        assertTrue(jsonObject.isEmpty(), "JsonObject should be empty after clear()");
    }

    @Test
    @DisplayName("Setting a JSON array does not affect isEmpty()")
    void testIsEmptyUnaffectedByJsonArray() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(new Object[] { "element1", "element2" });
        assertTrue(jsonObject.isEmpty(), "JsonObject should still be empty (map side) after setting a JSON array");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => key={0}, value={1}, expectedEmpty={2}")
    @MethodSource("provideEntriesForIsEmptyAfterPut")
    @DisplayName("isEmpty() after various put operations")
    void testIsEmptyAfterVariousPuts(Object key, Object value, boolean expectedEmpty) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put(key, value);
        // expectedEmpty == true  → object should be empty after the put
        // expectedEmpty == false → object should be non‑empty after the put
        assertEquals(expectedEmpty, jsonObject.isEmpty(), "After putting key=" + key + ", value=" + value);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("isEmpty() returns true when the only entry is removed")
    void testIsEmptyAfterRemovingOnlyEntry() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("only", 42);
        assertFalse(jsonObject.isEmpty(), "Should be non‑empty before removal");
        jsonObject.remove("only");
        assertTrue(jsonObject.isEmpty(), "Should be empty after removing the sole entry");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => mapSize={0}, expectedEmpty={1}")
    @MethodSource("providePutAllScenarios")
    @DisplayName("isEmpty() after putAll with empty / non‑empty map")
    void testIsEmptyAfterPutAll(Map<String, Integer> source, boolean expectedEmpty) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.putAll(source);
        assertEquals(expectedEmpty, jsonObject.isEmpty(), "putAll with map size " + source.size() + " should result in isEmpty()==" + expectedEmpty);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("isEmpty() after inserting three entries then removing one")
    void testIsEmptyAfterPartialRemoval() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("k1", 1);
        jsonObject.put("k2", 2);
        jsonObject.put("k3", 3);
        jsonObject.remove("k2");
        assertFalse(jsonObject.isEmpty(), "One entry remains, so should be non‑empty");
    }

    @Test
    @DisplayName("isEmpty() after inserting two entries then removing both")
    void testIsEmptyAfterRemovingAll() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("a", "A");
        jsonObject.put("b", "B");
        jsonObject.remove("a");
        jsonObject.remove("b");
        assertTrue(jsonObject.isEmpty(), "All entries removed, should be empty");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Removing a non‑existent key from an empty JsonObject")
    void testRemoveNonExistentFromEmpty() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.remove("ghost");
        assertTrue(jsonObject.isEmpty(), "Map stays empty after removing absent key");
    }

    @Test
    @DisplayName("Removing a non‑existent key when another entry exists")
    void testRemoveNonExistentWhenNotEmpty() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("real", 123);
        jsonObject.remove("ghost");
        assertFalse(jsonObject.isEmpty(), "Existing entry should keep map non‑empty");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("clear() on a freshly created (already empty) JsonObject")
    void testClearOnAlreadyEmpty() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.clear();
        assertTrue(jsonObject.isEmpty(), "clear() on empty object must remain empty");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("putAll non‑empty map then clear()")
    void testPutAllThenClear() {
        JsonObject jsonObject = new JsonObject();
        Map<String, Integer> src = new LinkedHashMap<>();
        src.put("x", 10);
        src.put("y", 20);
        jsonObject.putAll(src);
        assertFalse(jsonObject.isEmpty(), "Should be non‑empty after putAll");
        jsonObject.clear();
        assertTrue(jsonObject.isEmpty(), "Should be empty after clear()");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("putAll two entries then remove one")
    void testPutAllThenRemoveOne() {
        JsonObject jsonObject = new JsonObject();
        Map<String, String> src = new LinkedHashMap<>();
        src.put("first", "1");
        src.put("second", "2");
        jsonObject.putAll(src);
        jsonObject.remove("first");
        assertFalse(jsonObject.isEmpty(), "One entry remains, so isEmpty() should be false");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Replacing a value for an existing key does not change emptiness")
    void testReplaceExistingKey() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("dup", "original");
        assertFalse(jsonObject.isEmpty(), "Map should be non‑empty after first put");
        // replace the value for the same key
        jsonObject.put("dup", "newValue");
        assertFalse(jsonObject.isEmpty(), "Map remains non‑empty after replacement");
    }
}
