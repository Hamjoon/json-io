package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_isMap_2_SBTest {

    @Test
    public void testIsMap() {
        // Case 1: target is a Map instance -> should be true
        JsonObject joMapTarget = new JsonObject(new HashMap<>(), null);
        assertTrue("When target is a Map, isMap() should return true", joMapTarget.isMap());

        // Case 2: target is not a Map but type is a Map subclass -> should be true
        JsonObject joMapType = new JsonObject(new Object(), HashMap.class);
        assertTrue("When type is a Map subclass, isMap() should return true", joMapType.isMap());

        // Case 3: neither target nor type indicate a Map -> should be false
        JsonObject joNotMap = new JsonObject(new Object(), null);
        assertFalse("When neither target nor type indicate a Map, isMap() should return false", joNotMap.isMap());
    }
}
