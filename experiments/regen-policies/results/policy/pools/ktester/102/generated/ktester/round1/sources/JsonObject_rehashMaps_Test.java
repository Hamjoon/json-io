package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonObject_rehashMaps_Test {

    /**
     * The object under test.
     */
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        jsonObject = null;
    }

    /**
     * Sets a private field (including inherited fields) via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Class<?> cls = target.getClass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    f.set(target, value);
                    return;
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                }
            }
            throw new NoSuchFieldException("Field " + fieldName + " not found in hierarchy");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static List<Object[]> earlyReturnProvider() {
        return List.of(new Object[] { "keys only", new Object[] { "k1", "k2" }, null }, new Object[] { "items only", null, new Object[] { 1, 2 } });
    }

    @Test
    @DisplayName("rehashMaps() does nothing when keys/items are null")
    void rehashMaps_NoArrays_NoEffect() {
        // Ensure the internal arrays are null (the default state)
        assertNull(jsonObject.getKeys(), "keys should be null before rehash");
        assertNull(jsonObject.getItems(), "items should be null before rehash");
        // Invoke the method under test
        jsonObject.rehashMaps();
        // Verify that the map remains empty and the arrays are still null
        assertTrue(jsonObject.isEmpty(), "JsonObject map should stay empty");
        assertNull(jsonObject.getKeys(), "keys should remain null after rehash");
        assertNull(jsonObject.getItems(), "items should remain null after rehash");
    }

    @Test
    @DisplayName("rehashMaps() transfers entries from arrays to the map and clears arrays")
    void rehashMaps_WithArrays_TransfersEntriesAndClearsArrays() {
        // Prepare parallel key/value arrays
        Object[] keys = new Object[] { "first", "second", "third" };
        Object[] values = new Object[] { 1, "two", 3.0 };
        // Populate the JsonObject's internal arrays
        jsonObject.setKeys(keys);
        jsonObject.setItems(values);
        // Pre‑condition checks
        assertArrayEquals(keys, jsonObject.getKeys(), "keys should be set correctly");
        assertArrayEquals(values, jsonObject.getItems(), "items should be set correctly");
        assertTrue(jsonObject.isEmpty(), "map should be empty before rehash");
        // Perform the rehash
        jsonObject.rehashMaps();
        // Verify that the arrays have been cleared
        assertNull(jsonObject.getKeys(), "keys should be cleared after rehash");
        assertNull(jsonObject.getItems(), "items should be cleared after rehash");
        // Verify that all entries are now present in the map view
        assertEquals(3, jsonObject.size(), "map should contain three entries after rehash");
        assertEquals(1, jsonObject.get("first"));
        assertEquals("two", jsonObject.get("second"));
        assertEquals(3.0, jsonObject.get("third"));
        // The map view should report the correct keySet and values collection
        assertTrue(jsonObject.keySet().containsAll(java.util.List.of("first", "second", "third")));
        assertTrue(jsonObject.values().containsAll(java.util.List.of(1, "two", 3.0)));
    }

    /**
     * Retrieves a private field value via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) {
        try {
            Class<?> cls = target.getClass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    return (T) f.get(target);
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                }
            }
            throw new NoSuchFieldException("Field " + fieldName + " not found in hierarchy");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("earlyReturnProvider")
    @DisplayName("rehashMaps() early‑return when either keys or items is null")
    void rehashMaps_EarlyReturnWhenOneArrayMissing(String caseName, Object[] keys, Object[] items) {
        // Set up the arrays according to the parameters
        if (keys != null)
            jsonObject.setKeys(keys);
        if (items != null)
            jsonObject.setItems(items);
        // Capture current internal state
        Map<Object, Object> beforeStore = new LinkedHashMap<>(getPrivateField(jsonObject, "jsonStore"));
        Integer beforeHash = getPrivateField(jsonObject, "hash");
        Object[] beforeKeys = jsonObject.getKeys();
        Object[] beforeItems = jsonObject.getItems();
        jsonObject.rehashMaps();
        // No modification should have happened
        Map<Object, Object> afterStore = getPrivateField(jsonObject, "jsonStore");
        Integer afterHash = getPrivateField(jsonObject, "hash");
        assertEquals(beforeStore, afterStore, "jsonStore must stay unchanged");
        assertEquals(beforeHash, afterHash, "hash must stay unchanged");
        assertArrayEquals(beforeKeys, jsonObject.getKeys(), "keys array must stay unchanged");
        assertArrayEquals(beforeItems, jsonObject.getItems(), "items array must stay unchanged");
    }

    @Test
    @DisplayName("rehashMaps() transfers entries to jsonStore and a non‑null target map")
    void rehashMaps_WithTargetMap_TransfersToBoth() {
        // Prepare target map and inject it via reflection (field defined in JsonValue)
        Map<Object, Object> targetMap = new LinkedHashMap<>();
        setPrivateField(jsonObject, "target", targetMap);
        // Populate arrays
        Object[] keys = { "a", "b" };
        Object[] values = { 10, 20 };
        jsonObject.setKeys(keys);
        jsonObject.setItems(values);
        // Set a dummy hash to verify invalidation
        setPrivateField(jsonObject, "hash", 12345);
        jsonObject.rehashMaps();
        // Verify jsonStore
        Map<Object, Object> jsonStore = getPrivateField(jsonObject, "jsonStore");
        assertEquals(2, jsonStore.size());
        assertEquals(10, jsonStore.get("a"));
        assertEquals(20, jsonStore.get("b"));
        // Verify target map received the same entries
        assertEquals(2, targetMap.size());
        assertEquals(10, targetMap.get("a"));
        assertEquals(20, targetMap.get("b"));
        // Verify hash invalidated and arrays cleared
        assertNull(getPrivateField(jsonObject, "hash"));
        assertNull(jsonObject.getKeys());
        assertNull(jsonObject.getItems());
    }

    @Test
    @DisplayName("rehashMaps() works when target map is null")
    void rehashMaps_TargetNull_TransfersOnlyToJsonStore() {
        // Ensure target is null (default)
        setPrivateField(jsonObject, "target", null);
        Object[] keys = { "x", "y" };
        Object[] values = { "Xval", "Yval" };
        jsonObject.setKeys(keys);
        jsonObject.setItems(values);
        jsonObject.rehashMaps();
        Map<Object, Object> jsonStore = getPrivateField(jsonObject, "jsonStore");
        assertEquals(2, jsonStore.size());
        assertEquals("Xval", jsonStore.get("x"));
        assertEquals("Yval", jsonStore.get("y"));
        // No exception should be thrown and arrays cleared
        assertNull(jsonObject.getKeys());
        assertNull(jsonObject.getItems());
    }

    @Test
    @DisplayName("rehashMaps() duplicate keys keep the last value")
    void rehashMaps_DuplicateKeys_LastWins() {
        Object[] keys = { "dup", "dup" };
        Object[] values = { 1, 2 };
        jsonObject.setKeys(keys);
        jsonObject.setItems(values);
        jsonObject.rehashMaps();
        Map<Object, Object> jsonStore = getPrivateField(jsonObject, "jsonStore");
        assertEquals(1, jsonStore.size(), "Only one entry should remain");
        assertEquals(2, jsonStore.get("dup"), "Value from the second occurrence should win");
    }

    @Test
    @DisplayName("rehashMaps() stores null keys and null values correctly")
    void rehashMaps_NullKeyAndValue_StoredInMap() {
        Object[] keys = { null, "notNull" };
        Object[] values = { "valForNullKey", null };
        jsonObject.setKeys(keys);
        jsonObject.setItems(values);
        jsonObject.rehashMaps();
        Map<Object, Object> jsonStore = getPrivateField(jsonObject, "jsonStore");
        assertEquals(2, jsonStore.size());
        assertEquals("valForNullKey", jsonStore.get(null));
        assertNull(jsonStore.get("notNull"));
    }

    @Test
    @DisplayName("rehashMaps() always nulls the cached hash")
    void rehashMaps_HashInvalidation() {
        // Set a non‑null hash value
        setPrivateField(jsonObject, "hash", 999);
        // Provide minimal arrays so the method proceeds
        jsonObject.setKeys(new Object[] { "k" });
        jsonObject.setItems(new Object[] { "v" });
        jsonObject.rehashMaps();
        assertNull(getPrivateField(jsonObject, "hash"), "hash must be cleared after rehash");
    }

    @Test
    @DisplayName("rehashMaps() throws ArrayIndexOutOfBoundsException when keys longer than items")
    void rehashMaps_KeysLongerThanItems_Throws() {
        Object[] keys = { "k1", "k2", "k3" };
        // shorter
        Object[] items = { "v1", "v2" };
        jsonObject.setKeys(keys);
        jsonObject.setItems(items);
        Executable call = jsonObject::rehashMaps;
        assertThrows(ArrayIndexOutOfBoundsException.class, call, "Expected ArrayIndexOutOfBoundsException due to mismatched lengths");
    }

    @Test
    @DisplayName("rehashMaps() ignores extra items when items array is longer")
    void rehashMaps_ItemsLongerThanKeys_IgnoresExtra() {
        Object[] keys = { "onlyKey" };
        // longer
        Object[] items = { "value", "extra" };
        jsonObject.setKeys(keys);
        jsonObject.setItems(items);
        jsonObject.rehashMaps();
        Map<Object, Object> jsonStore = getPrivateField(jsonObject, "jsonStore");
        assertEquals(1, jsonStore.size());
        assertEquals("value", jsonStore.get("onlyKey"));
        // No exception should be thrown and extra item is simply ignored
    }

    @Test
    @DisplayName("rehashMaps() throws ClassCastException when target is not a Map")
    void rehashMaps_NonMapTarget_ThrowsClassCastException() {
        // Inject a non‑Map object as target
        setPrivateField(jsonObject, "target", "I am not a map");
        jsonObject.setKeys(new Object[] { "k" });
        jsonObject.setItems(new Object[] { "v" });
        Executable call = jsonObject::rehashMaps;
        assertThrows(ClassCastException.class, call, "Casting a non‑Map target should result in ClassCastException");
    }

    @Test
    @DisplayName("rehashMaps() propagates UnsupportedOperationException from an unmodifiable target map")
    void rehashMaps_UnmodifiableTarget_ThrowsUnsupportedOperationException() {
        Map<Object, Object> modifiable = new LinkedHashMap<>();
        Map<Object, Object> unmodifiable = Collections.unmodifiableMap(modifiable);
        setPrivateField(jsonObject, "target", unmodifiable);
        jsonObject.setKeys(new Object[] { "k" });
        jsonObject.setItems(new Object[] { "v" });
        Executable call = jsonObject::rehashMaps;
        assertThrows(UnsupportedOperationException.class, call, "Putting into an unmodifiable map should throw UnsupportedOperationException");
    }
}