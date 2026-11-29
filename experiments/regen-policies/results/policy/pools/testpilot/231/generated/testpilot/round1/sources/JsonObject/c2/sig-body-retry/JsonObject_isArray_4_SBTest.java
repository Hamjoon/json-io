package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JsonObject_isArray_4_SBTest {

    /**
     * Helper that forces a private field to a given value via reflection.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // If the field name does not exist (different library version), try to locate it by type.
            // This fallback is only needed for the fields we manipulate in the tests (items, keys).
            Field[] fields = target.getClass().getDeclaredFields();
            for (Field f : fields) {
                if (f.getType().isAssignableFrom(value == null ? Object.class : value.getClass())) {
                    f.setAccessible(true);
                    try {
                        f.set(target, value);
                        return;
                    } catch (IllegalAccessException ignored) {
                    }
                }
            }
            throw new RuntimeException("Unable to set field '" + name + "' on " + target.getClass(), e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testIsArray() {
        // 1. target is a real array -> true
        JsonObject objArrayTarget = new JsonObject(new int[]{1, 2, 3}, (Type) null);
        assertTrue("When target is an array, isArray() should return true", objArrayTarget.isArray());

        // 2. target is a non‑array object -> false
        JsonObject objNonArrayTarget = new JsonObject("not an array", (Type) null);
        assertFalse("When target is not an array, isArray() should return false", objNonArrayTarget.isArray());

        // 3. target == null, type is an array class -> true
        JsonObject objTypeArray = new JsonObject(null, int[].class);
        assertTrue("When target is null but type is an array, isArray() should return true", objTypeArray.isArray());

        // 4. target == null, items != null and keys == null -> true
        JsonObject objItemsOnly = new JsonObject(null, (Type) null);
        List<Object> items = new ArrayList<>();
        items.add("elem1");
        items.add("elem2");
        setField(objItemsOnly, "items", items);   // force items list
        // keys remain null (default)
        assertTrue("When target is null, items is non‑null and keys is null, isArray() should return true",
                objItemsOnly.isArray());

        // 5. target == null, everything else null -> false
        JsonObject objAllNull = new JsonObject(null, (Type) null);
        // items and keys are already null by default
        assertFalse("When all relevant fields are null, isArray() should return false", objAllNull.isArray());
    }
}
