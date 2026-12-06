package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBDTest {

    @Test
    public void testReadValue() throws Exception {
        // JSON representing a simple object with two fields
        String json = "{\"name\":\"John\",\"age\":30}";

        // Create a JsonParser that reads from the supplied JSON string
        JsonParser parser = new JsonParser(new StringReader(json));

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
