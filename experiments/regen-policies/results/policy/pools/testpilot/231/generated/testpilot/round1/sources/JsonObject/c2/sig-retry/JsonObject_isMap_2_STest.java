package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link JsonObject#isMap()}.
 */
public class JsonObject_isMap_2_STest {

    @Test
    public void testIsMap() {
        // ----- Map case ----------------------------------------------------
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Cedar");
        JsonObject mapObject = new JsonObject();
        mapObject.setMap(map);
        assertTrue("JsonObject constructed from a Map should report isMap() == true",
                mapObject.isMap());

        // ----- List case ----------------------------------------------------
        List<Integer> list = new ArrayList<>();
        list.add(42);
        JsonObject listObject = new JsonObject();
        listObject.setList(list);
        assertFalse("JsonObject constructed from a List should report isMap() == false",
                listObject.isMap());

        // ----- Primitive case ------------------------------------------------
        JsonObject primitiveObject = new JsonObject();
        primitiveObject.setValue("just a string");
        assertFalse("JsonObject constructed from a primitive should report isMap() == false",
                primitiveObject.isMap());
    }
}
