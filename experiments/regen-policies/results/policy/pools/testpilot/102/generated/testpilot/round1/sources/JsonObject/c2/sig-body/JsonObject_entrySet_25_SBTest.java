package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

public class JsonObject_entrySet_25_SBTest {

    @Test
    public void testEntrySet() throws Exception {
        // ---------- Scenario 1: keys/items are present ----------
        JsonObject jsonObject = new JsonObject();

        // Use reflection to inject keys and items arrays
        Object[] keys = new Object[] { "first", "second" };
        Object[] items = new Object[] { 100, 200 };

        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jsonObject, keys);

        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, items);

        // Ensure jsonStore is null so the first branch is taken
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        jsonStoreField.set(jsonObject, null);

        // Call entrySet()
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();

        // Verify size and content
        assertEquals("Entry set should contain two entries", 2, entrySet.size());

        Map<Object, Object> asMap = new LinkedHashMap<>();
        for (Map.Entry<Object, Object> e : entrySet) {
            asMap.put(e.getKey(), e.getValue());
        }
        assertEquals(100, asMap.get("first"));
        assertEquals(200, asMap.get("second"));

        // Modify a value via the entry and verify the underlying items array changes
        Map.Entry<Object, Object> firstEntry = null;
        for (Map.Entry<Object, Object> e : entrySet) {
            if ("first".equals(e.getKey())) {
                firstEntry = e;
                break;
            }
        }
        assertNotNull("First entry must be present", firstEntry);
        Object oldValue = firstEntry.setValue(999);
        assertEquals("Old value should be the original one", 100, oldValue);

        // Verify the items array was updated
        Object[] itemsAfter = (Object[]) itemsField.get(jsonObject);
        assertEquals("Underlying items array should reflect the new value", 999, itemsAfter[0]);

        // Verify the entry set now reflects the updated value
        boolean foundUpdated = false;
        for (Map.Entry<Object, Object> e : jsonObject.entrySet()) {
            if ("first".equals(e.getKey()) && Integer.valueOf(999).equals(e.getValue())) {
                foundUpdated = true;
                break;
            }
        }
        assertTrue("Entry set should contain the updated value", foundUpdated);

        // ---------- Scenario 2: keys/items are null, delegate to jsonStore ----------
        // Reset keys and items to null
        keysField.set(jsonObject, null);
        itemsField.set(jsonObject, null);

        // Prepare a mock jsonStore
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockStore = (Map<Object, Object>) Mockito.mock(Map.class);
        Set<Map.Entry<Object, Object>> mockEntrySet = new LinkedHashSet<>();
        mockEntrySet.add(new AbstractMap.SimpleEntry<>("mockKey", "mockValue"));
        Mockito.when(mockStore.entrySet()).thenReturn(mockEntrySet);

        // Inject the mock store
        jsonStoreField.set(jsonObject, mockStore);

        // Call entrySet() again – should delegate to mockStore
        Set<Map.Entry<Object, Object>> delegatedSet = jsonObject.entrySet();
        assertSame("When keys/items are null, entrySet should delegate to jsonStore.entrySet()", mockEntrySet, delegatedSet);
    }
}
