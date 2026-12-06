package com.cedarsoftware.io;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_get_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    /**
     * Parallel array of keys – may be {@code null}.
     */
    private Object[] keys;

    /**
     * Parallel array of values – may be {@code null}.
     */
    private Object[] items;

    /**
     * The normal map‑backed store – never {@code null}.
     */
    private final Map<Object, Object> jsonStore = new LinkedHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        jsonObject = null;
    }

    static Stream<Arguments> provideInternalArraysKeyFound() {
        return Stream.of(Arguments.of("b", 2));
    }

    static Stream<Arguments> provideInternalArraysKeyNotFound() {
        return Stream.of(Arguments.of("c"));
    }

    static Stream<Arguments> provideNoArraysKeyFound() {
        return Stream.of(Arguments.of("z", "valueZ"));
    }

    static Stream<Arguments> provideNoArraysKeyAbsent() {
        return Stream.of(Arguments.of("missing"));
    }

    /**
     * Verify that a value stored via the public {@code put} method is retrieved correctly.
     */
    @Test
    void get_usesJsonStore_whenArraysAreNull() {
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", "two");
        jsonObject.put(null, "nullKey");
        assertEquals(1, jsonObject.get("alpha"));
        assertEquals("two", jsonObject.get("beta"));
        assertEquals("nullKey", jsonObject.get(null));
        // key not present
        assertNull(jsonObject.get("gamma"));
    }

    /**
     * When {@code keys} and {@code items} arrays are present the method must search those
     * arrays and must not fall back to {@code jsonStore} even if the key exists only there.
     */
    @Test
    void get_prefersArrays_overJsonStore() {
        // Populate the parallel arrays directly via the public setters.
        Object[] keys = new Object[] { "k1", "k2", null };
        Object[] items = new Object[] { "v1", 42, "nullKeyValue" };
        jsonObject.setKeys(keys);
        jsonObject.setItems(items);
        // Also put a different entry into jsonStore to ensure it is ignored.
        jsonObject.put("k1", "shouldBeIgnored");
        jsonObject.put("extra", "extraValue");
        // Keys that exist in the arrays
        assertEquals("v1", jsonObject.get("k1"));
        assertEquals(42, jsonObject.get("k2"));
        assertEquals("nullKeyValue", jsonObject.get(null));
        // Key that exists only in jsonStore – should return null because arrays take precedence.
        assertNull(jsonObject.get("extra"));
        // Missing key – also null.
        assertNull(jsonObject.get("missing"));
    }

    /**
     * When the arrays are empty (both {@code null}) the method must behave exactly like a
     * normal {@link java.util.Map}.
     */
    @Test
    void get_behavesLikeMap_whenArraysAreNull() {
        // No call to setKeys / setItems → keys == null && items == null
        jsonObject.put("x", 100);
        assertEquals(100, jsonObject.get("x"));
        assertNull(jsonObject.get("y"));
    }

    /**
     * The method should correctly handle {@code null} as a lookup key both when using the
     * internal map and when searching the parallel arrays.
     */
    @Test
    void get_handlesNullKey_inBothPaths() {
        // Path 1 – map based
        jsonObject.put(null, "nullInMap");
        assertEquals("nullInMap", jsonObject.get(null));
        // Path 2 – array based
        jsonObject.setKeys(new Object[] { null });
        jsonObject.setItems(new Object[] { "nullInArray" });
        assertEquals("nullInArray", jsonObject.get(null));
    }

    /**
     * Internal arrays present – key is found in the parallel arrays.
     */
    @ParameterizedTest(name = "{index}: key={0} → expected={1}")
    @MethodSource("provideInternalArraysKeyFound")
    void get_internalArrays_keyFound(Object key, Object expected) {
        // keys = ["a", "b"]; items = [1, 2]
        jsonObject.setKeys(new Object[] { "a", "b" });
        jsonObject.setItems(new Object[] { 1, 2 });
        assertEquals(expected, jsonObject.get(key));
    }

    /**
     * Internal arrays present – key is not found, should return null.
     */
    @ParameterizedTest(name = "{index}: key={0} → null")
    @MethodSource("provideInternalArraysKeyNotFound")
    void get_internalArrays_keyNotFound(Object key) {
        jsonObject.setKeys(new Object[] { "a", "b" });
        jsonObject.setItems(new Object[] { 1, 2 });
        assertNull(jsonObject.get(key));
    }

    /**
     * Internal arrays present – null key exists in the arrays.
     */
    @Test
    void get_internalArrays_nullKeyPresent() {
        jsonObject.setKeys(new Object[] { null, "x" });
        jsonObject.setItems(new Object[] { 10, 20 });
        assertEquals(10, jsonObject.get(null));
    }

    /**
     * Internal arrays present – null key absent, should return null.
     */
    @Test
    void get_internalArrays_nullKeyAbsent() {
        jsonObject.setKeys(new Object[] { "a", "b" });
        jsonObject.setItems(new Object[] { 1, 2 });
        assertNull(jsonObject.get(null));
    }

    /**
     * No internal arrays – key found in jsonStore.
     */
    @ParameterizedTest(name = "{index}: key={0} → {1}")
    @MethodSource("provideNoArraysKeyFound")
    void get_noArrays_keyFound(Object key, Object expected) {
        // keys and items stay null
        jsonObject.put(key, expected);
        assertEquals(expected, jsonObject.get(key));
    }

    /**
     * No internal arrays – key absent in jsonStore.
     */
    @ParameterizedTest(name = "{index}: key={0} → null")
    @MethodSource("provideNoArraysKeyAbsent")
    void get_noArrays_keyAbsent(Object key) {
        // No entry added
        assertNull(jsonObject.get(key));
    }

    /**
     * No internal arrays – null key in jsonStore.
     */
    @Test
    void get_noArrays_nullKeyInStore() {
        jsonObject.put(null, "nullValue");
        assertEquals("nullValue", jsonObject.get(null));
    }

    /**
     * Partial arrays – keys null, items non‑null → fallback to jsonStore.
     */
    @Test
    void get_partialArrays_keysNull_itemsNonNull_fallback() {
        jsonObject.setKeys(null);
        jsonObject.setItems(new Object[] { "ignored" });
        jsonObject.put("k", "v");
        assertEquals("v", jsonObject.get("k"));
    }

    /**
     * Partial arrays – keys non‑null, items null → fallback to jsonStore.
     */
    @Test
    void get_partialArrays_keysNonNull_itemsNull_fallback() {
        jsonObject.setKeys(new Object[] { "ignored" });
        jsonObject.setItems(null);
        jsonObject.put("k2", "v2");
        assertEquals("v2", jsonObject.get("k2"));
    }

    /**
     * Internal arrays present – mismatched lengths (items shorter) should throw AIOOBE.
     */
    @Test
    void get_internalArrays_mismatchedLengths_itemsShorter_keyMatchesBeyondItems() {
        // keys length 3, items length 2
        jsonObject.setKeys(new Object[] { "x", "y", "z" });
        // missing third element
        jsonObject.setItems(new Object[] { 1, 2 });
        // Accessing "z" (index 2) must trigger ArrayIndexOutOfBoundsException
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> jsonObject.get("z"));
    }

    /**
     * Internal arrays present – mismatched lengths (items shorter) with null key at out‑of‑range index.
     */
    @Test
    void get_internalArrays_mismatchedLengths_itemsShorter_nullKeyOutOfRange() {
        jsonObject.setKeys(new Object[] { "a", "b", null });
        // only two items
        jsonObject.setItems(new Object[] { 10, 20 });
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> jsonObject.get(null));
    }
}