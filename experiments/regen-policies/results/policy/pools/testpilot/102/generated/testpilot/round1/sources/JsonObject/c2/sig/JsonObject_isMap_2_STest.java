package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class JsonObject_isMap_2_STest {

    @Test
    public void testIsMap() {
        // ----- Map case ----------------------------------------------------
        Map<String, Object> map = new HashMap<>();
        map.put("alpha", 1);
        map.put("beta", "two");
        JsonObject mapObject = new JsonObject(map);
        assertTrue("JsonObject constructed from a Map must report isMap() == true",
                mapObject.isMap());

        // ----- List case ----------------------------------------------------
        List<Integer> list = new ArrayList<>();
        list.add(10);
        list.add(20);
        JsonObject listObject = new JsonObject(list);
        assertFalse("JsonObject constructed from a List must report isMap() == false",
                listObject.isMap());

        // ----- Primitive case ------------------------------------------------
        JsonObject primitiveObject = new JsonObject("just a string");
        assertFalse("JsonObject constructed from a primitive must report isMap() == false",
                primitiveObject.isMap());
    }
}
