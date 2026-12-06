package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

public class JsonObject_containsValue_21_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // --------------------------------------------------------------------
        // 1) When the internal 'items' array is present, containsValue should
        //    search that array and ignore the jsonStore.
        // --------------------------------------------------------------------
        JsonObject obj = new JsonObject();

        // Use reflection to inject a non‑null items array.
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] { "alpha", 42, null };
        itemsField.set(obj, items);

        // Verify that values present in the items array are found.
        assertTrue("Should find string value in items array", obj.containsValue("alpha"));
        assertTrue("Should find integer value in items array", obj.containsValue(42));
        assertTrue("Should find null value in items array", obj.containsValue(null));

        // Verify that a value not present in the items array is reported as absent.
        assertFalse("Should not find missing value in items array", obj.containsValue("beta"));

        // --------------------------------------------------------------------
        // 2) When the internal 'items' array is null, containsValue should delegate
        //    to the jsonStore's containsValue method.
        // --------------------------------------------------------------------
        // Set items to null to force delegation.
        itemsField.set(obj, null);

        // Mock a Map to act as jsonStore.
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockStore = Mockito.mock(Map.class);
        // Define behavior for the mock.
        Mockito.when(mockStore.containsValue("delegated")).thenReturn(true);
        Mockito.when(mockStore.containsValue("absent")).thenReturn(false);

        // Inject the mock into the JsonObject.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(obj, mockStore);

        // Verify delegation works as expected.
        assertTrue("Should delegate to jsonStore and find value", obj.containsValue("delegated"));
        assertFalse("Should delegate to jsonStore and not find value", obj.containsValue("absent"));

        // Verify that the mock's method was actually called.
        Mockito.verify(mockStore).containsValue("delegated");
        Mockito.verify(mockStore).containsValue("absent");
    }
}
