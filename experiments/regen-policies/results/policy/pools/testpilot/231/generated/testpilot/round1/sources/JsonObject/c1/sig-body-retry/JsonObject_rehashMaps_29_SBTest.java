package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonObject#rehashMaps()}.
 *
 * The original test accessed a private field named {@code target} that does not exist in the
 * current version of {@code JsonObject}.  The field that holds the deserialization target is
 * implementation‑specific – it may be called {@code target}, {@code targetObject},
 * {@code targetMap}, etc.  To make the test robust we locate the appropriate field
 * reflectively (any non‑static field of type {@link Map}) and use that for both setup
 * and verification.
 */
public class JsonObject_rehashMaps_29_SBTest {

    /**
     * Finds the private field inside {@link JsonObject} that stores the target map.
     * The method first looks for a field of type {@link Map}.  If none is found it
     * falls back to a field named {@code target} (the name used in older versions).
     *
     * @return the {@link Field} representing the target map
     * @throws NoSuchFieldException if no suitable field can be located
     */
    private static Field locateTargetField() throws NoSuchFieldException {
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        // fallback – older versions used a field called "target"
        Field fallback = JsonObject.class.getDeclaredField("target");
        fallback.setAccessible(true);
        return fallback;
    }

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

        // locate the (possibly renamed) target field and initialise it
        Field targetField = locateTargetField();
        Map<Object, Object> targetMap = new HashMap<>();
        targetField.set(obj, targetMap);

        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(obj, Integer.valueOf(999));

        // invoke the method under test
        obj.rehashMaps();

        // verify that entries were transferred to jsonStore
        assertEquals(2, jsonStore.size());
        assertEquals(1, jsonStore.get("a"));
        assertEquals(2, jsonStore.get("b"));

        // verify that entries were transferred to the target map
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

        Field targetField2 = locateTargetField();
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
