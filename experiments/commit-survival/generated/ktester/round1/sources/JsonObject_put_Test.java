package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@org.junit.jupiter.api.extension.ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class JsonObject_put_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        jsonObject = null;
    }

    /**
     * Helper to read the private {@code hash} field via reflection.
     */
    private Integer getInternalHash(JsonObject obj) throws Exception {
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        return (Integer) hashField.get(obj);
    }

    /**
     * Helper to set the private {@code hash} field via reflection.
     */
    private void setInternalHash(JsonObject obj, Integer value) throws Exception {
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(obj, value);
    }

    /**
     * Verify that {@code put} returns the previous value associated with the key,
     * stores the new value and that the internal map reflects the change.
     */
    @Test
    void testPutReturnsPreviousValueAndUpdatesMap() {
        // first insertion – no previous value
        Object previous = jsonObject.put("alpha", 1);
        assertNull(previous, "First put should return null because there was no previous mapping");
        // second insertion with same key – should return the old value (1)
        previous = jsonObject.put("alpha", 2);
        assertEquals(1, previous, "Second put should return the previous value (1)");
        // verify that the map now contains the new value
        assertEquals(2, jsonObject.get("alpha"));
        assertEquals(1, jsonObject.size(), "Map size should be 1 after overwriting the same key");
    }

    /**
     * Verify that the {@code isMap} flag becomes {@code true} when both
     * the special keys {@code "items"} and {@code "keys"} are present,
     * regardless of insertion order.
     */
    @Test
    void testIsMapFlagSetWhenItemsAndKeysBothPresent() {
        // initially the object is not a map
        assertFalse(jsonObject.isMap(), "New JsonObject should not be a map");
        // put "items" first, then "keys"
        jsonObject.put("items", new Object[] { "a", "b" });
        assertFalse(jsonObject.isMap(), "Only 'items' present – still not a map");
        jsonObject.put("keys", new Object[] { "x", "y" });
        assertTrue(jsonObject.isMap(), "'items' and 'keys' present – should be a map");
        // reset for reverse order
        jsonObject = new JsonObject();
        jsonObject.put("keys", new Object[] { "x", "y" });
        assertFalse(jsonObject.isMap(), "Only 'keys' present – still not a map");
        jsonObject.put("items", new Object[] { "a", "b" });
        assertTrue(jsonObject.isMap(), "'keys' and 'items' present – should be a map");
    }

    /**
     * Verify that the cached hash value is cleared after a {@code put}
     * operation, causing {@code hashCode()} to change.
     */
    @Test
    void testHashCodeChangesAfterPut() {
        // compute initial hash – should be based on empty map
        int hashBefore = jsonObject.hashCode();
        // modify the map
        jsonObject.put("one", 1);
        int hashAfterFirstPut = jsonObject.hashCode();
        assertNotEquals(hashBefore, hashAfterFirstPut, "Hash should change after first put");
        // another modification – hash should change again
        jsonObject.put("two", 2);
        int hashAfterSecondPut = jsonObject.hashCode();
        assertNotEquals(hashAfterFirstPut, hashAfterSecondPut, "Hash should change after second put");
    }

    /**
     * Verify that inserting unrelated keys does not set the {@code isMap}
     * flag.
     */
    @Test
    void testIsMapRemainsFalseForOtherKeys() {
        jsonObject.put("name", "Batman");
        jsonObject.put("age", 30);
        assertFalse(jsonObject.isMap(), "JsonObject should still report not a map when only regular keys are present");
    }

    @Test
    void put_KeyIsItemsAndKeysAlreadyPresent_SetsIsMapTrue()throws Exception {
        // pre‑populate with KEYS entry
        jsonObject.put(JsonValue.KEYS, "valueForKeys");
        // put ITEMS – should trigger isMap flag
        Object returned = jsonObject.put(JsonValue.ITEMS, "valueForItems");
        assertNull(returned, "No previous mapping for 'items', so put should return null");
        assertTrue(jsonObject.isMap(), "isMap must be true after both keys are present");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
    }

    @Test
    void put_KeyIsKeysAndItemsAlreadyPresent_SetsIsMapTrue()throws Exception {
        // pre‑populate with ITEMS entry
        jsonObject.put(JsonValue.ITEMS, "valueForItems");
        // put KEYS – should trigger isMap flag
        Object returned = jsonObject.put(JsonValue.KEYS, "valueForKeys");
        assertNull(returned, "No previous mapping for 'keys', so put should return null");
        assertTrue(jsonObject.isMap(), "isMap must be true after both keys are present");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
    }

    @Test
    void put_KeyIsItemsButKeysNotPresent_IsMapStaysFalse()throws Exception {
        Object returned = jsonObject.put(JsonValue.ITEMS, "firstValue");
        assertNull(returned, "First insertion of 'items' should return null");
        assertFalse(jsonObject.isMap(), "isMap must remain false when KEYS is absent");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
    }

    @Test
    void put_KeyIsKeysButItemsNotPresent_IsMapStaysFalse()throws Exception {
        Object returned = jsonObject.put(JsonValue.KEYS, "secondValue");
        assertNull(returned, "First insertion of 'keys' should return null");
        assertFalse(jsonObject.isMap(), "isMap must remain false when ITEMS is absent");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
    }

    @Test
    void put_UnrelatedKey_NoFlagChange()throws Exception {
        boolean before = jsonObject.isMap();
        Object returned = jsonObject.put("randomKey", "randomValue");
        assertNull(returned, "No previous mapping, should return null");
        assertEquals(before, jsonObject.isMap(), "isMap flag must stay unchanged for unrelated keys");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
    }

    @Test
    void put_ReplaceExistingMapping_ReturnsPreviousValue()throws Exception {
        jsonObject.put("existingKey", "oldValue");
        Object returned = jsonObject.put("existingKey", "newValue");
        assertEquals("oldValue", returned, "put should return the previous value");
        assertFalse(jsonObject.isMap(), "isMap unchanged (still false) for unrelated key");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
    }

    @Test
    void put_NullKey_AllowedNoFlagChange()throws Exception {
        boolean before = jsonObject.isMap();
        Object returned = jsonObject.put(null, "someValue");
        assertNull(returned, "First insertion with null key should return null");
        assertEquals(before, jsonObject.isMap(), "isMap must stay unchanged (false) when inserting null key");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
        assertEquals("someValue", jsonObject.get(null), "Value should be stored under null key");
    }

    @Test
    void put_NullValue_StoresNullNoFlagChange()throws Exception {
        boolean before = jsonObject.isMap();
        Object returned = jsonObject.put("anyKey", null);
        assertNull(returned, "First insertion with null value should return null");
        assertEquals(before, jsonObject.isMap(), "isMap must stay unchanged (false) when inserting null value");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
        assertTrue(jsonObject.containsKey("anyKey"));
        assertNull(jsonObject.get("anyKey"), "Stored value should be null");
    }

    @Test
    void put_ReplaceExistingMappingForKeyItems_ReturnsPreviousAndKeepsIsMapTrue()throws Exception {
        // set up both keys so isMap is true
        jsonObject.put(JsonValue.ITEMS, "oldItemsValue");
        jsonObject.put(JsonValue.KEYS, "someKeysValue");
        assertTrue(jsonObject.isMap(), "Pre‑condition: isMap must be true");
        // replace the ITEMS entry
        Object returned = jsonObject.put(JsonValue.ITEMS, "newItemsValue");
        assertEquals("oldItemsValue", returned, "Should return previous value for 'items'");
        assertTrue(jsonObject.isMap(), "isMap must stay true after replacing ITEMS");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
        assertEquals("newItemsValue", jsonObject.get(JsonValue.ITEMS));
    }

    @Test
    void put_UnrelatedKeyAfterIsMapAlreadyTrue_FlagStaysTrue()throws Exception {
        // establish isMap = true
        jsonObject.put(JsonValue.ITEMS, "itemsVal");
        jsonObject.put(JsonValue.KEYS, "keysVal");
        assertTrue(jsonObject.isMap(), "Pre‑condition: isMap must be true");
        Object returned = jsonObject.put("extraKey", "extraValue");
        assertNull(returned, "New unrelated key should return null");
        assertTrue(jsonObject.isMap(), "isMap must remain true after adding unrelated key");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
        assertEquals("extraValue", jsonObject.get("extraKey"));
    }

    @Test
    void put_HashResetAfterPreviousNonNullHash() throws Exception {
        // manually set a non‑null hash
        setInternalHash(jsonObject, 123);
        assertNotNull(getInternalHash(jsonObject), "Setup: hash should be non‑null before put");
        Object returned = jsonObject.put("randomKey", "randomValue");
        assertNull(returned, "First insertion should return null");
        assertNull(getInternalHash(jsonObject), "hash must be cleared (null) after put");
        assertFalse(jsonObject.isMap(), "isMap unchanged (remains false)");
    }

    @Test
    void put_BothItemsAndKeysPresent_AddThirdKeyDoesNotAffectIsMap()throws Exception {
        // establish both special keys
        jsonObject.put(JsonValue.ITEMS, "itemsVal");
        jsonObject.put(JsonValue.KEYS, "keysVal");
        assertTrue(jsonObject.isMap(), "Pre‑condition: isMap must be true");
        Object returned = jsonObject.put("thirdKey", "thirdValue");
        assertNull(returned, "New third key should return null");
        assertTrue(jsonObject.isMap(), "isMap must stay true after adding third key");
        assertNull(getInternalHash(jsonObject), "hash field should be cleared (null)");
        assertEquals("thirdValue", jsonObject.get("thirdKey"));
    }
}