package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collections;

public class JsonObject_isArray_4_SBTest {

    @Test
    public void testIsArray() throws Exception {
        // 1. target is an actual array instance -> should be true
        JsonObject joArrayTarget = new JsonObject();
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(joArrayTarget, new String[]{"one", "two"});
        assertTrue("isArray() should return true when target is an array instance", joArrayTarget.isArray());

        // 2. target is null, but type is an array class -> should be true
        JsonObject joArrayType = new JsonObject();
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(joArrayType, int[].class);
        assertTrue("isArray() should return true when type is an array class", joArrayType.isArray());

        // 3. target is null, items non‑null and keys null -> should be true (treated as array)
        JsonObject joItemsOnly = new JsonObject();
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(joItemsOnly, Collections.singletonList("element"));
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(joItemsOnly, null);
        assertTrue("isArray() should return true when items is non‑null and keys is null", joItemsOnly.isArray());

        // 4. No information indicating an array -> should be false
        JsonObject joNeither = new JsonObject();
        assertFalse("isArray() should return false when no array indicators are present", joNeither.isArray());
    }
}
