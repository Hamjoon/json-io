package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isCollection_3_STest {

    @Test
    public void testIsCollection() {
        // A freshly‑created JsonObject represents a JSON object (not a collection)
        JsonObject asObject = new JsonObject();
        assertFalse("A new JsonObject should not be a collection", asObject.isCollection());

        // Adding a named property keeps it as a JSON object
        asObject.put("key", "value");
        assertFalse("JsonObject with map entries should not be a collection", asObject.isCollection());

        // A JsonObject that receives values via add() becomes a collection (JSON array)
        JsonObject asCollection = new JsonObject();
        asCollection.add("firstElement");
        assertTrue("JsonObject after add() should be a collection", asCollection.isCollection());
    }
}
