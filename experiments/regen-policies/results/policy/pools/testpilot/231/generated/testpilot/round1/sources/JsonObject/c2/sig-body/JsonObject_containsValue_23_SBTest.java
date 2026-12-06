package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonStore;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class JsonObject_containsValue_23_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // ----- Scenario 1: items array is present -----
        JsonObject obj = new JsonObject();                     // default ctor
        // inject a non‑null items array via reflection
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] { "alpha", 42, null };
        itemsField.set(obj, items);

        // positive matches
        assertTrue("Should find existing String value", obj.containsValue("alpha"));
        assertTrue("Should find existing Integer value", obj.containsValue(42));
        assertTrue("Should find existing null value", obj.containsValue(null));

        // negative match
        assertFalse("Should not find absent value", obj.containsValue("beta"));

        // ----- Scenario 2: items is null, delegate to jsonStore -----
        // make items null again
        itemsField.set(obj, null);

        // create a mock JsonStore and program its behaviour
        JsonStore mockStore = Mockito.mock(JsonStore.class);
        Mockito.when(mockStore.containsValue("delegated")).thenReturn(true);
        Mockito.when(mockStore.containsValue("missing")).thenReturn(false);

        // inject the mock into the JsonObject
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(obj, mockStore);

        // verify delegation works
        assertTrue("Delegated store should report true for 'delegated'",
                obj.containsValue("delegated"));
        assertFalse("Delegated store should report false for 'missing'",
                obj.containsValue("missing"));
    }
}
