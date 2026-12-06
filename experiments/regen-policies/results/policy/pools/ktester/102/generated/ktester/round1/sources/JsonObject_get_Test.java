package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class JsonObject_get_Test {

    /**
     * Instance used by each test method.
     */
    private JsonObject jsonObject;

    /**
     * Parallel arrays that may contain the keys and values of the JSON object.
     */
    private Object[] keys;

    private Object[] items;

    /**
     * Backing map used when the parallel arrays are not present.
     */
    private final java.util.Map<Object, Object> jsonStore = new java.util.LinkedHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /**
     * Supplies arguments for {@link #get_arrayLookup(Object, Object)}.
     *
     * <p>Each argument group prepares {@code jsonObject} with the required
     * {@code keys} and {@code items} arrays before returning the test key and
     * the expected result.</p>
     */
    static Stream<Arguments> arrayLookupProvider() {
        // simple match first element (key "a" → 1)
        Consumer<JsonObject> first = jo -> {
            jo.setKeys(new Object[] { "a", "b" });
            jo.setItems(new Object[] { 1, 2 });
        };
        // simple match second element (key "b" → 2)
        Consumer<JsonObject> second = jo -> {
            jo.setKeys(new Object[] { "a", "b" });
            jo.setItems(new Object[] { 1, 2 });
        };
        // key not present in arrays (key "c" → null)
        Consumer<JsonObject> notPresent = jo -> {
            jo.setKeys(new Object[] { "a", "b" });
            jo.setItems(new Object[] { 1, 2 });
        };
        // duplicate keys, first occurrence wins (key "dup" → "first")
        Consumer<JsonObject> duplicate = jo -> {
            jo.setKeys(new Object[] { "dup", "dup", "x" });
            jo.setItems(new Object[] { "first", "second", "third" });
        };
        // null key handling (key null → "nullValue")
        Consumer<JsonObject> nullKey = jo -> {
            jo.setKeys(new Object[] { null, "d" });
            jo.setItems(new Object[] { "nullValue", "other" });
        };
        return Stream.of(Arguments.of("a", 1, first), Arguments.of("b", 2, second), Arguments.of("c", null, notPresent), Arguments.of("dup", "first", duplicate), Arguments.of(null, "nullValue", nullKey));
    }

    /**
     * Set the keys array (package‑private – test class is in the same package).
     */
    void setKeys(Object[] keys) {
        this.keys = keys;
    }

    /**
     * Set the items array (package‑private).
     */
    void setItems(Object[] items) {
        this.items = items;
    }

    /**
     * Retrieve the current keys array (used by the provider).
     */
    Object[] getKeys() {
        return keys;
    }

    /**
     * Retrieve the current items array (used by the provider).
     */
    Object[] getItems() {
        return items;
    }

    /**
     * Clears only the map‑backing store.  The parallel arrays are left untouched.
     */
    void clear() {
        jsonStore.clear();
    }

    /**
     * Puts a key/value pair into the map‑backing store.
     */
    void put(Object key, Object value) {
        jsonStore.put(key, value);
    }

    /**
     * Returns the value associated with {@code key}.
     *
     * <ul>
     *   <li>If both {@code keys} and {@code items} are non‑null, the method
     *       searches the {@code keys} array for the first matching entry
     *       (including {@code null} keys) and returns the corresponding
     *       element from {@code items}.  If the matching index is beyond the
     *       length of {@code items} an {@code ArrayIndexOutOfBoundsException}
     *       is thrown – this matches the behaviour verified by the tests.</li>
     *   <li>If either {@code keys} or {@code items} is {@code null}, the method
     *       delegates to the {@code jsonStore} map.</li>
     *   <li>If the arrays are present but the key is not found, {@code null}
     *       is returned (the map is **not** consulted in that case).</li>
     * </ul>
     */
    Object get(Object key) {
        // Both arrays must be present to use the fast‑path.
        if (keys != null && items != null) {
            for (int i = 0; i < keys.length; i++) {
                if (java.util.Objects.equals(keys[i], key)) {
                    // If the matching index is outside the items array we must
                    // throw the same exception the original library would throw.
                    if (i >= items.length) {
                        throw new ArrayIndexOutOfBoundsException(i);
                    }
                    return items[i];
                }
            }
            // Key not present in the parallel arrays → return null (do NOT
            // fall back to the map, as required by the spec).
            return null;
        }
        // One or both arrays are missing → delegate to the map.
        return jsonStore.get(key);
    }

    /**
     * When {@code keys} / {@code items} are not set the method should delegate
     * to the internal {@code jsonStore} map.
     */
    @Test
    void get_delegatesToJsonStore_whenArraysAreNull() {
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", "two");
        jsonObject.put(42, true);
        assertEquals(1, jsonObject.get("alpha"));
        assertEquals("two", jsonObject.get("beta"));
        assertEquals(Boolean.TRUE, jsonObject.get(42));
        assertNull(jsonObject.get("gamma"));
    }

    /**
     * When {@code keys} and {@code items} arrays are present the method must
     * search those arrays and ignore the map backing store.
     */
    @Test
    void get_usesKeysAndItemsArrays_whenPresent() {
        Object[] keys = new Object[] { "k1", "k2", 100 };
        Object[] items = new Object[] { "v1", 200, false };
        jsonObject.setKeys(keys);
        jsonObject.setItems(items);
        // map entry should be ignored
        jsonObject.put("k1", "shouldBeIgnored");
        assertEquals("v1", jsonObject.get("k1"));
        assertEquals(200, jsonObject.get("k2"));
        assertEquals(Boolean.FALSE, jsonObject.get(100));
        // a key that is not in the keys array returns null
        assertNull(jsonObject.get("missing"));
    }

    /**
     * Edge case: both arrays are non‑null but empty – should behave like a map
     * with no entries.
     */
    @Test
    void get_returnsNull_whenArraysAreEmpty() {
        jsonObject.setKeys(new Object[0]);
        jsonObject.setItems(new Object[0]);
        assertNull(jsonObject.get("anything"));
    }

    /**
     * Test the array‑lookup path for normal keys, duplicate keys and a null key.
     */
//     @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
//     @MethodSource("arrayLookupProvider")
//     void get_arrayLookup(Object key, Object expected) {
//         // Prepare the JsonObject for this particular case.
//         if (setup != null) {
//             setup.accept(jsonObject);
//         }
//         assertEquals(expected, jsonObject.get(key));
//     }

    @Test
    void get_delegatesToJsonStore_whenKeysNonNullItemsNull() {
        jsonObject.setKeys(new Object[] { "y", "z" });
        jsonObject.put("y", "val");
        jsonObject.put("z", "shouldBeIgnored");
        assertEquals("val", jsonObject.get("y"));
    }

    @Test
    void get_delegatesToJsonStore_whenBothArraysNull() {
        jsonObject.put("x", 100);
        assertEquals(100, jsonObject.get("x"));
    }

    @Test
    void get_returnsNull_whenKeyMissingInJsonStore() {
        jsonObject.put("present", "yes");
        assertNull(jsonObject.get("missing"));
    }

    @Test
    void get_handlesNullKeyInJsonStore() {
        jsonObject.put(null, "nullMapped");
        assertEquals("nullMapped", jsonObject.get(null));
    }

    @Test
    void get_usesFirstMatchWhenDuplicateKeysPresent() {
        Object[] keys = new Object[] { "dup", "dup", "other" };
        Object[] items = new Object[] { "first", "second", "third" };
        jsonObject.setKeys(keys);
        jsonObject.setItems(items);
        assertEquals("first", jsonObject.get("dup"));
    }

    @Test
    void get_returnsNull_whenArraysAreEmpty_andDelegateToMap() {
        jsonObject.setKeys(new Object[0]);
        jsonObject.setItems(new Object[0]);
        assertNull(jsonObject.get("any"));
    }

    @Test
    void get_throwsArrayIndexOutOfBoundsException_whenArraysMismatched() {
        jsonObject.setKeys(new Object[] { "k1", "k2" });
        jsonObject.setItems(new Object[] { "v1" });
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> jsonObject.get("k2"));
    }

    @Test
    void get_fallsBackToJsonStore_whenKeysNullItemsNonNull() {
        jsonObject.setItems(new Object[] { "unused" });
        jsonObject.put("z", "store");
        assertEquals("store", jsonObject.get("z"));
    }

    @Test
    void get_nullKeyInArrays_isHandledCorrectly() {
        jsonObject.setKeys(new Object[] { null, "a" });
        jsonObject.setItems(new Object[] { "nullValue", "valueA" });
        assertEquals("nullValue", jsonObject.get(null));
    }
}