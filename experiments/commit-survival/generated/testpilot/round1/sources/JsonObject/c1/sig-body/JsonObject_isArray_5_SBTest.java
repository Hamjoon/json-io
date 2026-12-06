package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#isArray()}.
 */
public class JsonObject_isArray_5_SBTest {

    @Test
    public void testIsArray() throws Exception {
        // 1. target is a non‑null array instance -> true
        JsonObject jo1 = new JsonObject();
        setPrivateField(jo1, "target", new int[]{1, 2, 3});
        assertTrue("Non‑null array target should be reported as array", jo1.isArray());

        // 2. target is a non‑null non‑array instance -> false
        JsonObject jo2 = new JsonObject();
        setPrivateField(jo2, "target", "not an array");
        assertFalse("Non‑array target should be reported as not array", jo2.isArray());

        // 3. target == null, javaType is an array class -> true
        JsonObject jo3 = new JsonObject();
        setPrivateField(jo3, "target", null);
        setPrivateField(jo3, "javaType", String[].class);
        assertTrue("javaType that is an array should be reported as array", jo3.isArray());

        // 4. target == null, javaType is a non‑array class -> false
        JsonObject jo4 = new JsonObject();
        setPrivateField(jo4, "target", null);
        setPrivateField(jo4, "javaType", String.class);
        assertFalse("javaType that is not an array should be reported as not array", jo4.isArray());

        // 5. target == null, javaType == null, map contains ITEMS only -> true
        JsonObject jo5 = new JsonObject();
        setPrivateField(jo5, "target", null);
        setPrivateField(jo5, "javaType", null);
        jo5.put("items", new Object());   // assume the constant name is "items"
        assertTrue("Map with only ITEMS should be reported as array", jo5.isArray());

        // 6. target == null, javaType == null, map contains both ITEMS and KEYS -> false
        JsonObject jo6 = new JsonObject();
        setPrivateField(jo6, "target", null);
        setPrivateField(jo6, "javaType", null);
        jo6.put("items", new Object());
        jo6.put("keys", new Object());    // assume the constant name is "keys"
        assertFalse("Map with both ITEMS and KEYS should be reported as not array", jo6.isArray());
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
