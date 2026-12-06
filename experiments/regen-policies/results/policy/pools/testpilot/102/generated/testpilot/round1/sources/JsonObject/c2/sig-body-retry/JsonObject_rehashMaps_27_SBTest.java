package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_27_SBTest {

    @Test
    public void testRehashMaps() throws Exception {
        // ---------- Scenario 1: normal rehash ----------
        // Create a JsonObject instance (default constructor may be package‑private)
        JsonObject jo = (JsonObject) JsonObject.class.getDeclaredConstructor().newInstance();

        // Prepare internal state
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        Field hashField = JsonObject.class.getDeclaredField("hash");

        keysField.setAccessible(true);
        itemsField.setAccessible(true);
        jsonStoreField.setAccessible(true);
        hashField.setAccessible(true);

        Object[] keys = new Object[]{"alpha", "beta"};
        Object[] items = new Object[]{42, 84};

        keysField.set(jo, keys);
        itemsField.set(jo, items);
        Map<Object, Object> jsonStore = new HashMap<>();
        jsonStoreField.set(jo, jsonStore);
        hashField.set(jo, 12345); // arbitrary non‑null value

        // Invoke the method under test
        jo.rehashMaps();

        // Verify that entries have been transferred to the jsonStore
        assertEquals(2, jsonStore.size());
        assertEquals(42, jsonStore.get("alpha"));
        assertEquals(84, jsonStore.get("beta"));

        // The auxiliary arrays and cached hash must be cleared
        assertNull(keysField.get(jo));
        assertNull(itemsField.get(jo));
        assertNull(hashField.get(jo));

        // ---------- Scenario 2: early‑return when keys/items are null ----------
        JsonObject emptyJo = (JsonObject) JsonObject.class.getDeclaredConstructor().newInstance();

        // Ensure keys and items are null (the default state)
        keysField.set(emptyJo, null);
        itemsField.set(emptyJo, null);
        Map<Object, Object> emptyStore = new HashMap<>();
        jsonStoreField.set(emptyJo, emptyStore);
        hashField.set(emptyJo, 999); // set a dummy hash to see that it stays unchanged

        // Call rehashMaps – should simply return without touching anything
        emptyJo.rehashMaps();

        // No entries should have been added and hash should remain unchanged
        assertTrue(emptyStore.isEmpty());
        assertEquals(999, hashField.get(emptyJo));
    }
}
