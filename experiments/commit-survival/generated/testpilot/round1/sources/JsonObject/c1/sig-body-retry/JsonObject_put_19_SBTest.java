package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code JsonObject#put(Object, Object)} method.
 */
public class JsonObject_put_19_SBTest {

    @Test
    public void testPut() throws Exception {
        // --------------------------------------------------------------------
        // Basic put – returns previous value (null) and stores the entry.
        // --------------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();

        // Force a non‑null hash so we can verify that the method clears it.
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        // The 'hash' field is of type Integer, so set an Integer value.
        hashField.set(jsonObject, Integer.valueOf(1));

        // First insertion – no previous value.
        Object previous = jsonObject.put("firstKey", "firstValue");
        assertNull("First insertion should return null", previous);

        // Verify that the internal map now contains the entry.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> store = (Map<Object, Object>) storeField.get(jsonObject);
        assertEquals("Stored value must match the one put", "firstValue", store.get("firstKey"));

        // The hash field must have been cleared.
        assertNull("hash must be cleared after put", hashField.get(jsonObject));

        // --------------------------------------------------------------------
        // Special handling – when both KEYS and ITEMS are present the object
        // becomes a map (isMap == true).
        // --------------------------------------------------------------------
        // Retrieve the constant field values (they are private static final).
        Field keysField = JsonObject.class.getDeclaredField("KEYS");
        keysField.setAccessible(true);
        String KEYS = (String) keysField.get(null);

        Field itemsField = JsonObject.class.getDeclaredField("ITEMS");
        itemsField.setAccessible(true);
        String ITEMS = (String) itemsField.get(null);

        // Reset hash to a non‑null value before each put to ensure it is cleared.
        hashField.set(jsonObject, Integer.valueOf(2));

        // Insert KEYS first – isMap should still be false.
        jsonObject.put(KEYS, "someKeys");
        Field isMapField = JsonObject.class.getDeclaredField("isMap");
        isMapField.setAccessible(true);
        assertFalse("isMap must be false after only KEYS is present", (Boolean) isMapField.get(jsonObject));
        assertNull("hash must be cleared after putting KEYS", hashField.get(jsonObject));

        // Reset hash again.
        hashField.set(jsonObject, Integer.valueOf(3));

        // Insert ITEMS – now both KEYS and ITEMS are present, isMap must become true.
        jsonObject.put(ITEMS, "someItems");
        assertTrue("isMap must become true when both KEYS and ITEMS are present", (Boolean) isMapField.get(jsonObject));
        assertNull("hash must be cleared after putting ITEMS", hashField.get(jsonObject));
    }
}
