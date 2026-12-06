package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_toString_1_STest {

    @Test
    public void testToString() {
        // Build a JsonObject with a variety of value types, including a nested JsonObject
        JsonObject obj = new JsonObject();
        obj.put("int", 42);
        obj.put("string", "hello");
        obj.put("bool", false);

        JsonObject nested = new JsonObject();
        nested.put("nestedKey", "nestedValue");
        obj.put("nested", nested);

        // Expected JSON string – JsonWriter.objectToJson produces a compact JSON representation
        String expected = "{\"int\":42,\"string\":\"hello\",\"bool\":false,\"nested\":{\"nestedKey\":\"nestedValue\"}}";

        // Verify that the actual JSON string matches the expected JSON
        String actual = JsonWriter.objectToJson(obj);
        assertEquals(expected, actual);
    }
}
