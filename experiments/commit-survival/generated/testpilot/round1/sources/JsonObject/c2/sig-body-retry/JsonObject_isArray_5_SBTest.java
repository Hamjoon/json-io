package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link JsonObject#isArray()}.
 * <p>
 * The original test failed because the {@code JsonObject} implementation no longer
 * contains a field named {@code javaType}.  In newer versions the field is called
 * {@code type}.  This fixed version uses reflection to locate whichever field is
 * present and sets it accordingly, keeping the original test logic intact.
 */
public class JsonObject_isArray_5_SBTest {

    /**
     * Helper that obtains the field representing the Java type stored in a {@link JsonObject}.
     * It first tries {@code javaType} (older versions) and falls back to {@code type}
     * (newer versions).  If neither field exists the test will fail with a clear
     * message.
     */
    private static Field getJavaTypeField() throws NoSuchFieldException {
        try {
            Field f = JsonObject.class.getDeclaredField("javaType");
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException ignored) {
            // newer versions renamed the field to "type"
            Field f = JsonObject.class.getDeclaredField("type");
            f.setAccessible(true);
            return f;
        }
    }

    @Test
    public void testIsArray() throws Exception {
        // -----------------------------------------------------------------
        // 1. target == null, javaType is an array class -> true
        // -----------------------------------------------------------------
        JsonObject jo1 = new JsonObject();
        Field javaTypeField = getJavaTypeField();          // locate the correct field
        javaTypeField.set(jo1, int[].class);               // set javaType to int[]
        // target is already null
        assertTrue("javaType is array, should be true", jo1.isArray());

        // -----------------------------------------------------------------
        // 2. target == null, map contains ITEMS only -> true
        // -----------------------------------------------------------------
        JsonObject jo2 = new JsonObject();
        jo2.put(JsonObject.ITEMS, new Object());           // add ITEMS key
        // ensure KEYS is not present
        assertTrue("contains ITEMS without KEYS, should be true", jo2.isArray());

        // -----------------------------------------------------------------
        // 3. target == null, map contains both ITEMS and KEYS -> false
        // -----------------------------------------------------------------
        JsonObject jo3 = new JsonObject();
        jo3.put(JsonObject.ITEMS, new Object());
        jo3.put(JsonObject.KEYS, new Object());
        assertFalse("contains both ITEMS and KEYS, should be false", jo3.isArray());

        // -----------------------------------------------------------------
        // 4. target is a real array instance -> true
        // -----------------------------------------------------------------
        JsonObject jo4 = new JsonObject();
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jo4, new String[]{"a", "b"});
        assertTrue("target is an array instance, should be true", jo4.isArray());

        // -----------------------------------------------------------------
        // 5. target is a non‑array object -> false
        // -----------------------------------------------------------------
        JsonObject jo5 = new JsonObject();
        targetField.set(jo5, "not an array");
        assertFalse("target is not an array, should be false", jo5.isArray());
    }
}
