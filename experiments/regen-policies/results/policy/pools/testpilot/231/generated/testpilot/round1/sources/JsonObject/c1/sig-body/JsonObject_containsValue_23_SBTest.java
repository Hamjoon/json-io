package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Map;

public class JsonObject_containsValue_23_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // ---------- 1. items array branch ----------
        JsonObject obj = new JsonObject();                     // default ctor assumed to exist
        // inject a non‑null items array via reflection
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] { "alpha", 42, null };
        itemsField.set(obj, items);

        // values that are present in the items array
        assertTrue("Should find string value in items array", obj.containsValue("alpha"));
        assertTrue("Should find integer value in items array", obj.containsValue(42));
        assertTrue("Should find null value in items array", obj.containsValue(null));

        // value that is NOT present in the items array
        assertFalse("Should not find absent value in items array", obj.containsValue("beta"));

        // ---------- 2. jsonStore delegate branch ----------
        // make items null again
        itemsField.set(obj, null);

        // mock the backing jsonStore (a Map) and program its behaviour
        @SuppressWarnings("unchecked")
        Map<String, Object> mockStore = Mockito.mock(Map.class);
        Mockito.when(mockStore.containsValue("exists")).thenReturn(true);
        Mockito.when(mockStore.containsValue("missing")).thenReturn(false);

        // inject the mock into the JsonObject
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(obj, mockStore);

        // now containsValue should delegate to the mock store
        assertTrue("Should delegate to jsonStore and return true", obj.containsValue("exists"));
        assertFalse("Should delegate to jsonStore and return false", obj.containsValue("missing"));
    }
}
