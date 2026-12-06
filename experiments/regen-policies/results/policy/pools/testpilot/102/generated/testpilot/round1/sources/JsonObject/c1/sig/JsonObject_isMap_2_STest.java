package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link JsonObject#isMap()}.
 */
public class JsonObject_isMap_2_STest {

    @Test
    public void testIsMap() {
        // ----- case 1: JsonObject created from a Map should report true -----
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");
        JsonObject jsonFromMap = new JsonObject(map);
        assertTrue("JsonObject created from a Map must be reported as a map", jsonFromMap.isMap());

        // ----- case 2: JsonObject created from a List should report false -----
        List<Object> list = new ArrayList<>();
        list.add("element");
        JsonObject jsonFromList = new JsonObject(list);
        assertFalse("JsonObject created from a List must not be reported as a map", jsonFromList.isMap());
    }
}
