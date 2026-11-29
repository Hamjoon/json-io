package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class JsonObject_equals_14_SBTest {

    @Test
    public void testEquals() throws Exception {
        // Create two JsonObject instances
        JsonObject obj1 = new JsonObject();
        JsonObject obj2 = new JsonObject();

        // Prepare identical internal state
        Object[] items = new Object[] { "alpha", 42 };
        String[] keys = new String[] { "k1", "k2" };
        Map<String, Object> store = new HashMap<>();
        store.put("extra", "value");

        // Use reflection to inject the internal fields
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(obj1, items.clone());          // clone to ensure different array instances
        itemsField.set(obj2, items.clone());

        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(obj1, keys.clone());
        keysField.set(obj2, keys.clone());

        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(obj1, new HashMap<>(store));
        storeField.set(obj2, new HashMap<>(store));

        // Equality should hold when all three components are equal
        assertTrue("Objects with identical internal state must be equal", obj1.equals(obj2));
        assertTrue("Symmetric equality must hold", obj2.equals(obj1));

        // Changing the 'items' array should break equality
        Object[] differentItems = new Object[] { "alpha", 99 };
        itemsField.set(obj2, differentItems);
        assertFalse("Objects with different 'items' must not be equal", obj1.equals(obj2));

        // Restore items and change the 'keys' array
        itemsField.set(obj2, items.clone());
        String[] differentKeys = new String[] { "k1", "different" };
        keysField.set(obj2, differentKeys);
        assertFalse("Objects with different 'keys' must not be equal", obj1.equals(obj2));

        // Restore keys and change the jsonStore map
        keysField.set(obj2, keys.clone());
        Map<String, Object> differentStore = new HashMap<>(store);
        differentStore.put("extra", "other");
        storeField.set(obj2, differentStore);
        assertFalse("Objects with different jsonStore must not be equal", obj1.equals(obj2));

        // Comparison with a non‑JsonObject should be false
        assertFalse("JsonObject must not be equal to an unrelated type", obj1.equals("some string"));
    }
}
