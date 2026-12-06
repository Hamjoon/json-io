package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.BiConsumer;

/**
 * Tests the {@code JsonObject#isMap()} method.
 *
 * The method returns {@code true} when either the internal {@code isMap} flag is set
 * or the wrapped {@code target} object implements {@link java.util.Map}.
 *
 * This version no longer relies on hard‑coded field names.  It discovers the
 * appropriate fields via reflection, making the test robust against internal
 * implementation changes (e.g. field renamed from {@code target} to {@code value}).
 */
public class JsonObject_isMap_3_SBTest {

    /** Helper that sets a field on {@link JsonObject} trying several possible names. */
    private static void setField(JsonObject jo, Object value, String... possibleNames) {
        for (String name : possibleNames) {
            try {
                Field f = JsonObject.class.getDeclaredField(name);
                f.setAccessible(true);
                f.set(jo, value);
                return;                     // success
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        throw new RuntimeException("Unable to locate field among: " + Arrays.toString(possibleNames));
    }

    /** Helper that sets a boolean field on {@link JsonObject} trying several possible names. */
    private static void setBooleanField(JsonObject jo, boolean value, String... possibleNames) {
        for (String name : possibleNames) {
            try {
                Field f = JsonObject.class.getDeclaredField(name);
                f.setAccessible(true);
                f.setBoolean(jo, value);
                return;                     // success
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        throw new RuntimeException("Unable to locate boolean field among: " + Arrays.toString(possibleNames));
    }

    @Test
    public void testIsMap() {
        // --------------------------------------------------------------------
        // 1) target is a Map, internal flag is false → should be true
        // --------------------------------------------------------------------
        JsonObject joMap = new JsonObject();
        Map<String, Integer> map = new HashMap<>();
        setField(joMap, map, "target", "value", "object");
        setBooleanField(joMap, false, "isMap", "mapFlag");
        assertTrue("isMap() must return true when target implements Map", joMap.isMap());

        // --------------------------------------------------------------------
        // 2) target is NOT a Map, internal flag is false → should be false
        // --------------------------------------------------------------------
        JsonObject joList = new JsonObject();
        List<String> list = new ArrayList<>();
        setField(joList, list, "target", "value", "object");
        setBooleanField(joList, false, "isMap", "mapFlag");
        assertFalse("isMap() must return false when target is not a Map and flag is false", joList.isMap());

        // --------------------------------------------------------------------
        // 3) target is NOT a Map, but internal flag is true → should be true
        // --------------------------------------------------------------------
        JsonObject joForced = new JsonObject();
        setField(joForced, list, "target", "value", "object"); // still a List
        setBooleanField(joForced, true, "isMap", "mapFlag");   // force flag
        assertTrue("isMap() must return true when internal flag is forced true", joForced.isMap());
    }
}
