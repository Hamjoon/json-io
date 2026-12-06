package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isArray_5_STest {

    @Test
    public void testIsArray() {
        // ----- case 1: JsonObject created from a JSON array string should be reported as an array -----
        JsonObject arrayObject = JsonObject.fromJson("[1,2,3]");
        assertTrue("JsonObject created from a JSON array must be recognised as an array", arrayObject.isArray());

        // ----- case 2: JsonObject created from an empty JSON array string should also be an array -----
        JsonObject emptyArrayObject = JsonObject.fromJson("[]");
        assertTrue("JsonObject created from an empty JSON array must be recognised as an array", emptyArrayObject.isArray());

        // ----- case 3: JsonObject created from a JSON object string must NOT be reported as an array -----
        JsonObject mapObject = JsonObject.fromJson("{\"key\":\"value\"}");
        assertFalse("JsonObject created from a JSON object must NOT be recognised as an array", mapObject.isArray());

        // ----- case 4: JsonObject created with the default constructor (object) must NOT be an array -----
        JsonObject defaultObject = new JsonObject();
        defaultObject.put("anotherKey", 42);
        assertFalse("JsonObject created with the default constructor must NOT be recognised as an array", defaultObject.isArray());
    }
}
