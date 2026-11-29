package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

public class JsonObject_get_24_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // -----------------------------------------------------------------
        // Scenario 1: keys/items arrays are present – matching key returns value
        // -----------------------------------------------------------------
        // Use reflection to set the private fields 'keys' and 'items'
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        keysField.setAccessible(true);
        itemsField.setAccessible(true);

        Object[] keys = new Object[] { "first", "second", "third" };
        Object[] items = new Object[] { 10, 20, 30 };
        keysField.set(jsonObject, keys);
        itemsField.set(jsonObject, items);

        // Matching key
        assertEquals(20, jsonObject.get("second"));
        // Non‑matching key should return null (still within the keys/items path)
        assertNull(jsonObject.get("fourth"));

        // -----------------------------------------------------------------
        // Scenario 2: keys/items are null – delegate to jsonStore
        // -----------------------------------------------------------------
        // Null out the keys/items arrays
        keysField.set(jsonObject, null);
        itemsField.set(jsonObject, null);

        // Mock a Map to act as jsonStore
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockStore = Mockito.mock(Map.class);
        Mockito.when(mockStore.get("alpha")).thenReturn("beta");
        Mockito.when(mockStore.get("missing")).thenReturn(null);

        // Inject the mock into the private 'jsonStore' field
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, mockStore);

        // Delegated lookup – present key
        assertEquals("beta", jsonObject.get("alpha"));
        // Delegated lookup – absent key
        assertNull(jsonObject.get("missing"));

        // Verify that the mock was actually consulted
        Mockito.verify(mockStore).get("alpha");
        Mockito.verify(mockStore).get("missing");
    }
}
