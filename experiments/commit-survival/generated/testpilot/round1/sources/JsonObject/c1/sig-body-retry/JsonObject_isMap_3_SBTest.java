package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonObject#isMap()} method.
 *
 * The original test attempted to use a non‑existent constructor that accepted a target object.
 * JsonObject only provides a no‑arg constructor, so the target and the internal {@code isMap}
 * flag must be set via reflection.
 */
public class JsonObject_isMap_3_SBTest {

    @Test
    public void testIsMap() throws Exception {
        // --------------------------------------------------------------------
        // 1. Target is a Map – should return true regardless of the internal flag.
        // --------------------------------------------------------------------
        JsonObject joMap = new JsonObject();                     // use no‑arg ctor
        setTarget(joMap, new HashMap<>());                       // inject a Map as the target
        // the internal flag defaults to false, but the target is a Map
        assertTrue("JsonObject with a Map target must report isMap() == true",
                joMap.isMap());

        // --------------------------------------------------------------------
        // 2. Target is not a Map and internal flag is false – should return false.
        // --------------------------------------------------------------------
        JsonObject joPlain = new JsonObject();
        setTarget(joPlain, new Object());                        // inject a non‑Map target
        // internal flag remains false
        assertFalse("JsonObject with a non‑Map target and default flag must report isMap() == false",
                joPlain.isMap());

        // --------------------------------------------------------------------
        // 3. Target is not a Map but internal flag is forced to true via reflection – should return true.
        // --------------------------------------------------------------------
        JsonObject joFlag = new JsonObject();
        setTarget(joFlag, new Object());                         // non‑Map target
        // force the private boolean isMap field to true
        Field isMapField = JsonObject.class.getDeclaredField("isMap");
        isMapField.setAccessible(true);
        isMapField.setBoolean(joFlag, true);
        assertTrue("JsonObject with internal isMap flag set to true must report isMap() == true",
                joFlag.isMap());
    }

    /**
     * Helper that sets the private {@code target} field of {@link JsonObject}.
     *
     * @param jo     the JsonObject instance to modify
     * @param target the value to assign to the internal target field
     * @throws Exception if reflection fails
     */
    private static void setTarget(JsonObject jo, Object target) throws Exception {
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jo, target);
    }
}
