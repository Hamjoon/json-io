package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link JsonObject#containsKey(Object)} covering both the
 * internal {@code keys} array path and the delegation to {@code jsonStore}.
 */
public class JsonObject_containsKey_20_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify the keys‑array branch.
        // --------------------------------------------------------------------
        JsonObject obj = new JsonObject();

        // Inject a non‑null keys array via reflection.
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(obj, new Object[] { "alpha", "beta" });

        // Positive match – key is present in the keys array.
        assertTrue("Should find existing key in keys array", obj.containsKey("alpha"));

        // Negative match – key is not present in the keys array.
        assertFalse("Should not find missing key in keys array", obj.containsKey("gamma"));

        // --------------------------------------------------------------------
        // 2. Verify the jsonStore delegation branch.
        // --------------------------------------------------------------------
        // Remove the keys array so the method falls back to jsonStore.
        keysField.set(obj, null);

        // Create a mock Map to act as jsonStore.
        @SuppressWarnings("unchecked")
        Map<String, Object> mockStore = (Map<String, Object>) Mockito.mock(Map.class);
        Mockito.when(mockStore.containsKey("delta")).thenReturn(true);
        Mockito.when(mockStore.containsKey("epsilon")).thenReturn(false);

        // Inject the mock jsonStore via reflection.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(obj, mockStore);

        // Positive match – delegated to jsonStore.
        assertTrue("Should delegate to jsonStore and find key", obj.containsKey("delta"));

        // Negative match – delegated to jsonStore.
        assertFalse("Should delegate to jsonStore and not find key", obj.containsKey("epsilon"));

        // Verify that the mock was actually consulted.
        Mockito.verify(mockStore).containsKey("delta");
        Mockito.verify(mockStore).containsKey("epsilon");
    }
}
