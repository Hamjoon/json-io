package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.Assert.*;

public class JsonObject_isMap_2_SBTest {

    /**
     * Helper that sets a (possibly private) field on the given instance.
     */
    private static void setField(Object instance, String fieldName, Object value) {
        try {
            Field f = instance.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(instance, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "' on " + instance, e);
        }
    }

    @Test
    public void testIsMap() {
        // Case 1: target is a Map instance -> should be true
        JsonObject joMapTarget = new JsonObject();                     // uses the no‑arg constructor
        setField(joMapTarget, "target", new HashMap<>());              // target = a Map
        setField(joMapTarget, "type", null);                           // type = null
        assertTrue("When target is a Map, isMap() should return true",
                joMapTarget.isMap());

        // Case 2: target is not a Map but type is a Map subclass -> should be true
        JsonObject joMapType = new JsonObject();
        setField(joMapType, "target", new Object());                   // target = non‑Map
        setField(joMapType, "type", HashMap.class);                    // type = Map subclass
        assertTrue("When type is a Map subclass, isMap() should return true",
                joMapType.isMap());

        // Case 3: neither target nor type indicate a Map -> should be false
        JsonObject joNotMap = new JsonObject();
        setField(joNotMap, "target", new Object());                    // target = non‑Map
        setField(joNotMap, "type", null);                             // type = null
        assertFalse("When neither target nor type indicate a Map, isMap() should return false",
                joNotMap.isMap());
    }
}
