package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code JsonObject#isMap()} method.
 *
 * The method returns {@code true} when either the internal {@code isMap} flag is set
 * or the wrapped {@code target} object implements {@link java.util.Map}.
 */
public class JsonObject_isMap_3_SBTest {

    @Test
    public void testIsMap() throws Exception {
        // --------------------------------------------------------------------
        // Helper to set private fields on JsonObject via reflection
        // --------------------------------------------------------------------
        java.util.function.BiConsumer<JsonObject, Object> setTarget = (jo, value) -> {
            try {
                Field f = JsonObject.class.getDeclaredField("target");
                f.setAccessible(true);
                f.set(jo, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        java.util.function.BiConsumer<JsonObject, Boolean> setIsMapFlag = (jo, flag) -> {
            try {
                Field f = JsonObject.class.getDeclaredField("isMap");
                f.setAccessible(true);
                f.setBoolean(jo, flag);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // --------------------------------------------------------------------
        // 1) target is a Map, internal flag is false → should be true
        // --------------------------------------------------------------------
        JsonObject joMap = new JsonObject();
        Map<String, Integer> map = new HashMap<>();
        setTarget.accept(joMap, map);
        setIsMapFlag.accept(joMap, false);
        assertTrue("isMap() must return true when target implements Map", joMap.isMap());

        // --------------------------------------------------------------------
        // 2) target is NOT a Map, internal flag is false → should be false
        // --------------------------------------------------------------------
        JsonObject joList = new JsonObject();
        List<String> list = new ArrayList<>();
        setTarget.accept(joList, list);
        setIsMapFlag.accept(joList, false);
        assertFalse("isMap() must return false when target is not a Map and flag is false", joList.isMap());

        // --------------------------------------------------------------------
        // 3) target is NOT a Map, but internal flag is true → should be true
        // --------------------------------------------------------------------
        JsonObject joForced = new JsonObject();
        setTarget.accept(joForced, list);          // still a List
        setIsMapFlag.accept(joForced, true);       // force flag
        assertTrue("isMap() must return true when internal flag is forced true", joForced.isMap());
    }
}
