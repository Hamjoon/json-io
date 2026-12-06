package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_toString_1_STest {

    @Test
    public void testToString() {
        // Empty JsonObject should render as {}
        JsonObject empty = new JsonObject();
        assertEquals("{}", JsonWriter.objectToJson(empty));

        // JsonObject with several primitive values
        JsonObject obj = new JsonObject();
        obj.put("int", 42);
        obj.put("str", "hello");
        obj.put("bool", true);
        // JsonObject preserves insertion order, so the string representation should match that order
        assertEquals("{\"int\":42,\"str\":\"hello\",\"bool\":true}", JsonWriter.objectToJson(obj));

        // Nested JsonObject should be rendered recursively
        JsonObject nested = new JsonObject();
        nested.put("inner", obj);
        assertEquals("{\"inner\":{\"int\":42,\"str\":\"hello\",\"bool\":true}}", JsonWriter.objectToJson(nested));
    }
}
