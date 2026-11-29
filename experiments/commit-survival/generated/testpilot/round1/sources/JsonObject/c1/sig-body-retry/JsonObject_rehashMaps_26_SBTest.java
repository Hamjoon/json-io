package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_26_SBTest {

    @Test
    public void testRehashMaps() throws Exception {
        // ---------- Test the false branch (populate external target map) ----------
        JsonObject jsonFalse = new JsonObject();

        // Prepare keys and values
        Object[] keys = new Object[]{"alpha", "beta"};
        Object[] values = new Object[]{10, 20};

        // Create a target map and inject it into the JsonObject via reflection.
        // The field name may vary between library versions, so locate the first
        // Map‑typed field declared in JsonObject.
        Map<Object, Object> externalTarget = new HashMap<>();
        Field targetField = null;
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                targetField = f;
                break;
            }
        }
        assertNotNull("JsonObject should contain a Map field to hold the target", targetField);
        targetField.setAccessible(true);
        targetField.set(jsonFalse, externalTarget);

        // Invoke rehashMaps with useMapsLocal = false
        jsonFalse.rehashMaps(false, keys, values);

        // Verify that the external target map now contains the entries
        assertEquals("External target map should contain 2 entries", 2, externalTarget.size());
        assertEquals("Value for key 'alpha' should be 10", 10, externalTarget.get("alpha"));
        assertEquals("Value for key 'beta' should be 20", 20, externalTarget.get("beta"));

        // ---------- Test the true branch (move from internal arrays back to the JsonObject itself) ----------
        JsonObject jsonTrue = new JsonObject();

        // Obtain the internal constant keys used by JsonObject (KEYS and ITEMS)
        Field keysConstField = JsonObject.class.getDeclaredField("KEYS");
        keysConstField.setAccessible(true);
        Object KEYS_CONST = keysConstField.get(null);

        Field itemsConstField = JsonObject.class.getDeclaredField("ITEMS");
        itemsConstField.setAccessible(true);
        Object ITEMS_CONST = itemsConstField.get(null);

        // Store the arrays inside the JsonObject using the internal constants
        jsonTrue.put(KEYS_CONST, keys);
        jsonTrue.put(ITEMS_CONST, values);

        // Ensure the JsonObject currently does NOT contain the logical entries
        assertFalse("JsonObject should not yet contain key 'alpha'", jsonTrue.containsKey("alpha"));
        assertFalse("JsonObject should not yet contain key 'beta'", jsonTrue.containsKey("beta"));

        // Invoke rehashMaps with useMapsLocal = true
        jsonTrue.rehashMaps(true, null, null);

        // After rehash, the JsonObject itself should now contain the key/value pairs
        assertEquals("JsonObject should contain 2 entries after rehash", 2, jsonTrue.size());
        assertEquals("Value for key 'alpha' should be 10 after rehash", 10, jsonTrue.get("alpha"));
        assertEquals("Value for key 'beta' should be 20 after rehash", 20, jsonTrue.get("beta"));

        // The internal KEYS and ITEMS entries should have been removed
        assertFalse("JsonObject should no longer contain internal KEYS entry", jsonTrue.containsKey(KEYS_CONST));
        assertFalse("JsonObject should no longer contain internal ITEMS entry", jsonTrue.containsKey(ITEMS_CONST));
    }
}
