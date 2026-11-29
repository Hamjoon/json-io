package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isMap_2_STest {

    @Test
    public void testIsMap() throws Exception {
        // JSON object → should be reported as a map
        JsonObject mapObj = JsonObject.fromJson("{\"key\":\"value\",\"num\":42}");
        assertTrue("JsonObject created from a JSON object must report isMap() == true", mapObj.isMap());

        // JSON array → must not be reported as a map
        JsonObject arrayObj = JsonObject.fromJson("[\"a\", \"b\", 3]");
        assertFalse("JsonObject created from a JSON array must report isMap() == false", arrayObj.isMap());

        // Empty JSON object → still a map
        JsonObject emptyMap = JsonObject.fromJson("{}");
        assertTrue("Empty JsonObject (object) must report isMap() == true", emptyMap.isMap());

        // Empty JSON array → still not a map
        JsonObject emptyArray = JsonObject.fromJson("[]");
        assertFalse("Empty JsonObject (array) must report isMap() == false", emptyArray.isMap());
    }
}
