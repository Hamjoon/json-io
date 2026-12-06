package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#rehashMaps()}.
 */
public class JsonObject_rehashMaps_29_SBTest {

    @Test
    public void testRehashMaps() throws Exception {
        // -------------------------------------------------
        // Scenario 1: keys/items are present – they should be
        // moved into jsonStore and the target map, then cleared.
        // -------------------------------------------------
        JsonObject obj = new JsonObject();

        // set up private fields via reflection
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(obj, new Object[]{"a", "b"});

        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(obj, new Object[]{1, 2});

        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        Map<Object, Object> jsonStore = new HashMap<>();
        jsonStoreField.set(obj, jsonStore);

        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Map<Object, Object> targetMap = new HashMap<>();
        targetField.set(obj, targetMap);

        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(obj, Integer.valueOf(999));

        // invoke the method under test
        obj.rehashMaps();

        // verify that entries were transferred
        assertEquals(2, jsonStore.size());
        assertEquals(1, jsonStore.get("a"));
        assertEquals(2, jsonStore.get("b"));

        assertEquals(2, targetMap.size());
        assertEquals(1, targetMap.get("a"));
        assertEquals(2, targetMap.get("b"));

        // verify that the internal arrays were cleared
        assertNull(keysField.get(obj));
        assertNull(itemsField.get(obj));

        // verify that the cached hash was invalidated
        assertNull(hashField.get(obj));

        // -------------------------------------------------
        // Scenario 2: keys/items are null – method should return
        // without touching jsonStore, target or hash.
        // -------------------------------------------------
        JsonObject obj2 = new JsonObject();

        Field jsonStoreField2 = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField2.setAccessible(true);
        Map<Object, Object> jsonStore2 = new HashMap<>();
        jsonStoreField2.set(obj2, jsonStore2);

        Field targetField2 = JsonObject.class.getDeclaredField("target");
        targetField2.setAccessible(true);
        Map<Object, Object> targetMap2 = new HashMap<>();
        targetField2.set(obj2, targetMap2);

        Field hashField2 = JsonObject.class.getDeclaredField("hash");
        hashField2.setAccessible(true);
        hashField2.set(obj2, Integer.valueOf(555));

        // keys and items remain null (default state)

        obj2.rehashMaps();

        // ensure nothing changed
        assertTrue(jsonStore2.isEmpty());
        assertTrue(targetMap2.isEmpty());
        assertEquals(Integer.valueOf(555), hashField2.get(obj2));
    }
}
