package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.ArrayList;

/**
 * Tests for {@link JsonObject#isMap()}.
 */
public class JsonObject_isMap_2_SBTest {

    @Test
    public void testIsMap() {
        // 1. target is a Map instance -> should be true
        JsonObject joMapTarget = new JsonObject();
        joMapTarget.target = new HashMap<>();
        assertTrue("isMap() should return true when target is a Map", joMapTarget.isMap());

        // 2. target is not a Map and type is null -> should be false
        JsonObject joNonMap = new JsonObject();
        joNonMap.target = new ArrayList<>();
        joNonMap.type = null;
        assertFalse("isMap() should return false when target is not a Map and type is null", joNonMap.isMap());

        // 3. target is not a Map but type is a Map subclass -> should be true
        JsonObject joMapType = new JsonObject();
        joMapType.target = new Object();          // any non‑Map object
        joMapType.type = HashMap.class;            // a type that implements java.util.Map
        assertTrue("isMap() should return true when type is assignable to Map", joMapType.isMap());
    }
}
