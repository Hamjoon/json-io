package com.cedarsoftware.io;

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

        // Construct a JsonObject that is explicitly a collection (JSON array)
        JsonObject asCollection = new JsonObject(true);   // true => treat as a collection/array
        assertTrue("JsonObject constructed as a collection should be a collection", asCollection.isCollection());
    }
}
