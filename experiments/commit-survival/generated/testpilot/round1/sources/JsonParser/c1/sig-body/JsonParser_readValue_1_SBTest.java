package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Array;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBTest {

    @Test
    public void testReadValue() throws Exception {
        // ----- String -----
        JsonParser parser = new JsonParser(new StringReader("\"hello world\""));
        Object result = parser.readValue(String.class);
        assertEquals("hello world", result);

        // ----- Number (integer) -----
        parser = new JsonParser(new StringReader("12345"));
        result = parser.readValue(Integer.class);
        assertTrue(result instanceof Number);
        assertEquals(12345L, ((Number) result).longValue());

        // ----- Boolean true -----
        parser = new JsonParser(new StringReader("true"));
        result = parser.readValue(Boolean.class);
        assertEquals(Boolean.TRUE, result);

        // ----- Boolean false -----
        parser = new JsonParser(new StringReader("false"));
        result = parser.readValue(Boolean.class);
        assertEquals(Boolean.FALSE, result);

        // ----- Null -----
        parser = new JsonParser(new StringReader("null"));
        result = parser.readValue(Object.class);
        assertNull(result);

        // ----- Empty array -----
        parser = new JsonParser(new StringReader("[]"));
        result = parser.readValue(Object[].class);
        assertTrue(result != null && Array.getLength(result) == 0);

        // ----- JSON object -----
        parser = new JsonParser(new StringReader("{\"name\":\"Alice\",\"age\":30}"));
        result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertEquals("Alice", jo.get("name"));
        // Numbers inside a JsonObject are parsed as Number; we compare the long value.
        assertEquals(30L, ((Number) jo.get("age")).longValue());
    }
}
