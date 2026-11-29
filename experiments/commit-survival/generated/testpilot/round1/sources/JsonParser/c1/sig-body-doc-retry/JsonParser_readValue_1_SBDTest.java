package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.FastStringReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBDTest {

    @Test
    public void testReadValue() throws Exception {
        // JSON representing a simple object with two fields
        String json = "{\"name\":\"John\",\"age\":30}";

        // JsonParser requires a FastReader and a Resolver.
        // FastStringReader is a convenient FastReader implementation for a String.
        JsonParser parser = new JsonParser(new FastStringReader(json), new Resolver());

        // Ask the parser to read a value, suggesting JsonObject as the target type
        Object result = parser.readValue(JsonObject.class);

        // Verify that the returned object is a JsonObject
        assertTrue("Result should be an instance of JsonObject", result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;

        // Verify the contents of the JsonObject
        assertEquals("John", obj.get("name"));
        // JsonParser returns numbers as Long (or Integer) – we accept either
        Object age = obj.get("age");
        assertTrue("Age should be a number", age instanceof Number);
        assertEquals(30L, ((Number) age).longValue());
    }
}
