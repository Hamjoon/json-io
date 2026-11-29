package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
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

        // Expected JSON string – JsonObject's toString should produce a compact JSON representation
        String expected = "{\"int\":42,\"string\":\"hello\",\"bool\":false,\"nested\":{\"nestedKey\":\"nestedValue\"}}";

        // Verify that the actual string matches the expected JSON
        assertEquals(expected, obj.toString());
    }
}
