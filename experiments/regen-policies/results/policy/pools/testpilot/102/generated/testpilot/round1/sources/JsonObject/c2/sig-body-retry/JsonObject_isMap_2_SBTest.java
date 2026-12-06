package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link JsonObject#isMap()}.
 */
public class JsonObject_isMap_2_SBTest {

    @Test
    public void testIsMap() {
        // Case 1: target is a Map instance – should be true regardless of type.
        JsonObject mapTarget = new JsonObject();
        mapTarget.target = new HashMap<String, String>();
        // type is left null – isMap() should rely on the target being a Map.
        assertTrue("When target is a Map, isMap() must return true", mapTarget.isMap());

        // Case 2: target is NOT a Map but the supplied type is assignable to Map – should be true.
        JsonObject typeMap = new JsonObject();
        typeMap.target = "not a map";
        typeMap.type = Map.class;
        assertTrue("When type is assignable to Map, isMap() must return true", typeMap.isMap());

        // Case 3: target is NOT a Map and type is NOT assignable to Map – should be false.
        JsonObject notMap = new JsonObject();
        notMap.target = new ArrayList<String>();
        notMap.type = List.class;
        assertFalse("When neither target nor type is a Map, isMap() must return false", notMap.isMap());
    }
}
