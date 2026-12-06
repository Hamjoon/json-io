package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

public class JsonObject_get_24_SBTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1) JsonObject with populated keys/items arrays
        // -----------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();

        // set private fields 'keys' and 'items'
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jsonObject, new Object[]{"a", "b"});

        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, new Object[]{1, 2});

        // a matching key should return the corresponding item
        assertEquals("Should return first item for key \"a\"", 1, jsonObject.get("a"));
        // another matching key
        assertEquals("Should return second item for key \"b\"", 2, jsonObject.get("b"));
        // a non‑matching key should return null (jsonStore is ignored when keys/items are present)
        assertNull("Should return null for unknown key when keys/items are set", jsonObject.get("c"));

        // -----------------------------------------------------------------
        // 2) JsonObject without keys/items – delegate to jsonStore
        // -----------------------------------------------------------------
        // clear keys and items
        keysField.set(jsonObject, null);
        itemsField.set(jsonObject, null);

        // mock a Map to act as jsonStore
        @SuppressWarnings("unchecked")
        Map<String, String> mockStore = Mockito.mock(Map.class);
        Mockito.when(mockStore.get("c")).thenReturn("value");
        Mockito.when(mockStore.get("d")).thenReturn(null);

        // inject the mock into the private 'jsonStore' field
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, mockStore);

        // now get should delegate to jsonStore
        assertEquals("Should delegate to jsonStore and return mapped value", "value", jsonObject.get("c"));
        assertNull("Should delegate to jsonStore and return null for unmapped key", jsonObject.get("d"));
    }
}
