package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_get_22_SBUTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1) Normal Map‑backed behaviour (jsonStore is used)
        // -----------------------------------------------------------------
        JsonObject mapBacked = new JsonObject();
        mapBacked.put("alpha", "first");
        mapBacked.put("beta", 42);

        // existing keys
        assertEquals("first", mapBacked.get("alpha"));
        assertEquals(42, mapBacked.get("beta"));

        // missing key – should return null
        assertNull(mapBacked.get("gamma"));

        // -----------------------------------------------------------------
        // 2) Keys/Items array branch – simulate internal state
        // -----------------------------------------------------------------
        JsonObject arrayBacked = new JsonObject();

        // Force the internal representation to use keys/items arrays.
        // The fields are package‑private in the real library, but we use reflection
        // to be safe regardless of their visibility.
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");

        keysField.setAccessible(true);
        itemsField.setAccessible(true);
        storeField.setAccessible(true);

        // Populate the arrays
        Object[] keys = new Object[] { "one", "two", "three" };
        Object[] items = new Object[] { "uno", "dos", "tres" };
        keysField.set(arrayBacked, keys);
        itemsField.set(arrayBacked, items);

        // Ensure the delegate map is null so the method takes the first branch.
        storeField.set(arrayBacked, null);

        // Existing key – should be found in the keys array
        assertEquals("dos", arrayBacked.get("two"));

        // Non‑existent key – should return null (search finishes without match)
        assertNull(arrayBacked.get("four"));
    }
}
