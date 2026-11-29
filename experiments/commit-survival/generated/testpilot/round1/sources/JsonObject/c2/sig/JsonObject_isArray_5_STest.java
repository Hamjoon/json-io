package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_isArray_5_STest {

    @Test
    public void testIsArray() {
        // ----- case 1: JsonObject created from a List should be reported as an array -----
        List<Integer> intList = Arrays.asList(1, 2, 3);
        JsonObject arrayObject = new JsonObject(intList);
        assertTrue("JsonObject created from a List must be recognised as an array", arrayObject.isArray());

        // ----- case 2: JsonObject created from an empty List should also be an array -----
        JsonObject emptyArrayObject = new JsonObject(new ArrayList<>());
        assertTrue("JsonObject created from an empty List must be recognised as an array", emptyArrayObject.isArray());

        // ----- case 3: JsonObject created from a Map must NOT be reported as an array -----
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");
        JsonObject mapObject = new JsonObject(map);
        assertFalse("JsonObject created from a Map must NOT be recognised as an array", mapObject.isArray());

        // ----- case 4: JsonObject created with the default constructor (object) must NOT be an array -----
        JsonObject defaultObject = new JsonObject();
        defaultObject.put("anotherKey", 42);
        assertFalse("JsonObject created with the default constructor must NOT be recognised as an array", defaultObject.isArray());
    }
}
