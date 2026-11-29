package com.cedarsoftware.io;

import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonObject_isMap_2_STest {

    @Test
    public void testIsMap() throws Exception {
        // JSON object → should be reported as a map
        JsonObject mapObj = JsonObject.fromJson(new StringReader("{\"key\":\"value\",\"num\":42}"));
        assertTrue("JsonObject created from a JSON object must report isMap() == true", mapObj.isMap());

        // JSON array → must not be reported as a map
        JsonObject arrayObj = JsonObject.fromJson(new StringReader("[\"a\", \"b\", 3]"));
        assertFalse("JsonObject created from a JSON array must report isMap() == false", arrayObj.isMap());

        // Empty JSON object → still a map
        JsonObject emptyMap = JsonObject.fromJson(new StringReader("{}"));
        assertTrue("Empty JsonObject (object) must report isMap() == true", emptyMap.isMap());

        // Empty JSON array → still not a map
        JsonObject emptyArray = JsonObject.fromJson(new StringReader("[]"));
        assertFalse("Empty JsonObject (array) must report isMap() == false", emptyArray.isMap());
    }
}
