package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class JsonObject_isArray_4_SBTest {

    @Test
    public void testIsArray() throws Exception {
        // -------------------------------------------------
        // 1. target == null, items != null, keys == null  -> true
        // -------------------------------------------------
        JsonObject joItems = new JsonObject();
        setPrivateField(joItems, "target", null);
        setPrivateField(joItems, "type", null);
        ArrayList<Object> items = new ArrayList<>();
        items.add("element");
        setPrivateField(joItems, "items", items);
        setPrivateField(joItems, "keys", null);
        assertTrue("isArray() should be true when items list is present and keys are null", joItems.isArray());

        // -------------------------------------------------
        // 2. target == null, type is an array class      -> true
        // -------------------------------------------------
        JsonObject joTypeArray = new JsonObject();
        setPrivateField(joTypeArray, "target", null);
        setPrivateField(joTypeArray, "type", int[].class);
        setPrivateField(joTypeArray, "items", null);
        setPrivateField(joTypeArray, "keys", null);
        assertTrue("isArray() should be true when type is an array class", joTypeArray.isArray());

        // -------------------------------------------------
        // 3. target is an actual array instance          -> true
        // -------------------------------------------------
        JsonObject joActualArray = new JsonObject();
        setPrivateField(joActualArray, "target", new String[]{"a", "b"});
        assertTrue("isArray() should be true when target is an array instance", joActualArray.isArray());

        // -------------------------------------------------
        // 4. target is a non‑array object                -> false
        // -------------------------------------------------
        JsonObject joNotArray = new JsonObject();
        setPrivateField(joNotArray, "target", new Object());
        assertFalse("isArray() should be false when target is not an array", joNotArray.isArray());
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object instance, String fieldName, Object value) throws Exception {
        Field f = instance.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(instance, value);
    }
}
