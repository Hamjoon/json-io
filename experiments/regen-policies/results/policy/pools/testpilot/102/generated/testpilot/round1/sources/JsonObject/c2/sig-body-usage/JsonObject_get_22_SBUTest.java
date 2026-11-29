package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonObject#get(Object)} method.
 *
 * The test covers both code paths:
 *   1. When the internal {@code keys} and {@code items} arrays are populated.
 *   2. When those arrays are {@code null} and the call is delegated to {@code jsonStore}.
 */
public class JsonObject_get_22_SBUTest {

    @Test
    public void testGet() throws Exception {
        // --------------------------------------------------------------------
        // 1. Test the keys/items array lookup path
        // --------------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();

        // Use reflection to inject the private fields 'keys' and 'items'
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        keysField.setAccessible(true);
        itemsField.setAccessible(true);

        Object[] keys = new Object[] { "alpha", "beta", "gamma" };
        Object[] items = new Object[] { 10, 20, 30 };
        keysField.set(jsonObject, keys);
        itemsField.set(jsonObject, items);

        // Positive look‑up – key exists
        assertEquals("Value for key 'beta' should be 20", 20, jsonObject.get("beta"));
        // Negative look‑up – key does not exist
        assertNull("Value for unknown key should be null", jsonObject.get("delta"));

        // --------------------------------------------------------------------
        // 2. Test the delegation to jsonStore when keys/items are null
        // --------------------------------------------------------------------
        // Clear the keys/items so the method will fall back to jsonStore
        keysField.set(jsonObject, null);
        itemsField.set(jsonObject, null);

        // Prepare a backing map and inject it into the private 'jsonStore' field
        Map<Object, Object> backingMap = new HashMap<>();
        backingMap.put("one", "first");
        backingMap.put(2, "second");
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, backingMap);

        // Look‑ups should now be delegated to the map
        assertEquals("Map‑backed value for key 'one' should be 'first'", "first", jsonObject.get("one"));
        assertEquals("Map‑backed value for key 2 should be 'second'", "second", jsonObject.get(2));
        assertNull("Missing key should still return null", jsonObject.get("missing"));
    }
}
