package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isMap_3_STest {

    @Test
    public void testIsMap() {
        // A freshly created JsonObject should represent a JSON object (i.e., a map)
        JsonObject jsonObject = new JsonObject();
        assertTrue("A new JsonObject must be identified as a map", jsonObject.isMap());

        // Adding entries must not change the fact that it is a map
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);
        assertTrue("JsonObject with entries must still be identified as a map", jsonObject.isMap());
    }
}
