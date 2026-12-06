package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#isArray()}.
 */
public class JsonObject_isArray_4_SBTest {

    @Test
    public void testIsArray() throws Exception {
        // Create a fresh JsonObject instance (default constructor is available in json‑io)
        JsonObject jo = new JsonObject();

        // -----------------------------------------------------------------
        // 1. target is a real Java array -> should be true
        // -----------------------------------------------------------------
        setField(jo, "target", new String[]{"one", "two"});
        assertTrue("When target is a Java array, isArray() must return true", jo.isArray());

        // Reset target for the next scenario
        setField(jo, "target", null);

        // -----------------------------------------------------------------
        // 2. target is null but type is an array class -> should be true
        // -----------------------------------------------------------------
        setField(jo, "type", String[].class);
        assertTrue("When target is null and type is an array class, isArray() must return true", jo.isArray());

        // Reset type for the next scenario
        setField(jo, "type", null);

        // -----------------------------------------------------------------
        // 3. target null, items non‑null and keys null -> should be true
        // -----------------------------------------------------------------
        List<Object> items = new ArrayList<>();
        items.add(1);
        items.add(2);
        setField(jo, "items", items);
        setField(jo, "keys", null);
        assertTrue("When items is non‑null and keys is null, isArray() must return true", jo.isArray());

        // -----------------------------------------------------------------
        // 4. target null, items null, keys null -> should be false
        // -----------------------------------------------------------------
        setField(jo, "items", null);
        setField(jo, "keys", null);
        assertFalse("When both items and keys are null, isArray() must return false", jo.isArray());

        // -----------------------------------------------------------------
        // 5. target null, items non‑null and keys non‑null -> should be false
        // -----------------------------------------------------------------
        setField(jo, "items", items);
        List<Object> keys = new ArrayList<>();
        keys.add("a");
        keys.add("b");
        setField(jo, "keys", keys);
        assertFalse("When both items and keys are non‑null, isArray() must return false", jo.isArray());
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = JsonObject.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
