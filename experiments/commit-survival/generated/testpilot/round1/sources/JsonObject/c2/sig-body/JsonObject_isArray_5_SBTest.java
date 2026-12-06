package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_isArray_5_SBTest {

    @Test
    public void testIsArray() throws Exception {
        // 1. target == null, javaType is an array class -> true
        JsonObject jo1 = new JsonObject();
        Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        javaTypeField.set(jo1, int[].class);               // set javaType to int[]
        // target is already null
        assertTrue("javaType is array, should be true", jo1.isArray());

        // 2. target == null, map contains ITEMS only -> true
        JsonObject jo2 = new JsonObject();
        jo2.put(JsonObject.ITEMS, new Object());           // add ITEMS key
        // ensure KEYS is not present
        assertTrue("contains ITEMS without KEYS, should be true", jo2.isArray());

        // 3. target == null, map contains both ITEMS and KEYS -> false
        JsonObject jo3 = new JsonObject();
        jo3.put(JsonObject.ITEMS, new Object());
        jo3.put(JsonObject.KEYS, new Object());
        assertFalse("contains both ITEMS and KEYS, should be false", jo3.isArray());

        // 4. target is a real array instance -> true
        JsonObject jo4 = new JsonObject();
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jo4, new String[]{"a", "b"});
        assertTrue("target is an array instance, should be true", jo4.isArray());

        // 5. target is a non‑array object -> false
        JsonObject jo5 = new JsonObject();
        targetField.set(jo5, "not an array");
        assertFalse("target is not an array, should be false", jo5.isArray());
    }
}
