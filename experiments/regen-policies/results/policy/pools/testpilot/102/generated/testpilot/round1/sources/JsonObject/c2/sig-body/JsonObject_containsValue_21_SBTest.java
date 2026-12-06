package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_containsValue_21_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // Create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // -------------------------------------------------
        // 1) Verify the direct items[] handling (items != null)
        // -------------------------------------------------
        // Use reflection to inject a non‑null items array
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] {"foo", 42, null};
        itemsField.set(jsonObject, items);

        // Values that are present in the items array
        assertTrue(jsonObject.containsValue("foo"));
        assertTrue(jsonObject.containsValue(42));
        assertTrue(jsonObject.containsValue(null));

        // A value that is not present
        assertFalse(jsonObject.containsValue("bar"));

        // -------------------------------------------------
        // 2) Verify delegation to jsonStore when items == null
        // -------------------------------------------------
        // Set items back to null to force delegation
        itemsField.set(jsonObject, null);

        // Mock the jsonStore (it is a Map‑like object with containsValue)
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockStore = Mockito.mock(Map.class);
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, mockStore);

        // Define mock behaviour
        Mockito.when(mockStore.containsValue("delegated")).thenReturn(true);
        Mockito.when(mockStore.containsValue("absent")).thenReturn(false);

        // Verify that delegation works as expected
        assertTrue(jsonObject.containsValue("delegated"));
        assertFalse(jsonObject.containsValue("absent"));

        // Ensure the mock was actually consulted
        Mockito.verify(mockStore).containsValue("delegated");
        Mockito.verify(mockStore).containsValue("absent");
    }
}
